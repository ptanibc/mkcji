package com.rgbotz.tv

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.drm.DefaultDrmSessionManager
import androidx.media3.exoplayer.drm.ExoMediaDrm
import androidx.media3.exoplayer.drm.FrameworkMediaDrm
import androidx.media3.exoplayer.drm.MediaDrmCallback
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/**
 * Live channel player: HLS (.m3u8) aur DASH (.mpd) dono, channel ke Cookie
 * headers ke saath, aur `kid:key` clearkey DRM inline (JioStar style).
 * Up/Down = channel badlo, OK = play/pause, Back = channel list.
 */
@OptIn(UnstableApi::class)
class LivePlayActivity : BaseActivity() {
    private val app get() = App.inst
    private lateinit var ch: Channel
    private var index = 0
    private var player: ExoPlayer? = null
    private lateinit var pv: PlayerView
    private lateinit var controls: View
    private lateinit var loading: View
    private lateinit var loadingText: TextView
    private lateinit var errorPanel: View
    private lateinit var errorText: TextView
    private lateinit var btnPlay: ImageView
    private val h = Handler(Looper.getMainLooper())
    private var playingBackup = false
    private var freshRetried = false
    private var crossRetried = false
    /** v2.57 — is play me kaunse stream-workers try ho chuke (auto server-switch ke liye). */
    private val triedW = mutableSetOf<String>()
    /** v2.68 — is channel ka WORKER URL (?id=) — sflex mirror fail hone par isi chain pe
     *  wapas aana hai (worker-first model, teeno working APKs jaisa). */
    private var lastWorkerUrl = ""
    /** v2.68 — sflex mirror is play me try ho chuka (har resolve me sirf EK baar). */
    private var mirrorTried = false
    /** v2.68 — sflex mirror ke baad worker-chain pe wapas aa chuke (loop guard). */
    private var mirrorToWorkerDone = false
    /** v2.58 — path-verify reject kar de to bhi well-formed jawab (fresh cookie+keys) ko
     *  last-resort rakho — tokenless backup se kahin behtar. */
    private var lastResort: Channel? = null
    /** Kaunsa section: TV (0..3) ya IPTV (4) — retry isi section ke servers me dhoondhta hai. */
    private var section = 0

    // ---- v2.64: IPTV UA failover + TiviMate-style overlay (sirf IPTV section me) ----
    /** IPTV stream/retry UA index — Channels.IPTV_UAS chain (VLC → app UA → okhttp). */
    private var uaIdx = 0
    /** TiviMate jaisa 0-9 digit channel-entry (3 digit ya 1.8s timeout pe zap). */
    private var tmDigits = ""
    private var digitH: Runnable? = null
    private lateinit var tmPanel: View
    private lateinit var tmClock: TextView
    private lateinit var tmNum: TextView
    private lateinit var tmNumBox: TextView
    private lateinit var tmLogo: ImageView
    private lateinit var tmName: TextView
    private lateinit var tmNow: TextView
    private lateinit var tmNext: TextView
    private lateinit var tmProg: ProgressBar
    private lateinit var tmPause: ImageView
    private val tmHideP = Runnable { tmPanel.visibility = View.GONE }
    private val tmClockT = object : Runnable {
        override fun run() {
            if (section != Channels.IPTV_SERVER) return
            tmClock.text = Iptv.fmtHM(System.currentTimeMillis())
            h.postDelayed(this, 20_000)
        }
    }
    private fun isIptv() = section == Channels.IPTV_SERVER

    companion object {
        @Volatile var queue: List<Channel> = emptyList()
    }

    private val hide = Runnable { if (player?.isPlaying == true) controls.visibility = View.GONE }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Live TV chalte hue TV ka screensaver/screen-off na aaye — yahi flag Daydream bhi rokta hai
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContentView(R.layout.activity_live_play)
        if (queue.isEmpty()) { finish(); return }
        index = (intent.getIntExtra("index", 0).coerceIn(0, queue.size - 1))
        // LiveTvActivity section bhejta hai (0..3 = TV, 4 = IPTV); purane builds ke liye pref fallback
        section = intent.getIntExtra("server", app.prefs.tvServer.coerceIn(0, Channels.TV_SERVER_LAST))
        pv = findViewById(R.id.pv)
        controls = findViewById(R.id.controls)
        loading = findViewById(R.id.loading)
        loadingText = findViewById(R.id.loadingText)
        errorPanel = findViewById(R.id.errorPanel)
        errorText = findViewById(R.id.errorText)
        btnPlay = findViewById(R.id.btnPlay)
        pv.useController = false
        pv.keepScreenOn = true  // view-level bhi — Mi TV jaise devices ke liye double safety
        listOf(R.id.btnPrev, R.id.btnPlay, R.id.btnNext).forEach { Focus.grow(findViewById(it), 1.12f) }
        findViewById<View>(R.id.btnPlay).setOnClickListener { togglePlay() }
        findViewById<View>(R.id.btnPrev).setOnClickListener { zap(-1) }
        findViewById<View>(R.id.btnNext).setOnClickListener { zap(1) }
        findViewById<View>(R.id.btnRetry).setOnClickListener { errorPanel.visibility = View.GONE; start(ch) }
        findViewById<View>(R.id.btnChannels).setOnClickListener { finish() }
        // v2.64 — TiviMate-style IPTV overlay wiring (layout me sab views hain, TV sections me unused)
        tmPanel = findViewById(R.id.tmPanel)
        tmClock = findViewById(R.id.tmClock)
        tmNum = findViewById(R.id.tmNum)
        tmNumBox = findViewById(R.id.tmNumBox)
        tmLogo = findViewById(R.id.tmLogo)
        tmName = findViewById(R.id.tmName)
        tmNow = findViewById(R.id.tmNow)
        tmNext = findViewById(R.id.tmNext)
        tmProg = findViewById(R.id.tmProg)
        tmPause = findViewById(R.id.tmPause)
        tmPause.setOnClickListener { togglePlay() }
        if (isIptv()) {
            controls.visibility = View.GONE          // IPTV me purane buttons nahi — TiviMate banner
            tmClock.visibility = View.VISIBLE        // TiviMate: clock top-right hamesha
            h.post(tmClockT)
        }
        start(queue[index])
    }

    private fun start(c: Channel) {
        ch = c
        playingBackup = false
        freshRetried = false
        crossRetried = false
        triedW.clear()
        lastResort = null
        sflexMirror = false
        lastWorkerUrl = ""
        mirrorTried = false
        mirrorToWorkerDone = false
        uaIdx = 0
        clearDigits()
        play(c.url)
    }

    /** v2.67 — ye channel sflex.live mirror se chal raha hai (worker dead hone par) —
     *  UA failover + TiviMate overlay behavior IPTV jaisa. */
    private var sflexMirror = false

    /** v2.57 — PlusTV/InPlex/Drive-APK stream worker resolver: ?id=<jio_channel_id> → JSON
     *  [{channel_id, mpd_url, cookie(__hdnea__), keyId, key, all_keys}] — har call pe FRESH
     *  token. Sequence: channel ke APNE tab ka worker → baaki mirrors (triedW me track —
     *  player error par bhi isi chain se AGLE worker pe AUTO-SWITCH hota hai) → tokenless
     *  catchup backup → freshRetry → crossServerRetry → error.
     *  v2.57 FIXES: (1) worker ab JSON ke baad footer text jodta hai — JSONArray(t) throw
     *  karta tha, ab sirf [..] hissa parse hota hai (Colors HD wala NO_LICENSE bug);
     *  (2) all_keys PEHLE (video+audio dono keys), warna ek key se doosri track fail;
     *  (3) key na mile to Channels.jioKeyFor (jiotv-keys-byid) se clearkey;
     *  (4) path verify SIRF id-mismatch entries pe (v2.58 — worker BTS/MOB rotate karta
     *  hai, strict verify sahi jawab reject kar raha tha); reject ho to candidate
     *  last-resort me — sab workers khatam hone par tokenless backup se pehle wahi. */
    /** v2.68 — SFLEX MIRROR FALLBACK (pehle PEHLA step tha — v2.67). Ab worker PEHLE:
     *  teeno working APKs (PlusTV/InPlex/Drive) ka exact model wahi hai — apna worker
     *  fresh cookie+keys deta hai, sflex nahi. Workers fail ho jayen (sab try, tab ka
     *  apna + teeno mirrors) TAB sflex redirector ek baar try hota hai — name-match se.
     *  Isse v2.67 wala dead-end khatam: sflex entry fail ho to chain ASLI worker pe wapas. */
    private fun resolveViaMirror(name: String) {
        loading.visibility = View.VISIBLE
        errorPanel.visibility = View.GONE
        loadingText.text = "$name — mirror server try kar rahe hain…"
        App.inst.io.launch {
            val mirror = try { SflexMirror.find(this@LivePlayActivity, name) } catch (_: Throwable) { null }
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                val m = mirror
                if (m != null && m.url.startsWith("http")) {
                    // mirror ke saath ORIGINAL channel ka backup bhi chalna chahiye
                    // (freshRetry/crossServer me kaam aaye)
                    ch = Channel("", m.name, m.logo, m.category, m.url, ch.backup,
                        m.headers, m.license, m.licenseHeaders, m.mime, m.tag)
                    sflexMirror = true
                    play(m.url)
                } else {
                    // mirror nahi mila — worker chain ka agla kadam (lastResort/backup/error)
                    resolveWorker(lastWorkerUrl)
                }
            }
        }
    }

    private fun resolveWorker(url: String) {
        loading.visibility = View.VISIBLE
        errorPanel.visibility = View.GONE
        loadingText.text = "${ch.name} — fresh link le rahe hain…"
        val cid = url.substringAfter("id=").substringBefore("&").trim()
        val own = url.substringBefore("?id=").trim()   // channel ke tab ka apna worker
        // v2.68 — chain: tab ka APNA worker + chaaron mirrors (WORKERS_ALL — plustvapi ab
        // PlusTV ka asli worker hai, eliteapiyash last me extra mirror)
        val next = (listOf(own) + Channels.WORKERS_ALL)
            .distinct().filter { it.isNotEmpty() && it !in triedW }
        if (next.isEmpty() || cid.isEmpty()) {
            // v2.68 — sab workers khatam: PEHLE sflex MIRROR (ek baar), phir last-resort
            // (fresh cookie+keys wala candidate), phir tokenless backup
            if (!mirrorTried) {
                mirrorTried = true
                resolveViaMirror(ch.name)
                return
            }
            lastResort?.let { lr ->
                lastResort = null
                ch = lr
                play(lr.url)
                return
            }
            val bak = ch.backup
            if (bak.isNotEmpty()) {
                ch = Channel(ch.id, ch.name, ch.logo, ch.category, bak, "",
                    ch.headers, ch.license, emptyMap(),
                    if (bak.contains(".m3u8")) "hls" else "mpd")
                playingBackup = true
                play(bak)
            } else {
                loading.visibility = View.GONE
                errorPanel.visibility = View.VISIBLE
                errorText.text = "${ch.name} nahi chal raha\nSab servers me try kar liya — thodi der baad dobara"
                findViewById<View>(R.id.btnRetry).requestFocus()
            }
            return
        }
        val w = next.first()
        triedW.add(w)
        App.inst.io.launch {
            val resolved: Channel? = try {
                // v2.69 — +PlusTV APK ka EXACT stack (decompiled): OkHttp + Chrome/150 Pixel 9 UA
                // worker ?id= call pe. OkHttp ka TLS fingerprint browser-jaisa hai — purana
                // HttpURLConnection + Mi-TV UA (Channels.UA) Cloudflare bot-rules pe block ho
                // sakta tha (v2.63 PROVEN: streamxyash servers 'Mi TV' UA block karte hain).
                // 3no working apps OkHttp + Chrome UA se hi call karte hain.
                val req = okhttp3.Request.Builder()
                    .url("$w?id=$cid")
                    .header("User-Agent", Channels.CHROME_UA)
                    .build()
                val t = Channels.WORKER_HTTP.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) throw java.io.IOException("HTTP ${resp.code}")
                    resp.body?.string() ?: ""
                }
                // footer-tolerant parse: sirf pehle '[' se last ']' tak ka JSON hissa
                val i = t.indexOf('['); val j = t.lastIndexOf(']')
                val arr = JSONArray(if (i >= 0 && j > i) t.substring(i, j + 1) else t)
                // channel_id match wali entry pehle, warna pehli valid-url entry
                var best: JSONObject? = null
                var idMatch = false
                for (k in 0 until arr.length()) {
                    val o = arr.optJSONObject(k) ?: continue
                    val hasUrl = o.optString("mpd_url").startsWith("http")
                        || o.optString("m3u8_url").startsWith("http") || o.optString("url").startsWith("http")
                    if (!hasUrl) continue
                    if (o.optString("channel_id") == cid) { best = o; idMatch = true; break }
                    if (best == null) best = o
                }
                var r: Channel? = null
                val o = best
                if (o != null) {
                    val raw = o.optString("mpd_url").ifEmpty { o.optString("m3u8_url") }
                        .ifEmpty { o.optString("url") }
                    if (raw.startsWith("http")) {
                        val headers = HashMap<String, String>()
                        o.optString("cookie").takeIf { it.isNotEmpty() && it != "null" }?.let { headers["Cookie"] = it }
                        // v2.69 — jio.com playback UA = +PlusTV APK ka EXACT Chrome UA (decompiled
                        // interceptor: jio.com → Chrome/150 Pixel 9 + Cookie). plaYtv UA Akamai pe
                        // ab reject ho raha hoga — 3no working apps Chrome UA se hi chalte hain.
                        if (raw.contains("jio.com") && headers.none { it.key.equals("User-Agent", true) })
                            headers["User-Agent"] = Channels.CHROME_UA
                        // all_keys PEHLE (video+audio), phir kid:key, phir jiotv-keys-byid
                        val allk = o.optString("all_keys").takeIf { it.isNotEmpty() && it != "null" && it.contains(':') } ?: ""
                        val kid = o.optString("keyId").takeIf { it.isNotEmpty() && it != "null" }
                            ?: o.optString("key_id").takeIf { it.isNotEmpty() && it != "null" } ?: ""
                        val key = o.optString("key").takeIf { it.isNotEmpty() && it != "null" } ?: ""
                        val lic = if (allk.isNotEmpty()) allk
                            else if (kid.length == 32 && key.length == 32) "$kid:$key"
                            else Channels.jioKeyFor(ch.id, ch.name)
                        val mime = if (raw.contains(".m3u8")) "hls" else "mpd"
                        val cand = Channel(ch.id, ch.name, ch.logo, ch.category, raw, ch.backup, headers, lic, emptyMap(), mime)
                        // v2.58 FIX — id-match pe path-verify MAT lagao: worker ka backend
                        // BTS/MOB variants me GHUMTA hai (subah Star_Bharat_HD_BTS, shaam ko
                        // Star_Bharat_HD_MOB — same channel!) — v2.57 ka strict path-verify
                        // sahi jawab bhi reject kar raha tha → channels nahi chal rahe the.
                        // Verify ab sirf id-mismatch fallback entries pe.
                        if (idMatch || workerPathOk(raw)) r = cand
                        else if (lastResort == null) lastResort = cand
                    }
                }
                r
            } catch (_: Throwable) { null }
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (resolved != null) {
                    ch = resolved
                    play(resolved.url)
                } else {
                    resolveWorker(url)
                }
            }
        }
    }

    /** v2.58 — sirf id-MISMATCH entries pe: worker ka returned /bpk-tv/<NAME>/ path isi
     *  channel ka hai? (id-space consistent hai — npoint=worker=Jio ids — isliye id-match
     *  pe yeh check nahi chalta, warna BTS/MOB variant rotation false-reject karta hai) */
    private fun workerPathOk(streamUrl: String): Boolean {
        val wp = Regex("/bpk-tv/([^/]+)/").find(streamUrl)?.groupValues?.get(1) ?: return true
        val pn = pathBase(wp)
        // channel ka APNA path (backup/static url) — sabse reliable reference
        val ref = listOf(ch.backup, ch.url).firstNotNullOfOrNull { u ->
            Regex("/bpk-tv/([^/]+)/").find(u)?.groupValues?.get(1)
        }
        if (ref != null) {
            val rn = pathBase(ref)
            return pn == rn || pn.contains(rn) || rn.contains(pn)
        }
        // path reference nahi hai to naam se (chhote naam pe false-match na ho — length guard)
        val n = pathBase(ch.name)
        if (n.length >= 5) return pn.contains(n) || n.contains(pn)
        return true
    }

    private fun pathBase(s: String) = s.lowercase().replace(Regex("[^a-z0-9]"), "")

    private fun play(url: String) {
        // v2.53 — worker URLs (?id=) pehle RESOLVE hote hain: fresh __hdnea__ cookie +
        // clearkey JSON aata hai (PlusTV/InPlex/Drive-APK model), phir direct stream play.
        // v2.68 — WORKER-FIRST (teeno working APKs ka exact model): sflex mirror v2.67 jaisa
        // pehle NAHI — workers isi waqt healthy hain (plustvapi/eliteapiyash/inplexapi/geolive
        // sab live-tested 2026-12-28, fresh tokens). Mirror ab chain ka FALLBACK hai — workers
        // fail hon tab (v2.67 ka Jio-block wala case). Isse RC-TV ka playback wahi pipeline
        // chalata hai jo 3no working APKs use karte hain.
        if (url.contains("?id=") && url.contains("workers.dev")) {
            lastWorkerUrl = url
            mirrorTried = false
            resolveWorker(url)
            return
        }
        val c = ch
        // v2.64 — ClearKey-over-URL: #KODIPROP license_type=clearkey + license_key=<http URL>
        // (sflex keylicense/{keys:[{kty,k,kid}]}) → URL ClearKey JSON deta hai, Widevine NAHI.
        // TiviMate isi tarah chalata hai; pehle hum Widevine license POST karte the → sflex ke
        // SAARE channels fail (user: "Channel nahi chal rahe iptv me, TiviMate me sare chal rahe").
        if (c.license.startsWith("http") && c.licenseHeaders["X-ClearKey-Url"] == "1") {
            loadingText.text = "${c.name} — DRM keys le rahe hain…"
            loading.visibility = View.VISIBLE
            errorPanel.visibility = View.GONE
            App.inst.io.launch {
                val json = try { clearKeyJsonFromUrl(c.license) } catch (_: Throwable) { null }
                runOnUiThread {
                    if (isFinishing || isDestroyed) return@runOnUiThread
                    if (!json.isNullOrEmpty()) {
                        startPlayer(url, json)
                    } else if (uaIdx < (if (isIptv()) iptvUaLastIndex() else Channels.IPTV_UAS.lastIndex)) {
                        uaIdx++; play(url)          // UA block ho sakta hai — chain ka agla
                    } else {
                        loading.visibility = View.GONE
                        errorText.text = "${c.name} nahi chal raha\nDRM keys nahi mili — license server jawab nahi de raha"
                        errorPanel.visibility = View.VISIBLE
                        findViewById<View>(R.id.btnRetry).requestFocus()
                        Report.send("iptv_keys_${ch.name}", "ClearKey URL fail: ${ch.name}", c.license)
                    }
                }
            }
            return
        }
        startPlayer(url, null)
    }

    /** Asli player-build — play() ka dispatcher ise bulata hai (inlineKey = ClearKey JSON ya null). */
    private fun startPlayer(url: String, inlineKey: String?) {
        val c = ch
        loadingText.text = "${c.name} connect ho raha hai…"
        findViewById<TextView>(R.id.title).text = c.name
        findViewById<TextView>(R.id.meta).text = buildString {
            append("Channel ${index + 1}/${queue.size}")
            if (c.category.isNotEmpty()) append(" · ").append(c.category)
            if (playingBackup) append(" · backup stream")
            // v2.60 — TiviMate player parity: IPTV channel pe EPG "ab chal raha" + next
            if (section == Channels.IPTV_SERVER) {
                val now = System.currentTimeMillis()
                Iptv.programAt(c, now)?.let { p ->
                    append("\n▶ ").append(Iptv.fmtHM(p.st)).append("–").append(Iptv.fmtHM(p.en))
                        .append("  ").append(p.t.take(50))
                    Iptv.programNext(c, p.en)?.let { n -> append("\nNext: ").append(Iptv.fmtHM(n.st)).append("  ").append(n.t.take(40)) }
                }
            }
        }
        player?.release()
        val rf = DefaultRenderersFactory(this)
            .setExtensionRendererMode(if (app.prefs.softAudio) DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER else DefaultRenderersFactory.EXTENSION_RENDERER_MODE_ON)
            .setEnableDecoderFallback(true)
        // v2.64 — UA: channel ke apne KODIPROP http-user-agent sabse pehle; IPTV me VLC UA
        // (sflex 'Mi TV' UA ko 302→google block karta hai — v2.63 diagnosis), TV me app UA.
        // v2.71 — IPTV = TiviMate EXACT playback stack: media3 OkHttpDataSource (TiviMate bhi
        // OkHttp 5.x se streams khelta hai — dex me okhttp/5.5.1). TV paths (worker/jio/sflex
        // mirror) DefaultHttpDataSource pe hi — Live TV untouched.
        val hdrUa = c.headers.entries.firstOrNull { it.key.equals("User-Agent", true) }?.value
        val otherHdrs = c.headers.filter { !it.key.equals("User-Agent", true) }
        val http: androidx.media3.datasource.DataSource.Factory =
            if (isIptv()) {
                OkHttpDataSource.Factory(Channels.IPTV_HTTP)
                    // v2.72 — IPTV: channel-ka-UA + IPTV_PLAY_UAS combined chain (rotation live)
                    .setUserAgent(iptvUa())
                    .setDefaultRequestProperties(otherHdrs)
            } else {
                DefaultHttpDataSource.Factory()
                    .setAllowCrossProtocolRedirects(true)
                    .setConnectTimeoutMs(12_000)
                    .setReadTimeoutMs(12_000)
                    .setUserAgent(hdrUa ?: playerUa())
                    .setDefaultRequestProperties(otherHdrs)
            }
        val factory = DefaultMediaSourceFactory(DefaultDataSource.Factory(this, http))
        // v2.64 — inlineKey PEHLE: ClearKey-URL path ka DRM config ban chuka hota hai
        val plan = if (!inlineKey.isNullOrEmpty()) DrmPlan(C.CLEARKEY_UUID, inlineKey, null)
                   else if (c.license.isNotEmpty()) drmPlan(c.license, c.licenseHeaders) else null
        plan?.inlineJson?.let { json ->
            // ClearKey ki keys bina network ke inline — ExoPlayer ka default callback data: URI pe HTTP
            // karne lagta hai aur "unknown protocol: data" error deta hai (Mi TV wala bug)
            val drm = DefaultDrmSessionManager.Builder()
                .setUuidAndExoMediaDrmProvider(plan.uuid, FrameworkMediaDrm.DEFAULT_PROVIDER)
                .build(InlineClearKey(json))
            factory.setDrmSessionManagerProvider { drm }
        }
        val p = ExoPlayer.Builder(this, rf)
            .setMediaSourceFactory(factory)
            .build()
        player = p
        pv.player = p
        p.addListener(listener)
        val item = MediaItem.Builder()
        item.setUri(url)
        // M3U lists (.php links, bina extension) ke liye manifest type hint — warna ExoPlayer
        // progressive samajh leta hai aur HLS/DASH nahi chalta (Vzy ke manifest.php ka case)
        when (c.mime) {
            "mpd" -> item.setMimeType(MimeTypes.APPLICATION_MPD)
            "hls" -> item.setMimeType(MimeTypes.APPLICATION_M3U8)
        }
        plan?.config?.let { item.setDrmConfiguration(it) }
        // v2.71 — IPTV Widevine license bhi OkHttp se (TiviMate EXACT — sflex widevine.php
        // HttpURLConnection TLS-fingerprint reject kar sakta hai). ClearKey paths (inline
        // JSON / keylicense-URL) pehle se handled. License URL MediaItem config se hi aata hai.
        if (isIptv() && plan != null && plan.config != null) {
            val cb = androidx.media3.exoplayer.drm.HttpMediaDrmCallback(
                plan.config.licenseUri?.toString(), false,
                // v2.72 — license request bhi stream wale hi chain UA se (VZY widevine.php
                // 'okhttp/5.5.1' UA par 403 deta hai — live test; TiviMate bhi same UA bhejta hai)
                OkHttpDataSource.Factory(Channels.IPTV_HTTP).setUserAgent(iptvUa())
            )
            plan.config.licenseRequestHeaders.forEach { (k, v) -> cb.setKeyRequestProperty(k, v) }
            val drm = DefaultDrmSessionManager.Builder()
                .setUuidAndExoMediaDrmProvider(plan.uuid, FrameworkMediaDrm.DEFAULT_PROVIDER)
                .build(cb)
            factory.setDrmSessionManagerProvider { drm }
        }
        p.setMediaItem(item.build())
        p.prepare()
        p.playWhenReady = true
        loading.visibility = View.VISIBLE
        controls.visibility = View.GONE
        errorPanel.visibility = View.GONE
        h.removeCallbacks(hide)
    }

    /** `kid:key[,kid:key]` = ClearKey inline (bina network ke); `https://…` = Widevine license server
     *  (licenseHeaders = license request ke saath bhejne wale headers, jaise Vzy ka Content-Type). */
    private class DrmPlan(val uuid: UUID, val inlineJson: String?, val config: MediaItem.DrmConfiguration?)

    private fun drmPlan(license: String, licenseHeaders: Map<String, String> = emptyMap()): DrmPlan? {
        val clearKey = Regex("^([0-9a-fA-F]{32}:[0-9a-fA-F]{32})(,[0-9a-fA-F]{32}:[0-9a-fA-F]{32})*$")
        return when {
            clearKey.matches(license) -> {
                val keys = JSONArray()
                for (pair in license.split(',')) {
                    val i = pair.indexOf(':')
                    keys.put(JSONObject().put("kty", "oct")
                        .put("kid", hexToB64(pair.substring(0, i)))
                        .put("k", hexToB64(pair.substring(i + 1))))
                }
                val json = JSONObject().put("type", "temporary").put("keys", keys).toString()
                DrmPlan(C.CLEARKEY_UUID, json, null)
            }
            license.startsWith("http") -> {
                val b = MediaItem.DrmConfiguration.Builder(C.WIDEVINE_UUID)
                    .setLicenseUri(license).setMultiSession(false)
                if (licenseHeaders.isNotEmpty()) b.setLicenseRequestHeaders(licenseHeaders)
                DrmPlan(C.WIDEVINE_UUID, null, b.build())
            }
            else -> null
        }
    }

    /** ClearKey key request ka jawab khud deta hai — koi HTTP nahi (data: URI ka bug isse gaya). */
    private class InlineClearKey(private val json: String) : MediaDrmCallback {
        override fun executeKeyRequest(uuid: UUID, request: ExoMediaDrm.KeyRequest): ByteArray = json.toByteArray()
        override fun executeProvisionRequest(uuid: UUID, request: ExoMediaDrm.ProvisionRequest): ByteArray = json.toByteArray()
    }

    private fun hexToB64(hex: String): String {
        val b = ByteArray(hex.length / 2)
        for (i in b.indices) b[i] = hex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
        return Base64.encodeToString(b, Base64.NO_WRAP or Base64.URL_SAFE or Base64.NO_PADDING)
    }

    // ---------- v2.64: IPTV UA failover + ClearKey-URL + TiviMate overlay ----------

    /** IPTV me UA chain (sflex playlist/server kuch UAs block karta hai — v2.63 diagnosis),
     *  TV sections me app ka apna UA. Channel ka KODIPROP UA isko override karta hai.
     *  v2.67 — TV ka sflex.live MIRROR channel bhi IPTV wali UA chain use karta hai
     *  (sflex 'Mi TV'/Chrome-style UA ko 302→google block karta hai; VLC/okhttp chain proven). */
    private fun playerUa(): String =
        if (isIptv() || ch.url.contains("sflex.live")) Channels.IPTV_UAS[uaIdx.coerceIn(0, Channels.IPTV_UAS.lastIndex)] else Channels.UA

    /** v2.72 (IPTV-only 403 fix) — IPTV section ki playback UA chain: channel ka apna
     *  KODIPROP/EXTVLCOPT UA (jaise VZY ka Chrome) pehle, phir Channels.IPTV_PLAY_UAS pura set.
     *  Pehle hdrUa set hone par UA rotation dead thi (har attempt par wahi UA → 403 loop).
     *  SIRF isIptv() me use hota hai — Live TV (worker/jio/sflex mirror) purani
     *  playerUa() + IPTV_UAS chain se hi chalta hai, untouched. */
    private fun iptvUaChain(): List<String> {
        val hdrUa = ch.headers.entries.firstOrNull { it.key.equals("User-Agent", true) }?.value
        return (listOfNotNull(hdrUa) + Channels.IPTV_PLAY_UAS).distinct()
    }

    private fun iptvUa(): String {
        val chain = iptvUaChain()
        return chain[uaIdx.coerceIn(0, chain.lastIndex)]
    }

    private fun iptvUaLastIndex(): Int = iptvUaChain().lastIndex

    /** ClearKey license URL → JSON {keys:[{kty,k,kid}]} (base64url, sflex keylicense style).
     *  null = keys nahi mile (UA retry upar handle hota hai).
     *  v2.71 — TiviMate transport: OkHttp (getTextOk), HttpURLConnection nahi. */
    private fun clearKeyJsonFromUrl(url: String): String? {
        val t = Channels.getTextOk(url, playerUa(), 12_000)
        val keys = JSONObject(t).optJSONArray("keys") ?: return null
        val out = JSONArray()
        for (k in 0 until keys.length()) {
            val e = keys.optJSONObject(k) ?: continue
            val kk = e.optString("k").trim()
            val kid = e.optString("kid").trim()
            if (kk.isEmpty() || kid.isEmpty()) continue
            out.put(JSONObject().put("kty", "oct").put("k", kk).put("kid", kid))
        }
        if (out.length() == 0) return null
        return JSONObject().put("type", "temporary").put("keys", out).toString()
    }

    // ---------- TiviMate-style IPTV player banner (sirf IPTV section) ----------

    /** TiviMate banner: [number] [logo] [name / now + progress / next] + pause, clock top-right. */
    private fun showTm() {
        if (!isIptv()) return
        val now = System.currentTimeMillis()
        tmNumBox.text = "${index + 1}"
        tmName.text = ch.name
        LiveLogo.load(tmLogo, ch.logo)
        val p = Iptv.programAt(ch, now)
        if (p != null) {
            tmNow.text = "${Iptv.fmtHM(p.st)} - ${Iptv.fmtHM(p.en)}   ${p.t.take(48)}"
            tmProg.max = ((p.en - p.st) / 1000).toInt().coerceAtLeast(1)
            tmProg.progress = ((now - p.st) / 1000).toInt().coerceIn(0, tmProg.max)
            val nx = Iptv.programNext(ch, p.en)
            tmNext.text = if (nx != null) "Next  ${Iptv.fmtHM(nx.st)}   ${nx.t.take(48)}" else ""
        } else {
            tmNow.text = "No information"
            tmProg.max = 1
            tmProg.progress = 0
            tmNext.text = ""
        }
        tmPanel.visibility = View.VISIBLE
        h.removeCallbacks(tmHideP)
        h.postDelayed(tmHideP, 6000)
        tmPause.requestFocus()
    }

    private fun hideTm() {
        tmPanel.visibility = View.GONE
        h.removeCallbacks(tmHideP)
    }

    /** Remote 0-9 → channel number entry (TiviMate): 3 digit poore ya 1.8s shaant pe zap. */
    private fun digit(d: Int) {
        if (!isIptv()) return
        if (tmDigits.length >= 3) clearDigits()
        tmDigits += d.toString()
        tmNum.text = tmDigits
        tmNum.visibility = View.VISIBLE
        digitH?.let { h.removeCallbacks(it) }
        if (tmDigits.length >= 3) zapToNum()
        else {
            val r = Runnable { zapToNum() }
            digitH = r
            h.postDelayed(r, 1800)
        }
    }

    private fun clearDigits() {
        digitH?.let { h.removeCallbacks(it) }
        digitH = null
        tmDigits = ""
        tmNum.visibility = View.GONE
    }

    private fun zapToNum() {
        val n = tmDigits.toIntOrNull()
        clearDigits()
        if (n == null || queue.isEmpty()) return
        index = (n - 1).coerceIn(0, queue.size - 1)
        errorPanel.visibility = View.GONE
        start(queue[index])
        showTm()
    }

    private val listener = object : Player.Listener {
        override fun onPlaybackStateChanged(state: Int) {
            loading.visibility = if (state == Player.STATE_BUFFERING) View.VISIBLE else View.GONE
            if (state == Player.STATE_READY) {
                if (isIptv()) showTm()   // v2.64 — TiviMate banner (6s auto-hide) + clock
                else { controls.visibility = View.VISIBLE; btnPlay.requestFocus(); poke() }
            }
        }
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            btnPlay.setImageResource(if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play)
            tmPause.setImageResource(if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play)
        }
        override fun onPlayerError(error: PlaybackException) {
            // v2.57 — AUTO SERVER SWITCH (user: "same channel ek me na chale to auto switch
            // server"): pehle AGLE workers (fresh-token mirrors), phir backup, phir fresh
            // link, phir doosre server tabs — last me hi error panel.
            // v2.64 — IPTV: sabse pehle UA failover (sflex kuch UAs block karta hai; VLC →
            // app UA → okhttp chain se wahi stream dobara), phir error panel — user playlists
            // ke static URLs hain, worker/backup/cross-server chain unpe lagoo hi nahi.
            // v2.67 — sflex.live MIRROR channels (TV tab me) bhi isi UA failover chain me:
            // sflex kuch UAs (Mi TV/Chrome-style) ko 302→google block karta hai.
            if (isIptv() || sflexMirror) {
                // v2.72 — IPTV apni lambi chain (iptvUaChain) poora try karta hai; sflex mirror
                // (Live TV) purani IPTV_UAS bound se hi — untouched
                if (uaIdx < (if (isIptv()) iptvUaLastIndex() else Channels.IPTV_UAS.lastIndex)) {
                    uaIdx++
                    loadingText.text = "${ch.name} — doosre player UA se try kar rahe hain…"
                    play(ch.url)
                } else if (!playingBackup && ch.backup.isNotEmpty()) {
                    // v2.65 — same channel doosri playlist par hai (backup stream):
                    // UA chain reset karke backup URL try (ZioTvPlus ↔ VZY cross-server)
                    playingBackup = true
                    uaIdx = 0
                    loadingText.text = "${ch.name} — backup playlist se try kar rahe hain…"
                    play(ch.backup)
                } else if (sflexMirror && !mirrorToWorkerDone) {
                    // v2.68 — sflex MIRROR fail: ASLI worker chain pe wapas (v2.67 me yahan
                    // DEAD-END tha — mirror fail to channel pakka mar jata tha, worker kabhi
                    // try nahi hota tha. Ab mirror = sirf fallback, worker hi primary hai.)
                    mirrorToWorkerDone = true
                    sflexMirror = false
                    uaIdx = 0
                    hideTm()
                    loadingText.text = "${ch.name} — main server se try kar rahe hain…"
                    loading.visibility = View.VISIBLE
                    resolveWorker(lastWorkerUrl)
                } else if (!freshRetried) {
                    // v2.65 — sflex CDN tokens 6h me expire: list dobara fetch karke FRESH URL
                    freshRetry()
                } else {
                    val msg = error.cause?.message ?: error.errorCodeName
                    // v2.72 — IPTV: error me kitne UA try hue + last UA dikhe (asli wajah
                    // samajhne ke liye: "Response code: 403" + kaunsa UA). Live TV text same.
                    val uaNote = if (isIptv()) "\n(${iptvUaChain().size} UA try kiye, last: ${iptvUa()})" else ""
                    loading.visibility = View.GONE
                    hideTm()
                    errorText.text = "${ch.name} nahi chal raha\n" + msg + uaNote
                    errorPanel.visibility = View.VISIBLE
                    findViewById<View>(R.id.btnRetry).requestFocus()
                    Report.send("iptv_${ch.name}".replace(" ", "_"), "IPTV nahi chala: ${ch.name}", msg)
                }
                return
            }
            if (ch.url.contains("?id=") && ch.url.contains("workers.dev") && triedW.size < Channels.WORKERS_ALL.size) {
                resolveWorker(ch.url)
            } else if (!playingBackup && ch.backup.isNotEmpty()) {
                playingBackup = true
                play(ch.backup)
            } else if (!freshRetried) {
                freshRetry()
            } else if (!crossRetried) {
                // 404 / mara hua link: wahi channel DOOSRE server par dhoondo
                crossServerRetry()
            } else {
                val msg = error.cause?.message ?: error.errorCodeName
                loading.visibility = View.GONE
                controls.visibility = View.GONE
                errorText.text = "${ch.name} nahi chal raha\n" + msg
                errorPanel.visibility = View.VISIBLE
                findViewById<View>(R.id.btnRetry).requestFocus()
                Report.send("live_${ch.id.ifEmpty { ch.name }}", "Live TV nahi chala: ${ch.name}", msg)
            }
        }
    }

    /**
     * Purana link mar chuka (403/token expire) — server se fresh list lekar isi channel ka
     * naya URL nikal ke ek baar aur try karte hain.
     */
    private fun freshRetry() {
        freshRetried = true
        errorPanel.visibility = View.GONE
        controls.visibility = View.GONE
        loadingText.text = "${ch.name} — naya link lekar try kar rahe hain…"
        loading.visibility = View.VISIBLE
        App.inst.io.launch {
            val fresh = try {
                if (isIptv()) {
                    // v2.65 — IPTV: playlists dobara fetch (fresh token URLs + casing fallback)
                    // — SERVERS[3] ke sources khali hain, Channels.fetch 0 channels deta
                    Iptv.fetch(this@LivePlayActivity).firstOrNull { f ->
                        f.name.equals(ch.name, ignoreCase = true)
                    }
                } else {
                    val srv = Channels.SERVERS[section.coerceIn(0, Channels.SERVERS.lastIndex)]
                    Channels.fetch(srv).firstOrNull { f ->
                        (ch.id.isNotEmpty() && f.id == ch.id) || f.name.equals(ch.name, ignoreCase = true)
                    }
                }
            } catch (_: Throwable) { null }
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (fresh != null) {
                    ch = fresh
                    playingBackup = false // fresh ka backup bhi try ho sake
                    // v2.68 — naya link = NAYA mauka: workers + mirror chain reset (auto server switch)
                    triedW.clear(); mirrorTried = false; mirrorToWorkerDone = false
                    lastWorkerUrl = if (fresh.url.contains("?id=")) fresh.url else ""
                    val q = queue.toMutableList()
                    if (index in q.indices) q[index] = fresh
                    queue = q
                    play(fresh.url)
                } else {
                    // isi server me hi nahi mila — seedha doosre servers dekho
                    crossServerRetry()
                }
            }
        }
    }

    /**
     * 404/dead link ka pakka ilaaj: isi channel ko baaki servers me naam se dhoondo
     * (cache pehle, warna live fetch) aur wahan ke URL se chalao.
     */
    private fun crossServerRetry() {
        crossRetried = true
        errorPanel.visibility = View.GONE
        controls.visibility = View.GONE
        loadingText.text = "${ch.name} — dusre server me dhoond rahe hain…"
        loading.visibility = View.VISIBLE
        App.inst.io.launch {
            // section-guard: TV channel sirf TV servers (0 until IPTV) me, IPTV channel sirf IPTV me
            val cur = section.coerceIn(0, Channels.SERVERS.lastIndex)
            val range = if (cur == Channels.IPTV_SERVER) intArrayOf(Channels.IPTV_SERVER)
                        else IntArray(Channels.IPTV_SERVER) { it }  // v2.53 — Live TV alag, IPTV me cross-search nahi
            var found: Channel? = null
            for (i in range) {
                if (i == cur) continue
                found = try {
                    val cached = Channels.loadCache(app, i)
                    val list = if (cached.isNotEmpty()) cached else Channels.fetch(Channels.SERVERS[i])
                    list.firstOrNull { f -> sameChannel(f, ch) }
                } catch (_: Throwable) { null }
                if (found != null) break
            }
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                val f = found
                if (f != null) {
                    ch = f
                    playingBackup = false   // naye server ka backup bhi chalega
                    freshRetried = true     // wapas purane server ke fresh link pe nahi jana
                    // v2.68 — naya server = poora chain fresh: workers reset (auto server switch)
                    triedW.clear(); mirrorTried = false; mirrorToWorkerDone = false
                    lastWorkerUrl = if (f.url.contains("?id=")) f.url else ""
                    val q = queue.toMutableList()
                    if (index in q.indices) q[index] = f
                    queue = q
                    play(f.url)
                } else {
                    loading.visibility = View.GONE
                    errorPanel.visibility = View.VISIBLE
                    errorText.text = "${ch.name} nahi chal raha\nSab servers me try kar liya — thodi der baad dobara"
                    findViewById<View>(R.id.btnRetry).requestFocus()
                    Report.send("live_${ch.id.ifEmpty { ch.name }}", "Live TV nahi chala: ${ch.name}", "backup + fresh + dusre servers — sab fail")
                }
            }
        }
    }

    /** Same channel ka strict match: id barabar, ya naam ke beech ke spaces/-/_ hata ke barabar. */
    private fun sameChannel(a: Channel, b: Channel): Boolean {
        if (a.id.isNotEmpty() && a.id == b.id) return true
        fun norm(s: String) = s.lowercase().replace(Regex("[^a-z0-9]"), "")
        val na = norm(a.name); val nb = norm(b.name)
        return na.isNotEmpty() && na == nb
    }

    // ---------- controls ----------
    private fun togglePlay() { val p = player ?: return; if (p.isPlaying) p.pause() else p.play(); poke() }
    private fun poke() { h.removeCallbacks(hide); h.postDelayed(hide, 5000) }
    private fun showControls() { controls.visibility = View.VISIBLE; btnPlay.requestFocus(); poke() }

    private fun zap(delta: Int) {
        val q = queue
        if (q.isEmpty()) { finish(); return }
        index = ((index + delta) % q.size + q.size) % q.size
        errorPanel.visibility = View.GONE
        start(q[index])
    }

    override fun dispatchKeyEvent(e: KeyEvent): Boolean {
        if (e.action == KeyEvent.ACTION_DOWN) {
            val k = e.keyCode
            when (k) {
                KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_HEADSETHOOK -> { togglePlay(); return true }
                KeyEvent.KEYCODE_MEDIA_PLAY -> { player?.play(); if (isIptv()) showTm(); return true }
                KeyEvent.KEYCODE_MEDIA_PAUSE -> { player?.pause(); if (isIptv()) showTm() else showControls(); return true }
                KeyEvent.KEYCODE_MEDIA_NEXT -> { zap(1); if (isIptv()) showTm(); return true }
                KeyEvent.KEYCODE_MEDIA_PREVIOUS -> { zap(-1); if (isIptv()) showTm(); return true }
                KeyEvent.KEYCODE_MENU -> { finish(); return true }
            }
            if (errorPanel.visibility == View.VISIBLE) return super.dispatchKeyEvent(e) // dialog ke buttons apni nav
            // v2.64 — IPTV (TiviMate mode): 0-9 digit channel-entry, UP/DOWN zap + banner,
            // OK banner toggle (focused pause-button ka click pehle), LEFT/RIGHT banner.
            if (isIptv()) {
                val d = when (k) {
                    KeyEvent.KEYCODE_0, KeyEvent.KEYCODE_NUMPAD_0 -> 0
                    KeyEvent.KEYCODE_1, KeyEvent.KEYCODE_NUMPAD_1 -> 1
                    KeyEvent.KEYCODE_2, KeyEvent.KEYCODE_NUMPAD_2 -> 2
                    KeyEvent.KEYCODE_3, KeyEvent.KEYCODE_NUMPAD_3 -> 3
                    KeyEvent.KEYCODE_4, KeyEvent.KEYCODE_NUMPAD_4 -> 4
                    KeyEvent.KEYCODE_5, KeyEvent.KEYCODE_NUMPAD_5 -> 5
                    KeyEvent.KEYCODE_6, KeyEvent.KEYCODE_NUMPAD_6 -> 6
                    KeyEvent.KEYCODE_7, KeyEvent.KEYCODE_NUMPAD_7 -> 7
                    KeyEvent.KEYCODE_8, KeyEvent.KEYCODE_NUMPAD_8 -> 8
                    KeyEvent.KEYCODE_9, KeyEvent.KEYCODE_NUMPAD_9 -> 9
                    else -> -1
                }
                if (d >= 0) { digit(d); return true }
                when (k) {
                    KeyEvent.KEYCODE_DPAD_UP -> { zap(-1); showTm(); return true }
                    KeyEvent.KEYCODE_DPAD_DOWN -> { zap(1); showTm(); return true }
                    KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                        if (tmDigits.isNotEmpty()) zapToNum()
                        else if (currentFocus === tmPause) return super.dispatchKeyEvent(e) // pause click
                        else if (tmPanel.visibility == View.VISIBLE) hideTm() else showTm()
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT -> { showTm(); return true }
                }
                return super.dispatchKeyEvent(e)
            }
            when (k) {
                KeyEvent.KEYCODE_DPAD_UP -> { zap(-1); return true }
                KeyEvent.KEYCODE_DPAD_DOWN -> { zap(1); return true }
            }
            if (controls.visibility != View.VISIBLE) {
                when (k) {
                    KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> { togglePlay(); showControls(); return true }
                    KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT -> { showControls(); return true }
                }
            } else if (controls.visibility == View.VISIBLE) poke()
        }
        return super.dispatchKeyEvent(e)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        when {
            errorPanel.visibility == View.VISIBLE -> finish()
            // v2.64 — IPTV: pehle digit entry clear, phir banner hide, last me exit (TiviMate jaisa)
            isIptv() && tmDigits.isNotEmpty() -> clearDigits()
            isIptv() && tmPanel.visibility == View.VISIBLE -> hideTm()
            controls.visibility == View.VISIBLE && player?.isPlaying == true -> controls.visibility = View.GONE
            else -> @Suppress("DEPRECATION") super.onBackPressed()
        }
    }

    override fun onPause() { super.onPause(); player?.pause() }

    override fun onStop() {
        super.onStop()
        if (isFinishing) release()
    }

    override fun onDestroy() { super.onDestroy(); release() }

    private fun release() {
        h.removeCallbacksAndMessages(null)
        player?.release()
        player = null
    }
}
