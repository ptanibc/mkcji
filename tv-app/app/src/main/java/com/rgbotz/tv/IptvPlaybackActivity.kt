package com.rgbotz.tv

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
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
import androidx.media3.exoplayer.drm.HttpMediaDrmCallback
import androidx.media3.exoplayer.drm.MediaDrmCallback
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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

    // ---- v2.76 — TiviMate PLAYER CHANNEL-LIST overlay (OK/LEFT par khulta hai) ----
    // TiviMate ke player me LEFT = channel list panel (groups + channels + now-program),
    // video right me chalta rehta hai; OK = channel switch, BACK = band.
    private val listFmt = SimpleDateFormat("h:mm a", Locale.US)
    private lateinit var listPanel: LinearLayout
    private lateinit var listClock: TextView
    private lateinit var listChips: HorizontalScrollView
    private lateinit var listChipsRow: LinearLayout
    private lateinit var listRecycler: RecyclerView
    private lateinit var listAdapter: TmListAdapter
    private var listGroups: List<String> = emptyList()
    private var listSelGroup = "All"
    private var listOpen = false

    private val listClockT = object : Runnable {
        override fun run() {
            if (this@IptvPlaybackActivity::listClock.isInitialized && listOpen)
                listClock.text = Iptv.fmtHM(System.currentTimeMillis())
            h.postDelayed(this, 20_000)
        }
    }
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
        buildListPanel()                          // v2.76 — TiviMate player channel-list overlay
        h.post(listClockT)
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

    // ================= v2.76 — TiviMate PLAYER CHANNEL-LIST overlay =================

    private val cSide = Color.parseColor("#E812161E")   // panel bg (90% opaque)
    private val cRow = Color.parseColor("#161C26")
    private val cSel = Color.parseColor("#2E3A4D")
    private val cTxt = Color.parseColor("#C9D2DE")
    private val cDim = Color.parseColor("#77828F")
    private val cAcc = Color.parseColor("#4FA3E3")

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, r: Int): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(r).toFloat() }

    /** TiviMate player ka LEFT panel: clock header + group chips + channel rows. */
    private fun buildListPanel() {
        listPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(cSide)
            visibility = View.GONE
            elevation = dp(8).toFloat()
        }
        // header: clock
        listClock = TextView(this).apply {
            setTextColor(cAcc); textSize = 15f; typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(16), dp(12), dp(16), dp(4))
        }
        listPanel.addView(listClock)
        // group chips
        listChips = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }
        listChipsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(10), dp(4), dp(10), dp(6))
        }
        listChips.addView(listChipsRow)
        listPanel.addView(listChips)
        // channel rows
        listRecycler = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@IptvPlaybackActivity)
            itemAnimator = null
        }
        listAdapter = TmListAdapter()
        listRecycler.adapter = listAdapter
        listPanel.addView(listRecycler, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
        // player ke root (pv ka parent FrameLayout) me add — left edge, full height
        (findViewById<View>(R.id.pv).parent as ViewGroup).addView(listPanel,
            ViewGroup.LayoutParams(dp(360), ViewGroup.LayoutParams.MATCH_PARENT))
    }

    private fun rebuildChips() {
        listChipsRow.removeAllViews()
        val cats = linkedSetOf("All")
        queue.forEach { if (it.category.isNotBlank()) cats.add(it.category) }
        listGroups = cats.toList()
        for (g in listGroups) {
            val chip = TextView(this).apply {
                text = g; setTextColor(if (g == listSelGroup) cAcc else cDim)
                textSize = 13f; typeface = Typeface.DEFAULT_BOLD
                setPadding(dp(12), dp(6), dp(12), dp(6))
                background = rounded(if (g == listSelGroup) cSel else Color.TRANSPARENT, 14)
                isFocusable = true
            }
            chip.setOnFocusChangeListener { v, f ->
                // focus par accent; focus-loss par selected chip accent hi rahe (TiviMate jaisa)
                (v as TextView).setTextColor(when { f -> cAcc; listSelGroup == g -> cAcc; else -> cDim })
            }
            chip.setOnClickListener { setListGroup(g) }
            listChipsRow.addView(chip)
        }
    }

    private fun setListGroup(g: String) {
        listSelGroup = g
        rebuildChips()
        listAdapter.refilter()
        // focus current channel row (agar filter me hai)
        val pos = listAdapter.posOfIndex(index)
        if (pos >= 0) listRecycler.scrollToPosition(pos)
        listChipsRow.requestFocus()
    }

    private fun showList() {
        if (listOpen) return
        listOpen = true
        hideTm()
        rebuildChips()
        listAdapter.refilter()
        listPanel.visibility = View.VISIBLE
        val pos = listAdapter.posOfIndex(index)
        if (pos >= 0) {
            listRecycler.scrollToPosition(pos)
            listRecycler.post { listAdapter.focusPos(pos) }
        } else listRecycler.post { listChips.requestFocus() }
    }

    private fun hideList() {
        if (!listOpen) return
        listOpen = false
        listPanel.visibility = View.GONE
    }

    /** TiviMate list rows: number + logo + name + ab-chal-raha program. */
    private inner class TmListAdapter : RecyclerView.Adapter<TmListAdapter.Row>() {
        private val items = ArrayList<Pair<Int, Channel>>()   // queue-index to channel
        private var focusV: View? = null

        init { setHasStableIds(true) }

        fun refilter() {
            items.clear()
            val q = queue
            for (i in q.indices) {
                val c = q[i]
                if (listSelGroup == "All" || c.category.equals(listSelGroup, true)) items.add(i to c)
            }
            notifyDataSetChanged()
        }

        fun posOfIndex(queueIdx: Int): Int = items.indexOfFirst { it.first == queueIdx }

        fun focusPos(pos: Int) {
            val vh = listRecycler.findViewHolderForAdapterPosition(pos) as? Row
            vh?.row?.requestFocus()
        }

        override fun getItemCount(): Int = items.size
        override fun getItemId(position: Int): Long = items[position].first.toLong()

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Row {
            val row = LinearLayout(parent.context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(10), dp(7), dp(10), dp(7))
                isFocusable = true
                descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
            }
            val num = TextView(parent.context).apply {
                setTextColor(cDim); textSize = 12f; minWidth = dp(30)
                gravity = Gravity.CENTER
            }
            val logo = ImageView(parent.context).apply {
                layoutParams = LinearLayout.LayoutParams(dp(34), dp(34))
                scaleType = ImageView.ScaleType.FIT_CENTER
                setPadding(dp(2), dp(2), dp(6), dp(2))
            }
            val col = LinearLayout(parent.context).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            val name = TextView(parent.context).apply {
                setTextColor(cTxt); textSize = 14.5f; maxLines = 1
            }
            val now = TextView(parent.context).apply {
                setTextColor(cDim); textSize = 11.5f; maxLines = 1
            }
            col.addView(name); col.addView(now)
            row.addView(num); row.addView(logo); row.addView(col)
            row.layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            (row.layoutParams as RecyclerView.LayoutParams).setMargins(dp(4), dp(2), dp(4), dp(2))
            return Row(row, num, logo, name, now)
        }

        override fun onBindViewHolder(holder: Row, position: Int) {
            val (qi, c) = items[position]
            holder.num.text = "${qi + 1}"
            holder.name.text = c.name
            IptvLogo.load(holder.logo, c.logo)
            val p = Iptv.programAt(c, System.currentTimeMillis())
            holder.now.text = p?.let { listFmt.format(Date(it.st)) + "  " + it.t.take(40) } ?: ""
            val cur = qi == index
            holder.row.background = rounded(if (cur) cSel else cRow, 10)
            holder.row.setOnFocusChangeListener { v, f ->
                if (f) {
                    focusV?.background = rounded(cRow, 10)
                    v.background = rounded(if (qi == index) cSel else Color.parseColor("#26303F"), 10)
                    focusV = v
                    listRecycler.post { listRecycler.scrollToPosition(holder.bindingAdapterPosition) }
                }
            }
            holder.row.setOnClickListener {
                listOpen = false
                listPanel.visibility = View.GONE
                if (qi != index) {
                    index = qi
                    errorPanel.visibility = View.GONE
                    start(queue[index])
                    showTm()
                }
            }
        }

        inner class Row(val row: View, val num: TextView, val logo: ImageView,
                        val name: TextView, val now: TextView) : RecyclerView.ViewHolder(row)
    }

    /** Channel stream: ClearKey-URL wale channels pehle keys laate hain, phir player.
     *  v2.78 — keys fetch ab poora UA chain (TiviMate pehla, DESKTOP last) + per-UA 2 attempts
     *  + 1h cache (IptvNet.ClearKey). Inline fetch fail ho to PLAYER PHIR BHI START hota hai:
     *  media3 ka ClearKey CDM license server par khud POST karta hai (live-tested: POST bhi
     *  200+keys deta hai) — TiviMate jaisa, "keys nahi mili" par player band nahi hota. */
    private fun play(url: String) {
        val c = ch
        // v2.64 — ClearKey-over-URL: #KODIPROP license_type=clearkey + license_key=<http URL>
        // (sflex keylicense/{keys:[{kty,k,kid}]}) → URL ClearKey JSON deta hai, Widevine NAHI.
        if (c.license.startsWith("http") && c.licenseHeaders["X-ClearKey-Url"] == "1") {
            loadingText.text = "${c.name} — DRM keys le rahe hain…"
            loading.visibility = View.VISIBLE
            errorPanel.visibility = View.GONE
            App.inst.io.launch {
                val (json, fail) = try { IptvNet.ClearKey.fetchJson(c.license, IptvNet.ClearKey.chain(null)) }
                    catch (_: Throwable) { null to "ClearKey fetch crash" }
                runOnUiThread {
                    if (isFinishing || isDestroyed) return@runOnUiThread
                    if (!json.isNullOrEmpty()) {
                        startPlayer(url, json)
                    } else {
                        // v2.78 fallback — direct license callback: media3 khud POST karega.
                        keyFailNote = fail
                        loadingText.text = "${c.name} — direct license try kar rahe hain…"
                        loading.visibility = View.VISIBLE
                        startPlayer(url, null, c.license)
                    }
                }
            }
            return
        }
        startPlayer(url, null)
    }

    /** v2.78 — inline key-fetch fail hone par ki asli wajah (error panel me dikhati hain). */
    private var keyFailNote: String = ""

    private fun startPlayer(url: String, inlineKey: String?, directKeyUrl: String? = null) {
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
        // v2.78 — directKeyUrl: inline fetch fail hone par media3 ka ClearKey CDM khud license
        // URL par POST karta hai (sflex keylicense POST bhi keys deta hai — live-tested)
        val plan = when {
            !inlineKey.isNullOrEmpty() -> DrmPlan(C.CLEARKEY_UUID, inlineKey, null)
            directKeyUrl != null -> DrmPlan(C.CLEARKEY_UUID, null, null)
            c.license.isNotEmpty() -> drmPlan(c.license, c.licenseHeaders)
            else -> null
        }
        if (plan?.inlineJson != null) {
            // ClearKey ki keys bina network ke inline — ExoPlayer ka default callback data: URI pe HTTP
            // karne lagta hai aur "unknown protocol: data" error deta hai (Mi TV wala bug)
            val drm = DefaultDrmSessionManager.Builder()
                .setUuidAndExoMediaDrmProvider(plan.uuid, FrameworkMediaDrm.DEFAULT_PROVIDER)
                .build(InlineClearKey(plan.inlineJson))
            factory.setDrmSessionManagerProvider { drm }
        } else if (plan != null && directKeyUrl != null) {
            // v2.78 — direct ClearKey callback: multi-session + clear-samples, TiviMate behaviour
            val drm = DefaultDrmSessionManager.Builder()
                .setUuidAndExoMediaDrmProvider(C.CLEARKEY_UUID, FrameworkMediaDrm.DEFAULT_PROVIDER)
                .setMultiSession(true)
                .setPlayClearSamplesWithoutKeys(true)
                .build(HttpMediaDrmCallback(directKeyUrl, /* forceDefaultLicenseUrl = */ true,
                    OkHttpDataSource.Factory(IptvNet.IPTV_HTTP).setUserAgent(IptvNet.TIVIMATE_UA)))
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

    /** v2.78 — keys fetch ab IptvNet.ClearKey (poora UA chain + retry + cache) karta hai,
     *  isliye purana playerUa() (IPTV_UAS[uaIdx] — 4-entry list ka mismatch bug) hata diya. */
    private fun iptvUaChain(): List<String> {
        val hdrUa = ch.headers.entries.firstOrNull { it.key.equals("User-Agent", true) }?.value
        return (listOf(IptvNet.TIVIMATE_UA, "VLC/3.0.21") + listOfNotNull(hdrUa) +
            IptvNet.IPTV_PLAY_UAS.filter { it != IptvNet.TIVIMATE_UA && it != "VLC/3.0.21" }).distinct()
    }

    private fun iptvUa(): String {
        val chain = iptvUaChain()
        return chain[uaIdx.coerceIn(0, chain.lastIndex)]
    }

    private fun iptvUaLastIndex(): Int = iptvUaChain().lastIndex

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
            // Error chain: UA failover (har 403-retry khud naya 302/token leta hai — sflex
            // manifest har request par fresh __hdnea__ deta hai) -> backup playlist stream ->
            // fresh playlist fetch -> error panel.
            // v2.78 — DRM-class error par ClearKey cache invalidate (server keys rotate hue
            // honge) — agla play() fresh keys laayega, stale 1h cache loop nahi banega.
            if (error.errorCode in 4001..4009) IptvNet.ClearKey.invalidate()
            // v2.77 — v2.76 wala "403 par chain chhod ke seedha fresh-fetch" HATA diya: VZY panel
            // pe okhttp=403/VLC=200 hai, isliye pehle chain ghumaana SAHI hai (VLC doosre par hi
            // chal jata hai); fresh-fetch beech me daalne se hi 3-4 extra WAF-hit ho rahe the.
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
                // sflex CDN tokens 6h me expire: list dobara fetch karke FRESH URL
                freshRetry()
            } else {
                val msg = error.cause?.message ?: error.errorCodeName
                // v2.72 — IPTV: error me kitne UA try hue + last UA dikhe (asli wajah
                // samajhne ke liye: "Response code: 403" + kaunsa UA).
                // v2.80 — diagnostics (fail/keys) PEHLE, UA note LAST — error panel maxLines
                // cap me sabse zaroori info bachti hai (overflow fix).
                val fail = IptvNet.lastFailure
                val keyNote = if (keyFailNote.isNotEmpty()) "\nkeys: ${keyFailNote.take(140)}" else ""
                val uaNote = (if (fail.isNotEmpty()) "\nfail: $fail" else "") + keyNote +
                    "\n(${iptvUaChain().size} UA try kiye, last: ${iptvUa()})"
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
        uaIdx = 0                       // v2.76 — fresh URL par chain ka PEHLA (TiviMate) UA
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
                KeyEvent.KEYCODE_DPAD_UP -> {
                    // v2.76 — list khula hai to UP/DOWN list me hi navigate ho (TiviMate jaisa);
                    // top chip pe ho to list row pe aao — native focus dekh lega
                    if (listOpen) return super.dispatchKeyEvent(e)
                    zap(-1); showTm(); return true
                }
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    if (listOpen) return super.dispatchKeyEvent(e)
                    zap(1); showTm(); return true
                }
                KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                    if (listOpen) return super.dispatchKeyEvent(e)   // row/chip click — native
                    if (tmDigits.isNotEmpty()) zapToNum()
                    else if (currentFocus === tmPause) return super.dispatchKeyEvent(e) // pause click
                    else if (tmPanel.visibility == View.VISIBLE) hideTm() else showTm()
                    return true
                }
                KeyEvent.KEYCODE_DPAD_LEFT -> {
                    // v2.76 — TiviMate: player me LEFT = channel LIST panel
                    if (listOpen) return super.dispatchKeyEvent(e)   // chips scroll — native
                    showList(); return true
                }
                KeyEvent.KEYCODE_DPAD_RIGHT -> {
                    if (listOpen) return super.dispatchKeyEvent(e)   // chips scroll — native
                    showTm(); return true
                }
            }
            return super.dispatchKeyEvent(e)
        }
        return super.dispatchKeyEvent(e)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        when {
            errorPanel.visibility == View.VISIBLE -> finish()
            // v2.76 — list panel pehle band (TiviMate jaisa), phir digits, phir banner, last me exit
            listOpen -> hideList()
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
