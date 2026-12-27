package com.rgbotz.tv

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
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
    /** v2.58 — path-verify reject kar de to bhi well-formed jawab (fresh cookie+keys) ko
     *  last-resort rakho — tokenless backup se kahin behtar. */
    private var lastResort: Channel? = null
    /** Kaunsa section: TV (0..3) ya IPTV (4) — retry isi section ke servers me dhoondhta hai. */
    private var section = 0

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
        start(queue[index])
    }

    private fun start(c: Channel) {
        ch = c
        playingBackup = false
        freshRetried = false
        crossRetried = false
        triedW.clear()
        lastResort = null
        play(c.url)
    }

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
    private fun resolveWorker(url: String) {
        loading.visibility = View.VISIBLE
        errorPanel.visibility = View.GONE
        loadingText.text = "${ch.name} — fresh link le rahe hain…"
        val cid = url.substringAfter("id=").substringBefore("&").trim()
        val own = url.substringBefore("?id=").trim()   // channel ke tab ka apna worker
        val next = (listOf(own) + listOf(Channels.WORKER_PLUS, Channels.WORKER_INPLEX, Channels.WORKER_GEO))
            .distinct().filter { it.isNotEmpty() && it !in triedW }
        if (next.isEmpty() || cid.isEmpty()) {
            // v2.58 — sab workers khatam: PEHLE last-resort (fresh cookie+keys wala candidate,
            // path-verify ne reject kiya tha) — tokenless backup Jio pe mara hua hai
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
                val conn = URL("$w?id=$cid").openConnection() as HttpURLConnection
                conn.connectTimeout = 12_000
                conn.readTimeout = 12_000
                conn.setRequestProperty("User-Agent", Channels.UA)
                val t = conn.inputStream.bufferedReader().use { it.readText() }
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
                        if (raw.contains("jio.com") && headers.none { it.key.equals("User-Agent", true) })
                            headers["User-Agent"] = Channels.JIO_UA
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
        if (url.contains("?id=") && url.contains("workers.dev")) {
            resolveWorker(url)
            return
        }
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
        val http = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(12_000)
            .setReadTimeoutMs(12_000)
            .setUserAgent(Channels.UA)
        if (c.headers.isNotEmpty()) http.setDefaultRequestProperties(c.headers)
        val factory = DefaultMediaSourceFactory(DefaultDataSource.Factory(this, http))
        val plan = if (c.license.isNotEmpty()) drmPlan(c.license, c.licenseHeaders) else null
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

    private val listener = object : Player.Listener {
        override fun onPlaybackStateChanged(state: Int) {
            loading.visibility = if (state == Player.STATE_BUFFERING) View.VISIBLE else View.GONE
            if (state == Player.STATE_READY) { controls.visibility = View.VISIBLE; btnPlay.requestFocus(); poke() }
        }
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            btnPlay.setImageResource(if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play)
        }
        override fun onPlayerError(error: PlaybackException) {
            // v2.57 — AUTO SERVER SWITCH (user: "same channel ek me na chale to auto switch
            // server"): pehle AGLE workers (fresh-token mirrors), phir backup, phir fresh
            // link, phir doosre server tabs — last me hi error panel.
            if (ch.url.contains("?id=") && ch.url.contains("workers.dev") && triedW.size < 3) {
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
                val srv = Channels.SERVERS[section.coerceIn(0, Channels.SERVERS.lastIndex)]
                Channels.fetch(srv).firstOrNull { f ->
                    (ch.id.isNotEmpty() && f.id == ch.id) || f.name.equals(ch.name, ignoreCase = true)
                }
            } catch (_: Throwable) { null }
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (fresh != null) {
                    ch = fresh
                    playingBackup = false // fresh ka backup bhi try ho sake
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
                KeyEvent.KEYCODE_MEDIA_PLAY -> { player?.play(); return true }
                KeyEvent.KEYCODE_MEDIA_PAUSE -> { player?.pause(); showControls(); return true }
                KeyEvent.KEYCODE_MEDIA_NEXT -> { zap(1); return true }
                KeyEvent.KEYCODE_MEDIA_PREVIOUS -> { zap(-1); return true }
                KeyEvent.KEYCODE_MENU -> { finish(); return true }
            }
            if (errorPanel.visibility == View.VISIBLE) return super.dispatchKeyEvent(e) // dialog ke buttons apni nav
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
