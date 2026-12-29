package com.rgbotz.tv

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * v2.60 — IPTV ka TiviMate-STYLE EPG GUIDE (user ke TiviMate screenshots ke jaisa):
 *  - Left sidebar: Search, ★ Favourites (count), All channels (count), groups (counts), + ADD
 *  - Top: focused channel ka LIVE PREVIEW player (ExoPlayer, muted; DRM/headers wale pe logo)
 *    + program info (title, start–end, progress bar, remaining, next)
 *  - Time header: "Sun, 27 Dec, 7:22 pm" + 30-min slots
 *  - EPG grid: channel rows (number+logo+name) LEFT, program blocks RIGHT — vertical sync dono
 *    RecyclerViews, horizontal sync header↔rows, ab-current blue line
 * Playback: row click → IptvPlaybackActivity (IPTV ka apna player, v2.73).
 * v2.80 — favourites APNE set me (★ marker + long-press menu + khali-message), search
 * highlight/clear (BACK = clear), sidebar highlight ab HAR selection par refresh, overflow
 * fix (maxLines+ellipsize: info panel, rows, blocks, sidebar) — sab IPTV-only.
 */
@UnstableApi
class IptvGuide(
    private val act: Activity,
    private val onPlay: (Channel) -> Unit,
    private val onAdd: () -> Unit,
    private val onSearch: () -> Unit,
    private val onRemove: () -> Unit,   // v2.61 — in-app playlist remove (TiviManage)
) {
    // ---- colors (TiviMate dark theme) ----
    private val cBg = Color.parseColor("#0E1218")
    private val cSide = Color.parseColor("#12161E")
    private val cRow = Color.parseColor("#161C26")
    private val cBlock = Color.parseColor("#1E2733")
    private val cGap = Color.parseColor("#151B24")
    private val cSel = Color.parseColor("#2E3A4D")
    private val cProg = Color.parseColor("#39465A")
    private val cTxt = Color.parseColor("#C9D2DE")
    private val cDim = Color.parseColor("#77828F")
    private val cAcc = Color.parseColor("#4FA3E3")
    private val cYel = Color.parseColor("#FFD54A")

    private var chans: List<Channel> = emptyList()          // sidebar-filter ki gayi list
    private var master: List<Channel> = emptyList()
    private var groups: List<Pair<String, Int>> = emptyList()
    private var selGroup = "All"
    private var query = ""

    private var focusPos = 0
    private val rowPx = dp(46)
    private val pxPerMin = dp(3)
    private var winStart = 0L
    private var nowOffPx = 0
    private var winSpanMin = 480                             // 8h window

    private lateinit var root: LinearLayout
    private lateinit var sideCol: LinearLayout
    private lateinit var chList: RecyclerView
    private lateinit var progList: RecyclerView
    private lateinit var headerScroll: HorizontalScrollView
    private lateinit var pvBox: FrameLayout
    private lateinit var pv: PlayerView
    private lateinit var pvLogo: ImageView
    private lateinit var infoName: TextView
    private lateinit var infoProg: TextView
    private lateinit var infoTime: TextView
    private lateinit var infoBar: ProgressBar
    private lateinit var infoRem: TextView
    private lateinit var infoNext: TextView
    private lateinit var clock: TextView

    private val labelAd = LabelAdapter()
    private val progAd = ProgAdapter()
    private val trackedRows = android.util.SparseArray<HorizontalScrollView>()
    private var syncingX = false
    private var syncingY = false
    private var lastSelProgRow: View? = null

    private val main = Handler(Looper.getMainLooper())
    private var player: ExoPlayer? = null
    private var previewTok = 0

    /** v2.76 — preview WAF-guard: sflex/CF rate-limit. Preview ke 2 consecutive HTTP errors
     *  par 5 min ke liye previews band (sirf logo) — WAF 403-poisoning na ho (v2.75 tak
     *  preview Mi-TV UA bhejta tha = sflex blocked UA = playback ke 403 ki jad). */
    private var previewErrStreak = 0
    private var previewBlockedUntil = 0L

    private val clockFmt = SimpleDateFormat("EEE, d MMM, h:mm a", Locale.US)
    private val slotFmt = SimpleDateFormat("h:mm a", Locale.US)
    private val hmFmt = SimpleDateFormat("h:mm a", Locale.US)

    // ---------------- view build ----------------

    fun view(): View {
        if (this::root.isInitialized) return root
        root = LinearLayout(act).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(cBg)
        }
        root.addView(buildSidebar())
        root.addView(buildContent())
        // clock ticker — har 30s me header ka "7:22 pm" update
        main.postDelayed(object : Runnable {
            override fun run() {
                if (this@IptvGuide::clock.isInitialized) clock.text = clockFmt.format(Date())
                main.postDelayed(this, 30_000)
            }
        }, 30_000)
        return root
    }

    private fun buildSidebar(): View {
        sideCol = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(cSide)
            setPadding(dp(8), dp(12), dp(8), dp(12))
            layoutParams = LinearLayout.LayoutParams(dp(238), ViewGroup.LayoutParams.MATCH_PARENT)
        }
        return sideCol
    }

    private fun buildContent(): View {
        val col = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
            setPadding(dp(10), dp(8), dp(10), dp(10))
        }

        // ---- top: preview player + program info ----
        val top = LinearLayout(act).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(150))
        }
        pvBox = FrameLayout(act).apply {
            setBackgroundColor(Color.BLACK)
            background = rrect(Color.BLACK, dp(8))
            layoutParams = LinearLayout.LayoutParams(dp(252), ViewGroup.LayoutParams.MATCH_PARENT)
            clipToOutline = true
        }
        pv = PlayerView(act).apply {
            useController = false
            layoutParams = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }
        pvLogo = ImageView(act).apply {
            layoutParams = FrameLayout.LayoutParams(dp(70), dp(70), Gravity.CENTER)
        }
        pvBox.addView(pv); pvBox.addView(pvLogo)
        top.addView(pvBox)

        val info = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(6), 0, 0)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
        }
        infoName = txt("", 18f, Color.WHITE, true, 1, android.text.TextUtils.TruncateAt.END)
        infoProg = txt("", 14f, cTxt, true, 1, android.text.TextUtils.TruncateAt.END)
        infoTime = txt("", 12f, cDim, false, 1, android.text.TextUtils.TruncateAt.END)
        infoBar = ProgressBar(act, null, android.R.attr.progressBarStyleHorizontal).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(5))
            progressTintList = android.content.res.ColorStateList.valueOf(cAcc)
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(cRow)
            max = 100
        }
        infoRem = txt("", 12f, cDim, false, 1, android.text.TextUtils.TruncateAt.END)
        infoNext = txt("", 12f, cDim, false, 1, android.text.TextUtils.TruncateAt.END)
        info.addView(infoName); info.addView(infoProg); info.addView(infoTime)
        info.addView(infoBar); info.addView(infoRem); info.addView(infoNext)
        top.addView(info)
        col.addView(top)

        // ---- time header ----
        val hdr = LinearLayout(act).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(34)).apply {
                topMargin = dp(6)
            }
        }
        clock = txt("", 13f, cAcc, true, 1).apply {
            layoutParams = LinearLayout.LayoutParams(dp(206), ViewGroup.LayoutParams.MATCH_PARENT)
            gravity = Gravity.CENTER_VERTICAL
        }
        hdr.addView(clock)
        headerScroll = HorizontalScrollView(act).apply {
            isHorizontalScrollBarEnabled = false
            setFillViewport(false)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
            // header scroll → saari visible program rows sync (master = header)
            setOnScrollChangeListener { _, x, _, _, _ ->
                if (!syncingX) { syncingX = true; syncRowsTo(x); syncingX = false }
            }
        }
        val hdrRow = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        headerScroll.addView(hdrRow)
        hdr.addView(headerScroll)
        col.addView(hdr)

        // ---- EPG grid: channels LEFT + programs RIGHT (vertical-synced) ----
        val gridRow = LinearLayout(act).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f).apply { topMargin = dp(2) }
        }
        chList = RecyclerView(act).apply {
            layoutManager = LinearLayoutManager(act)
            layoutParams = LinearLayout.LayoutParams(dp(206), ViewGroup.LayoutParams.MATCH_PARENT)
            setBackgroundColor(cRow)
            isVerticalScrollBarEnabled = false
        }
        progList = RecyclerView(act).apply {
            layoutManager = LinearLayoutManager(act)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply { marginStart = dp(3) }
            isVerticalScrollBarEnabled = false
        }
        chList.adapter = labelAd
        progList.adapter = progAd
        // vertical sync: dono lists ki row height same (46dp) — ek scroll → doosra bhi
        chList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                if (!syncingY && dy != 0) { syncingY = true; progList.scrollBy(0, dy); syncingY = false }
            }
        })
        progList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                if (!syncingY && dy != 0) { syncingY = true; chList.scrollBy(0, dy); syncingY = false }
            }
        })
        gridRow.addView(chList); gridRow.addView(progList)
        col.addView(gridRow)
        // v2.60a fix — sirf col return karo (root.addView(col) view() karta hai;
        // yahan root return karte to root.addView(root) = view-tree CYCLE = StackOverflowError)
        return col
    }

    // ---------------- data ----------------

    fun setData(m: List<Channel>) {
        master = m
        rebuildGroups()
        applyFilter()
    }

    fun refreshEpg() {
        computeWindow()
        applyFilter()
        showInfo(focusPos)
    }

    fun search(q: String) { query = q.trim(); applyFilter() }

    /** v2.80 — search dialog prefill ke liye. */
    fun currentQuery(): String = query

    /** v2.80 — BACK pehle search clear kare (TiviMate jaisa); search off tha to false = screen band. */
    fun backClearsSearch(): Boolean {
        if (query.isEmpty()) return false
        query = ""
        applyFilter()
        return true
    }

    fun currentList(): List<Channel> = chans

    private fun rebuildGroups() {
        val counts = LinkedHashMap<String, Int>()
        for (ch in master) counts[ch.category] = (counts[ch.category] ?: 0) + 1
        groups = counts.entries.sortedBy { it.key.lowercase() }.map { it.key to it.value }
        buildSidebarRows()
    }

    private fun applyFilter() {
        computeWindow()
        chans = when {
            query.isNotEmpty() -> master.filter { it.name.lowercase().contains(query.lowercase()) }
            selGroup == "★ Favourites" -> master.filter { isFav(it) }
            selGroup == "All" -> master
            else -> master.filter { it.category == selGroup }
        }
        if (focusPos >= chans.size) focusPos = 0
        labelAd.notifyDataSetChanged()
        progAd.notifyDataSetChanged()
        buildSidebarRows()   // v2.80 — sidebar highlight/count har filter-change par (pehle stale rehte the)
        showInfo(focusPos)
        // pehli baar focus do (remote chalu ho jaye)
        if (chans.isNotEmpty()) chList.post {
            (chList.findViewHolderForAdapterPosition(focusPos)?.itemView
                ?: chList.getChildAt(0))?.requestFocus()
        }
    }

    private fun computeWindow() {
        val now = System.currentTimeMillis()
        winStart = now / (30 * 60_000L) * (30 * 60_000L) - 30 * 60_000L   // pichla slot se shuru
        nowOffPx = (now - winStart).toInt() / 60_000 * pxPerMin
    }

    // ---------------- sidebar rows ----------------

    private fun buildSidebarRows() {
        if (!this::sideCol.isInitialized) return
        sideCol.removeAllViews()
        // v2.62 — badi playlist me groups se niche wale rows screen se kat jate the:
        // main rows ab ScrollView me (TiviMate sidebar jaisa), +ADD/✕REMOVE niche PINNED
        val scroll = android.widget.ScrollView(act).apply {
            isVerticalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        val col = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        // v2.80 — search chalu ho to row me query + result-count aur SELECTED highlight;
        // LONG-PRESS = search clear. Pehle highlight kabhi nahi badalta tha (stale) —
        // "favourite/search kaam nahi kar raha" wahi dikhta tha.
        val sRow = sideRow(if (query.isNotEmpty()) "⌕  $query  (${chans.size})" else "⌕  Search",
            -1, query.isNotEmpty()) { onSearch() }
        sRow.setOnLongClickListener { if (query.isNotEmpty()) { query = ""; applyFilter() }; true }
        col.addView(sRow)
        col.addView(sideRow("★ Favourites", favCount(), query.isEmpty() && selGroup == "★ Favourites") { pick("★ Favourites") })
        col.addView(sideRow("All channels", master.size, query.isEmpty() && selGroup == "All") { pick("All") })
        for ((g, n) in groups) col.addView(sideRow(g, n, query.isEmpty() && selGroup == g) { pick(g) })
        col.addView(View(act), LinearLayout.LayoutParams(0, 0, 1f))
        scroll.addView(col)
        sideCol.addView(scroll)
        sideCol.addView(sideRow("+  ADD PLAYLIST", -1, false, cYel) { onAdd() })
        // v2.61 — in-app playlist remove (playlist ho tabhi dikhao)
        if (Iptv.lists(act).isNotEmpty())
            sideCol.addView(sideRow("✕  REMOVE PLAYLIST", -1, false, 0xFFE57373.toInt()) { onRemove() })
    }

    private fun favCount() = master.count { isFav(it) }

    private fun pick(g: String) {
        selGroup = if (selGroup == g) "All" else g
        query = ""
        applyFilter()
    }

    private fun sideRow(label: String, count: Int, selected: Boolean, color: Int = Color.WHITE, onClick: () -> Unit): View {
        val r = LinearLayout(act).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), 0, dp(12), 0)
            isFocusable = true
            isClickable = true
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40)).apply { topMargin = dp(2) }
        }
        val t = txt(label, 14f, if (selected) cAcc else color, true, 1, android.text.TextUtils.TruncateAt.END).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        r.addView(t)
        if (count >= 0) {
            val c = txt(count.toString(), 13f, if (selected) cAcc else cDim, false)
            r.addView(c)
        }
        r.setOnFocusChangeListener { v, f -> v.background = if (f) rrect(cSel, dp(8)) else null }
        r.setOnClickListener { onClick() }
        return r
    }

    // ---------------- adapters ----------------

    inner class LabelAdapter : RecyclerView.Adapter<LabelVH>() {
        override fun onCreateViewHolder(p: ViewGroup, t: Int): LabelVH {
            val r = LinearLayout(act).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(8), 0, dp(8), 0)
                layoutParams = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, rowPx)
            }
            val num = txt("", 12f, cDim, false).apply {
                layoutParams = LinearLayout.LayoutParams(dp(26), ViewGroup.LayoutParams.WRAP_CONTENT)
            }
            val logo = ImageView(act).apply {
                layoutParams = LinearLayout.LayoutParams(dp(34), dp(34)).apply { marginEnd = dp(8) }
            }
            // v2.80 — favourite channels ka ★ marker (TiviMate jaisa)
            val fav = txt("★", 13f, cYel, true, 1).apply {
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginEnd = dp(4) }
                visibility = View.GONE
            }
            val name = txt("", 13f, cTxt, true, 1, android.text.TextUtils.TruncateAt.END).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            r.addView(num); r.addView(logo); r.addView(fav); r.addView(name)
            return LabelVH(r, num, logo, fav, name)
        }
        override fun getItemCount() = chans.size
        override fun onBindViewHolder(h: LabelVH, i: Int) {
            val ch = chans[i]
            h.num.text = (i + 1).toString()
            h.name.text = ch.name
            h.fav.visibility = if (isFav(ch)) View.VISIBLE else View.GONE   // v2.80 — ★
            IptvLogo.load(h.logo, ch.logo)
            h.itemView.isFocusable = true
            h.itemView.isClickable = true
            h.itemView.setOnFocusChangeListener { v, f ->
                v.background = if (f) rrect(cSel, dp(10)) else null
                if (f) {
                    focusPos = h.bindingAdapterPosition
                    showInfo(focusPos)
                    paintProgSelection(focusPos)
                }
            }
            h.itemView.setOnClickListener { onPlay(chans[h.bindingAdapterPosition]) }
            h.itemView.setOnLongClickListener { favMenu(ch); true }   // v2.80 — menu
        }
    }

    inner class LabelVH(v: View, val num: TextView, val logo: ImageView, val fav: TextView, val name: TextView) : RecyclerView.ViewHolder(v)

    inner class ProgAdapter : RecyclerView.Adapter<ProgVH>() {
        override fun onCreateViewHolder(p: ViewGroup, t: Int): ProgVH {
            val hs = HorizontalScrollView(act).apply {
                isHorizontalScrollBarEnabled = false
                layoutParams = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, rowPx)
                setOnScrollChangeListener { _, x, _, _, _ ->
                    if (!syncingX) { syncingX = true; syncRowsTo(x); syncingX = false }
                }
            }
            val inner = FrameLayout(act)
            hs.addView(inner)
            return ProgVH(hs, inner)
        }
        override fun getItemCount() = chans.size
        override fun onBindViewHolder(h: ProgVH, i: Int) {
            trackedRows.put(i, h.hs)
            h.hs.post { h.hs.scrollX = headerScroll.scrollX }
            h.inner.removeAllViews()
            val row = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
            for ((w, title, real) in blocks(chans[i])) {
                val b = TextView(act).apply {
                    // v2.62 — TiviMate parity: EPG na mile to khali block pe "No information"
                    text = if (!real && w >= dp(84)) "No information" else title
                    textSize = 11f
                    ellipsize = android.text.TextUtils.TruncateAt.END   // v2.80 — bada title block ke andar "…", bahar nahi
                    setTextColor(if (real) cTxt else cDim)
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                    Fonts.apply(this)
                    gravity = Gravity.CENTER_VERTICAL
                    maxLines = 1
                    setPadding(dp(8), 0, dp(8), 0)
                    background = rrect(if (real) cBlock else cGap, dp(6))
                    layoutParams = LinearLayout.LayoutParams(w, ViewGroup.LayoutParams.MATCH_PARENT).apply { marginEnd = dp(2) }
                }
                row.addView(b)
            }
            h.inner.addView(row)
            val line = View(act).apply {
                setBackgroundColor(cAcc)
                layoutParams = FrameLayout.LayoutParams(dp(2), ViewGroup.LayoutParams.MATCH_PARENT).apply { leftMargin = nowOffPx }
            }
            h.inner.addView(line)
            if (i == focusPos) { lastSelProgRow = h.hs; h.hs.background = rrect(cProg, dp(10)) }
            else h.hs.background = null
        }
        override fun onViewRecycled(h: ProgVH) {
            val i = h.bindingAdapterPosition
            if (i >= 0) trackedRows.remove(i)
        }
    }

    inner class ProgVH(val hs: HorizontalScrollView, val inner: FrameLayout) : RecyclerView.ViewHolder(hs)

    /** Sab rows + header ko ek x par lao (row-focus ya header-scroll se). Caller syncingX guard karta hai. */
    private fun syncRowsTo(x: Int) {
        headerScroll.scrollX = x
        for (i in 0 until trackedRows.size()) trackedRows.valueAt(i).scrollX = x
    }

    /** Channel ke program blocks (TiviMate grid): (widthPx, title, real-program?). */
    private fun blocks(ch: Channel): List<Triple<Int, String, Boolean>> {
        val out = ArrayList<Triple<Int, String, Boolean>>(8)
        val winEnd = winStart + winSpanMin * 60_000L
        var cur = winStart
        val progs = Iptv.programs(ch)
        for (p in progs) {
            if (p.en <= winStart) continue
            if (p.st >= winEnd) break
            if (p.st > cur) {
                val gapMin = ((p.st - cur) / 60_000L).toInt()
                if (gapMin > 0) out.add(Triple(gapMin * pxPerMin, "", false))   // v2.81 — overlap EPG par negative width na bane
                cur = p.st
            }
            val s = maxOf(p.st, cur); val e = minOf(p.en, winEnd)
            val min = ((e - s) / 60_000L).toInt()
            if (min > 0) out.add(Triple(min * pxPerMin, p.t, true))
            cur = maxOf(cur, e)   // v2.81 — bad/overlap EPG me cur kabhi piche na jaye
        }
        if (cur < winEnd) out.add(Triple(((winEnd - cur) / 60_000L).toInt() * pxPerMin, "", false))
        return out
    }

    // ---------------- top info + preview ----------------

    private fun showInfo(pos: Int) {
        if (pos < 0 || pos >= chans.size) {
            // v2.80 — khali list ka saaf message (blank grid = "kaam nahi kar raha" lagta tha)
            infoName.text = when {
                master.isEmpty() -> "Playlist add karo — + ADD PLAYLIST"
                query.isNotEmpty() -> "'$query' — koi channel nahi mila"
                selGroup == "★ Favourites" -> "Abhi koi favourite nahi — channel par OK LAMBA dabao"
                else -> ""
            }
            infoProg.text = ""; infoTime.text = ""; infoRem.text = ""; infoNext.text = ""
            infoBar.progress = 0
            player?.release(); player = null; pv.player = null   // purana preview band
            return
        }
        val ch = chans[pos]
        infoName.text = "${pos + 1}.  ${ch.name}"
        val now = System.currentTimeMillis()
        val p = Iptv.programAt(ch, now)
        if (p == null) {
            infoProg.text = if (Iptv.hasEpg()) "No information" else "EPG set nahi hai — bot DM: /iptv epg <xmltv-url>"
            infoTime.text = ""; infoRem.text = ""; infoNext.text = ""
            infoBar.progress = 0
        } else {
            infoProg.text = p.t
            infoTime.text = "${hmFmt.format(Date(p.st))} – ${hmFmt.format(Date(p.en))}"
            val dur = (p.en - p.st).toInt(); val el = (now - p.st).toInt()
            infoBar.max = dur; infoBar.progress = el.coerceIn(0, dur)
            infoRem.text = "${((dur - el).coerceAtLeast(0)) / 60000} min left"
            infoNext.text = Iptv.programNext(ch, p.en)?.let { "Next: ${hmFmt.format(Date(it.st))}  ${it.t.take(40)}" } ?: ""
        }
        previewDebounced(ch)
    }

    private fun previewDebounced(ch: Channel) {
        previewTok++
        val tok = previewTok
        main.postDelayed({
            if (tok == previewTok) preview(ch)
        }, 350)
    }

    /** v2.76 — WAF-guard khula? (cooldown ke baad 1 preview ki koshish phir se). */
    private fun previewAllowed(): Boolean = System.currentTimeMillis() >= previewBlockedUntil

    /** TiviMate jaisa top preview — non-DRM channel chalega (muted), warna logo.
     *  v2.76 — TRANSPORT FIX (403 root cause): pehle DefaultHttpDataSource + IptvNet.UA
     *  ("Mi TV Chrome" — sflex ka KNOWN-BLOCKED UA, repo v2.63 diagnosis) bhejta tha.
     *  Har row-move par naya preview = sflex par lagatar blocked-UA requests = CF/WAF ne
     *  IP poison kiya = MAIN PLAYER ki requests par 403. Ab TiviMate-EXACT: wahi
     *  IPTV_HTTP client + okhttp/5.5.1 UA (koi extra header nahi — TiviMate jaisa). */
    private fun preview(ch: Channel) {
        pvLogo.setImageDrawable(null)
        IptvLogo.load(pvLogo, ch.logo)
        val old = player
        old?.release()
        player = null
        if (ch.license.isNotEmpty()) { pv.player = null; return }   // DRM — preview skip, logo dikhta hai
        if (!previewAllowed()) return                                // v2.76 — WAF cooldown chal raha hai
        try {
            val http = OkHttpDataSource.Factory(IptvNet.IPTV_HTTP)
                .setUserAgent(IptvNet.TIVIMATE_UA)
                .setDefaultRequestProperties(ch.headers.filter { !it.key.equals("User-Agent", true) })
            val p = ExoPlayer.Builder(act)
                .setMediaSourceFactory(DefaultMediaSourceFactory(http))
                .build()
            p.volume = 0f
            p.playWhenReady = true
            val mime = when (ch.mime) {
                "mpd" -> MimeTypes.APPLICATION_MPD
                "hls" -> MimeTypes.APPLICATION_M3U8
                else -> null
            }
            val b = MediaItem.Builder().setUri(ch.url)
            mime?.let { b.setMimeType(it) }
            p.setMediaItem(b.build())
            p.prepare()
            p.addListener(object : Player.Listener {
                override fun onPlayerError(e: PlaybackException) {
                    // v2.76 — 2 consecutive preview errors = WAF/rate-limit shak → 5 min cooldown
                    previewErrStreak++
                    if (previewErrStreak >= 2) {
                        previewBlockedUntil = System.currentTimeMillis() + 5 * 60_000L
                        previewErrStreak = 0
                    }
                    pv.player = null
                    p.release()
                    if (player === p) player = null
                }
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    super.onIsPlayingChanged(isPlaying)
                    if (isPlaying) previewErrStreak = 0
                }
            })
            player = p
            pv.player = p
        } catch (_: Throwable) { pv.player = null }
    }

    /** Activity onResume — preview wapas. */
    fun resume() {
        if (this::root.isInitialized && master.isNotEmpty()) showInfo(focusPos)
    }

    /** Activity onPause — preview release. */
    fun pause() {
        previewTok++
        player?.release(); player = null
        pv.player = null
    }

    private fun paintProgSelection(pos: Int) {
        lastSelProgRow?.background = null
        val hs = trackedRows.get(pos)
        if (hs != null) { hs.background = rrect(cProg, dp(10)); lastSelProgRow = hs }
    }

    /** v2.80 — TiviMate jaisa long-press menu: pehle seedha toggle hota tha (kaise hota hai
     *  pata hi nahi chalta tha). Menu me saaf likha hota hai + Play option. */
    private fun favMenu(ch: Channel) {
        val items = arrayOf(
            if (isFav(ch)) "★ Favourites se hatao" else "★ Favourites me add karo",
            "▶  ${ch.name} chalao"
        )
        android.app.AlertDialog.Builder(act)
            .setTitle(ch.name)
            .setItems(items) { _, w -> if (w == 0) toggleFav(ch) else onPlay(ch) }
            .show()
    }

    private fun favKey(ch: Channel) = ch.name.lowercase().trim()

    /** v2.80 — favourites ab IPTV ke APNE set me (prefs.iptvFavs) — Live TV ke tvFavs se alag. */
    private fun isFav(ch: Channel) = App.inst.prefs.iptvFavs.contains(favKey(ch))

    private fun toggleFav(ch: Channel) {
        val key = favKey(ch)
        val favs = App.inst.prefs.iptvFavs.toMutableSet()
        val added = if (favs.contains(key)) { favs.remove(key); false } else { favs.add(key); true }
        App.inst.prefs.iptvFavs = favs
        android.widget.Toast.makeText(act,
            if (added) "★ ${ch.name} — favourites me add ho gaya" else "${ch.name} — favourites se hata diya",
            android.widget.Toast.LENGTH_SHORT).show()
        rebuildGroups()
        applyFilter()
    }

    // ---------------- helpers ----------------

    /** v2.80 — maxLines/ellipsize params: bade naam/program-titles overflow na karein
     *  (TiviMate jaisa single-line "…"). maxLines = 0 / null = pehle jaisa (unlimited). */
    private fun txt(s: String, sz: Float, color: Int, bold: Boolean, maxLines: Int = 0,
                    ellip: android.text.TextUtils.TruncateAt? = null): TextView =
        TextView(act).apply {
            text = s
            textSize = sz
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            if (maxLines > 0) setMaxLines(maxLines)
            ellipsize = ellip
            Fonts.apply(this)
        }

    private fun rrect(color: Int, rDp: Int): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(rDp).toFloat() }

    private fun dp(v: Int) = (v * act.resources.displayMetrics.density).toInt()
}
