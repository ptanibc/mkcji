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

@OptIn(UnstableApi::class)
/**
 * v2.73 - IPTV PLAYER — Live TV ke player se POORA ALAG.
 *
 * Pehle ek hi player dono ke liye tha (TV + IPTV branches ek file me). Ab IPTV ka apna player
 * hai: TiviMate-style banner, 0-9 channel entry, UA failover chain (IptvNet), ClearKey-URL +
 * Widevine license, backup/fresh-link retry. Har line yahan purane IPTV path ka verbatim copy
 * hai - sirf Live TV wale branches (workers, npoint, sflex mirror, cross-server) nahi hain.
 * Live TV wali activities ko ye file reference nahi karti (sirf `Channel` model common).
 */
class IptvPlaybackActivity : BaseActivity() {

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

    /** Playback UA chain ka index (iptvUaChain: channel-ka-UA + IptvNet.IPTV_PLAY_UAS). */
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
            tmClock.text = Iptv.fmtHM(System.currentTimeMillis())
            h.postDelayed(this, 20_000)
        }
    }

    companion object {
        @Volatile var queue: List<Channel> = emptyList()
    }

    private val hide = Runnable { if (player?.isPlaying == true) controls.visibility = View.GONE }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // chalte hue screensaver/screen-off na aaye
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContentView(R.layout.activity_iptv_play)
        if (queue.isEmpty()) { finish(); return }
        index = (intent.getIntExtra("index", 0).coerceIn(0, queue.size - 1))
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
        controls.visibility = View.GONE          // IPTV me purane buttons nahi — TiviMate banner
        tmClock.visibility = View.VISIBLE        // TiviMate: clock top-right hamesha
        h.post(tmClockT)
        start(queue[index])
    }

    private fun start(c: Channel) {
        ch = c
        playingBackup = false
        freshRetried = false
        uaIdx = 0
        clearDigits()
        play(c.url)
    }

    /** Channel stream: ClearKey-URL wale channels pehle keys laate hain, phir player. */
    private fun play(url: String) {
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
                    } else if (uaIdx < iptvUaLastIndex()) {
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

    private fun startPlayer(url: String, inlineKey: String?) {
        val c = ch
        loadingText.text = "${c.name} connect ho raha hai…"
        findViewById<TextView>(R.id.title).text = c.name
        findViewById<TextView>(R.id.meta).text = buildString {
            append("Channel ${index + 1}/${queue.size}")
            if (c.category.isNotEmpty()) append(" · ").append(c.category)
            if (playingBackup) append(" · backup stream")
            // v2.60 — TiviMate player parity: IPTV channel pe EPG "ab chal raha" + next
            val now = System.currentTimeMillis()
            Iptv.programAt(c, now)?.let { p ->
                append("\n▶ ").append(Iptv.fmtHM(p.st)).append("–").append(Iptv.fmtHM(p.en))
                    .append("  ").append(p.t.take(50))
                Iptv.programNext(c, p.en)?.let { n -> append("\nNext: ").append(Iptv.fmtHM(n.st)).append("  ").append(n.t.take(40)) }
            }
        }
        player?.release()
        val rf = DefaultRenderersFactory(this)
            .setExtensionRendererMode(if (app.prefs.softAudio) DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER else DefaultRenderersFactory.EXTENSION_RENDERER_MODE_ON)
            .setEnableDecoderFallback(true)
        // Stream UA: channel-ka-apna UA + IptvNet.IPTV_PLAY_UAS chain (iptvUa()); baaki headers as-is
        val otherHdrs = c.headers.filter { !it.key.equals("User-Agent", true) }
        val http: androidx.media3.datasource.DataSource.Factory =
            OkHttpDataSource.Factory(IptvNet.IPTV_HTTP)
                // v2.72 — IPTV: channel-ka-UA + IPTV_PLAY_UAS combined chain (rotation live)
                .setUserAgent(iptvUa())
                .setDefaultRequestProperties(otherHdrs)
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
        if (plan != null && plan.config != null) {
            val cb = androidx.media3.exoplayer.drm.HttpMediaDrmCallback(
                plan.config.licenseUri?.toString(), false,
                // v2.72 — license request bhi stream wale hi chain UA se (VZY widevine.php
                // 'okhttp/5.5.1' UA par 403 deta hai — live test; TiviMate bhi same UA bhejta hai)
                OkHttpDataSource.Factory(IptvNet.IPTV_HTTP).setUserAgent(iptvUa())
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

    /** Keys fetch ka UA — playlist-fetch chain (IptvNet.IPTV_UAS) uaIdx se (purana IPTV behaviour). */
    private fun playerUa(): String =
        IptvNet.IPTV_UAS[uaIdx.coerceIn(0, IptvNet.IPTV_UAS.lastIndex)]

    /** Playback UA chain (v2.72 403-fix): channel ka apna KODIPROP/EXTVLCOPT UA pehle, phir IptvNet.IPTV_PLAY_UAS pura set.
     *  uaIdx isi chain me ghoomta hai (onPlayerError). */
    private fun iptvUaChain(): List<String> {
        val hdrUa = ch.headers.entries.firstOrNull { it.key.equals("User-Agent", true) }?.value
        return (listOfNotNull(hdrUa) + IptvNet.IPTV_PLAY_UAS).distinct()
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
        val t = IptvNet.getTextOk(url, playerUa(), 12_000)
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

    private fun showTm() {
        val now = System.currentTimeMillis()
        tmNumBox.text = "${index + 1}"
        tmName.text = ch.name
        IptvLogo.load(tmLogo, ch.logo)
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

    private fun digit(d: Int) {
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
                showTm()   // TiviMate banner (6s auto-hide) + clock
            }
        }
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            btnPlay.setImageResource(if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play)
            tmPause.setImageResource(if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play)
        }
        override fun onPlayerError(error: PlaybackException) {
            // Error chain: UA failover (poora chain) -> backup playlist stream -> fresh link -> error panel
            if (uaIdx < iptvUaLastIndex()) {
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
            } else if (!freshRetried) {
                // v2.65 — sflex CDN tokens 6h me expire: list dobara fetch karke FRESH URL
                freshRetry()
            } else {
                val msg = error.cause?.message ?: error.errorCodeName
                // v2.72 — IPTV: error me kitne UA try hue + last UA dikhe (asli wajah
                // samajhne ke liye: "Response code: 403" + kaunsa UA).
                val fail = IptvNet.lastFailure
                val uaNote = "\n(${iptvUaChain().size} UA try kiye, last: ${iptvUa()})" +
                    (if (fail.isNotEmpty()) "\nfail: $fail" else "")
                loading.visibility = View.GONE
                hideTm()
                errorText.text = "${ch.name} nahi chal raha\n" + msg + uaNote
                errorPanel.visibility = View.VISIBLE
                findViewById<View>(R.id.btnRetry).requestFocus()
                Report.send("iptv_${ch.name}".replace(" ", "_"), "IPTV nahi chala: ${ch.name}", msg)
            }
            return
        }
    }

    /** Purana link mar chuka — playlists dobara fetch karke isi channel ka fresh URL ek baar aur try. */
    private fun freshRetry() {
        freshRetried = true
        errorPanel.visibility = View.GONE
        controls.visibility = View.GONE
        loadingText.text = "${ch.name} — naya link lekar try kar rahe hain…"
        loading.visibility = View.VISIBLE
        App.inst.io.launch {
            val fresh = try {
                // v2.65 — IPTV: playlists dobara fetch (fresh token URLs + casing fallback)
                Iptv.fetch(this@IptvPlaybackActivity).firstOrNull { f ->
                    f.name.equals(ch.name, ignoreCase = true)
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
                    // fresh link bhi nahi mila — sab try ho gaya
                    loading.visibility = View.GONE
                    errorPanel.visibility = View.VISIBLE
                    errorText.text = "${ch.name} nahi chal raha\nSab servers me try kar liye — thodi der baad dobara"
                    findViewById<View>(R.id.btnRetry).requestFocus()
                    Report.send("iptv_${ch.id.ifEmpty { ch.name }}", "IPTV nahi chala: ${ch.name}", "backup + fresh link — sab fail")
                }
            }
        }
    }

    private fun togglePlay() { val p = player ?: return; if (p.isPlaying) p.pause() else p.play(); poke() }
    private fun poke() { h.removeCallbacks(hide); h.postDelayed(hide, 5000) }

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
                KeyEvent.KEYCODE_MEDIA_PLAY -> { player?.play(); showTm(); return true }
                KeyEvent.KEYCODE_MEDIA_PAUSE -> { player?.pause(); showTm(); return true }
                KeyEvent.KEYCODE_MEDIA_NEXT -> { zap(1); showTm(); return true }
                KeyEvent.KEYCODE_MEDIA_PREVIOUS -> { zap(-1); showTm(); return true }
                KeyEvent.KEYCODE_MENU -> { finish(); return true }
            }
            if (errorPanel.visibility == View.VISIBLE) return super.dispatchKeyEvent(e) // dialog ke buttons apni nav
            // v2.64 — IPTV (TiviMate mode): 0-9 digit channel-entry, UP/DOWN zap + banner,
            // OK banner toggle (focused pause-button ka click pehle), LEFT/RIGHT banner.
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
        return super.dispatchKeyEvent(e)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        when {
            errorPanel.visibility == View.VISIBLE -> finish()
            // v2.64 — IPTV: pehle digit entry clear, phir banner hide, last me exit (TiviMate jaisa)
            tmDigits.isNotEmpty() -> clearDigits()
            tmPanel.visibility == View.VISIBLE -> hideTm()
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
