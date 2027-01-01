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
 * v2.87 — IPTV ka NAYA HOME SCREEN (user ka NextGenTV-style design):
 *
 *   [logo]  [⌕ Search]  [time] [IPTV]                    <- top bar
 *   Categories | All Channels | N channels | [PREVIEW video]
 *   ☰ All 1202  | [28][logo][Colors      ][★]  | Colors · 28
 *   ★ Favs  2   | [29][logo][History TV18 ][ ]  | Mahadev & Sons
 *   ▣ Hindi 57  | [30][logo][Movies Now HD][★]  | [Now Playing .. 17m left][====]
 *   ...         | ...                           | [Next 6:59 pm – 7:31 pm ..]
 *                                               | [▶ Watch] [★ Favourite] [ⓘ Info]
 *
 * - TV focus: default focus-search panes ke beech chalta hai (left=list→sidebar,
 *   right=list→buttons); rows/panes focusable, overlay nahi.
 * - EPG: Iptv.programAt/programNext (v2.83 auto-fetch wala data).
 * - Preview: IptvGuide jaisa hi (IPTV_HTTP + okhttp UA, WAF-guard cooldown).
 * - TiviMate EPG grid ab bhi hai — "ⓘ Info" button se khulta hai (BACK = wapas yahan).
 */
@UnstableApi
class IptvHome(
    private val act: Activity,
    private val onPlay: (Channel) -> Unit,
    private val onSearch: () -> Unit,
    private val onAdd: () -> Unit,
    private val onRemove: () -> Unit,
    private val onEpgAdd: () -> Unit,
    private val onEpgRefresh: () -> Unit,
) {
    private val cBg = Color.parseColor("#0B0E14")
    private val cCard = Color.parseColor("#161C26")
    private val cSel = Color.parseColor("#2D5BE7")   // screenshot jaisa blue
    private val cAcc = Color.parseColor("#4FA3E3")
    private val cTxt = Color.parseColor("#D7DEE8")
    private val cDim = Color.parseColor("#7C8794")
    private val cYel = Color.parseColor("#FFD54A")

    private var master: List<Channel> = emptyList()
    private var cats: List<Pair<String, Int>> = emptyList()
    private var selCat = "All"
    private var selPls: String? = null   // v2.88 — MULTIPLE PLAYLISTS: pill se select
    private var query = ""
    private var focusPos = 0
    private var shown: List<Channel> = emptyList()
    private var baseList: List<Channel> = emptyList()   // v2.88 — playlist-filtered

    private lateinit var root: LinearLayout
    private lateinit var sideList: RecyclerView
    private lateinit var chList: RecyclerView
    private lateinit var headTitle: TextView
    private lateinit var emptyBox: LinearLayout
    private lateinit var pvBox: FrameLayout
    private lateinit var pv: PlayerView
    private lateinit var pvLogo: ImageView
    private lateinit var infoCat: TextView
    private lateinit var infoName: TextView
    private lateinit var nowLabel: TextView
    private lateinit var nowTitle: TextView
    private lateinit var nowRem: TextView
    private lateinit var nowBar: ProgressBar
    private lateinit var nextLabel: TextView
    private lateinit var nextTitle: TextView
    private lateinit var btnWatch: TextView
    private lateinit var btnFav: TextView
    private lateinit var clock: TextView
    private lateinit var plsPill: TextView

    private val sideAd = SideAdapter()
    private val chAd = ChAdapter()
    private val main = Handler(Looper.getMainLooper())
    private var player: ExoPlayer? = null
    private var previewTok = 0
    private var previewErrStreak = 0
    private var previewBlockedUntil = 0L
    private val clockFmt = SimpleDateFormat("h:mm a", Locale.US)
    private val hmFmt = SimpleDateFormat("h:mm a", Locale.US)

    init {
        main.postDelayed(object : Runnable {
            override fun run() {
                if (this@IptvHome::clock.isInitialized) clock.text = clockFmt.format(Date())
                main.postDelayed(this, 30_000)
            }
        }, 30_000)
    }

    // ---------------- view build ----------------

    fun view(): View {
        if (this::root.isInitialized) return root
        root = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(cBg)
        }
        root.addView(buildTop())
        root.addView(buildBody())
        return root
    }

    private fun pill(text: String, color: Int): TextView =
        TextView(act).apply {
            this.text = text
            textSize = 13f
            setTextColor(Color.WHITE)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            Fonts.apply(this)
            gravity = Gravity.CENTER
            setPadding(dp(14), 0, dp(14), 0)
            background = rrect(color, dp(20))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36))
        }

    private fun buildTop(): View {
        val bar = LinearLayout(act).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(8), dp(14), dp(8))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(56))
        }
        // v2.88 — logo IMAGE hata diya (user: "upar logo mat lagao bss RC TV likh do")
        val wordmark = TextView(act).apply {
            val ss = android.text.SpannableString("RC TV")
            ss.setSpan(android.text.style.ForegroundColorSpan(Color.WHITE), 0, 3, 0)
            ss.setSpan(android.text.style.ForegroundColorSpan(Color.parseColor("#FF7A2F")), 3, ss.length, 0)
            setText(ss)
            textSize = 20f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            Fonts.apply(this)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginEnd = dp(10) }
        }
        bar.addView(wordmark)
        val sp = View(act)
        bar.addView(sp, LinearLayout.LayoutParams(0, 1, 1f))
        val search = pill("⌕  Search", cCard)
        search.isFocusable = true; search.isClickable = true
        search.setOnFocusChangeListener { v, f -> microFocus(v, f); v.background = rrect(if (f) cSel else cCard, dp(20)) }
        search.setOnClickListener { onSearch() }
        bar.addView(search)
        // v2.88 — MULTIPLE PLAYLISTS: NextGenTV jaisa chhota "name ⌄" dropdown pill —
        // click par selector dialog, list usi playlist ki dikhti hai
        plsPill = pill("All Playlists ⌄", cCard)
        plsPill.isFocusable = true; plsPill.isClickable = true
        plsPill.setOnFocusChangeListener { v, f -> microFocus(v, f); v.background = rrect(if (f) cSel else cCard, dp(20)) }
        plsPill.setOnClickListener { pickPlaylist() }
        bar.addView(plsPill)
        clock = txt("", 13f, cTxt, true)
        clock.setPadding(dp(14), 0, dp(4), 0)
        bar.addView(clock)
        bar.addView(pill("IPTV", cCard))
        // v2.89 — top-right gear: in-app ADD/REMOVE playlist wapas (user: "setting icon dalo or wha daal do")
        val gear = pill("⚙", cCard).apply {
            isFocusable = true; isClickable = true
            setOnFocusChangeListener { v, f -> microFocus(v, f); v.background = rrect(if (f) cSel else cCard, dp(20)) }
            setOnClickListener { settingsMenu() }
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36)).apply { marginStart = dp(8) }
        }
        bar.addView(gear)
        return bar
    }

    private fun buildBody(): View {
        val body = LinearLayout(act).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(10), dp(2), dp(10), dp(10))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        }

        // ---- left: Categories ----
        val side = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#101620"))
            setPadding(dp(8), dp(8), dp(8), dp(8))
            layoutParams = LinearLayout.LayoutParams(dp(232), ViewGroup.LayoutParams.MATCH_PARENT).apply { marginEnd = dp(8) }
        }
        side.addView(txt("Categories", 15f, Color.WHITE, true).apply {
            setPadding(dp(8), dp(6), dp(4), dp(10)
            )
        })
        sideList = RecyclerView(act).apply {
            layoutManager = LinearLayoutManager(act)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
            isVerticalScrollBarEnabled = false
            adapter = sideAd
        }
        side.addView(sideList)
        body.addView(side)

        // ---- center: header + channel list ----
        val center = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
        }
        headTitle = txt("All Channels", 16f, Color.WHITE, true).apply {
            setPadding(dp(8), dp(4), dp(4), dp(8))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
        center.addView(headTitle)
        chList = RecyclerView(act).apply {
            layoutManager = LinearLayoutManager(act)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
            isVerticalScrollBarEnabled = false
            itemAnimator = null                       // v2.88 — notifyDataSetChanged par jank nahi
            setItemViewCacheSize(8)                    // v2.88 — scroll par recycled rows smooth
            adapter = chAd
        }
        center.addView(chList)
        emptyBox = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        emptyBox.addView(txt("Koi playlist nahi — IPTV shuru karne ke liye add karo", 14f, cDim, false))
        val addBtn = TextView(act).apply {
            text = "＋  ADD PLAYLIST"
            textSize = 14f
            setTextColor(Color.parseColor("#FFD54A"))
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            Fonts.apply(this)
            gravity = Gravity.CENTER
            isFocusable = true; isClickable = true
            background = rrect(cCard, dp(12))
            layoutParams = LinearLayout.LayoutParams(dp(220), dp(46)).apply { topMargin = dp(14) }
        }
        addBtn.setOnFocusChangeListener { v, f ->
            microFocus(v, f)
            v.background = rrect(if (f) cSel else cCard, dp(12))
        }
        addBtn.setOnClickListener { onAdd() }
        emptyBox.addView(addBtn)
        center.addView(emptyBox)
        body.addView(center)

        // ---- right: preview + info + buttons ----
        val right = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(dp(388), ViewGroup.LayoutParams.MATCH_PARENT).apply { marginStart = dp(8) }
        }
        pvBox = FrameLayout(act).apply {
            setBackgroundColor(Color.BLACK)
            background = rrect(Color.BLACK, dp(12))
            clipToOutline = true
            outlineProvider = object : android.view.ViewOutlineProvider() {
                override fun getOutline(v: View, o: android.graphics.Outline) {
                    o.setRoundRect(0, 0, v.width, v.height, dp(12).toFloat())
                }
            }
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(218))
        }
        pv = PlayerView(act).apply {
            useController = false
            layoutParams = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }
        pvLogo = ImageView(act).apply {
            layoutParams = FrameLayout.LayoutParams(dp(72), dp(72), Gravity.CENTER)
        }
        pvBox.addView(pv); pvBox.addView(pvLogo)
        right.addView(pvBox)

        infoCat = txt("", 12f, cDim, false).apply { setPadding(dp(6), dp(10), 0, 0) }
        right.addView(infoCat)
        infoName = txt("", 20f, Color.WHITE, true).apply { setPadding(dp(6), 0, 0, dp(6)) }
        right.addView(infoName)

        fun card(): LinearLayout = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            background = rrect(cCard, dp(12))
            setPadding(dp(12), dp(10), dp(12), dp(12))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(8) }
        }
        val nowC = card()
        val nowRow = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        nowLabel = txt("Now Playing", 12f, cAcc, true)
        nowRow.addView(nowLabel, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        nowRem = txt("", 12f, cDim, false)
        nowRow.addView(nowRem)
        nowC.addView(nowRow)
        nowTitle = txt("", 14f, cTxt, true)
        nowC.addView(nowTitle)
        nowBar = ProgressBar(act, null, android.R.attr.progressBarStyleHorizontal).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(5)).apply { topMargin = dp(8) }
            progressTintList = android.content.res.ColorStateList.valueOf(cAcc)
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#2A3341"))
            max = 100
        }
        nowC.addView(nowBar)
        right.addView(nowC)

        val nextC = card()
        val nextRow = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        nextLabel = txt("Next", 12f, cDim, true)
        nextRow.addView(nextLabel, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        nextTitle = txt("", 12f, cDim, false)
        nextRow.addView(nextTitle)
        nextC.addView(nextRow)
        val nextMain = txt("", 13f, cTxt, true).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(6) }
        }
        nextC.addView(nextMain)
        nextTitle = nextMain
        right.addView(nextC)

        val btns = LinearLayout(act).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(10) }
        }
        btnWatch = btn("▶  Watch", Color.parseColor("#2D5BE7"))
        btns.addView(btnWatch)
        btns.addView(View(act), LinearLayout.LayoutParams(dp(10), 1))
        btnFav = btn("★  Favourite", cCard)
        btns.addView(btnFav)
        btnWatch.setOnClickListener { shown.getOrNull(focusPos)?.let { onPlay(it) } }
        btnFav.setOnClickListener { shown.getOrNull(focusPos)?.let { toggleFav(it) } }
        right.addView(btns)
        body.addView(right)
        return body
    }

    private fun btn(label: String, bg: Int): TextView = TextView(act).apply {
        text = label
        textSize = 13f
        setTextColor(Color.WHITE)
        setTypeface(typeface, android.graphics.Typeface.BOLD)
        Fonts.apply(this)
        gravity = Gravity.CENTER
        isFocusable = true; isClickable = true
        background = rrect(bg, dp(22))
        layoutParams = LinearLayout.LayoutParams(dp(128), dp(46))
        setOnFocusChangeListener { v, f ->
            microFocus(v, f)
            v.background = rrect(if (f) Color.parseColor("#3D6BFF") else bg, dp(22))
        }
    }

    // ---------------- data ----------------

    fun setData(m: List<Channel>) {
        master = m
        // v2.88 — selected playlist delete ho gayi ho to reset
        if (selPls != null && Iptv.lists(act).none { it.name == selPls }) selPls = null
        applyFilter()
    }

    fun setQuery(q: String) { query = q.trim(); applyFilter() }

    fun currentList(): List<Channel> = shown

    /** v2.90 — search dialog prefill (activity ek hi query dono jagah deta hai). */
    fun currentQuery(): String = query

    /** fav toggle / EPG refresh ke baad — sirf adapters + info. */
    fun refresh() {
        if (!this::root.isInitialized) return
        sideAd.notifyDataSetChanged()
        chAd.notifyDataSetChanged()
        showInfo(focusPos)
    }

    fun backClearsSearch(): Boolean {
        if (query.isEmpty()) return false
        query = ""
        applyFilter()
        return true
    }

    /** v2.90 — failure/reload ke baad focus wapas VISIBLE UI par (hidden purana fallback
     *  btnRetry.requestFocus() focus chheen leta tha — home ke neeche chhupa hai). */
    fun focusList() {
        if (shown.isNotEmpty()) {
            chList.post {
                (chList.findViewHolderForAdapterPosition(focusPos)?.itemView
                    ?: chList.getChildAt(0))?.requestFocus()
            }
        } else if (emptyBox.visibility == View.VISIBLE && emptyBox.childCount > 1) {
            emptyBox.post { emptyBox.getChildAt(1).requestFocus() }
        }
    }

    fun resume() {
        if (this::root.isInitialized && master.isNotEmpty()) { showInfo(focusPos); clock.text = clockFmt.format(Date()) }
    }

    fun pause() {
        previewTok++
        player?.release(); player = null
        if (this::pv.isInitialized) pv.player = null
    }

    private fun isFav(ch: Channel) = App.inst.prefs.iptvFavs.contains(ch.name.lowercase().trim())

    private fun num(ch: Channel): Int = master.indexOfFirst { it === ch } + 1

    /** v2.89 — top-right gear menu: in-app playlist add/remove. v2.91 — EPG add/refresh bhi. */
    private fun settingsMenu() {
        val has = Iptv.lists(act).isNotEmpty()
        val items = mutableListOf("＋  Playlist add karo")
        if (has) {
            items.add("✕  Playlist remove karo")
            items.add("＋  EPG URL add karo (manual XMLTV)")
            items.add("⟳  EPG refresh (abhi)")
        }
        android.app.AlertDialog.Builder(act)
            .setTitle("IPTV settings")
            .setItems(items.toTypedArray()) { _, w ->
                when {
                    w == 0 -> onAdd()
                    w == 1 && has -> onRemove()
                    w == 2 && has -> onEpgAdd()
                    w == 3 && has -> onEpgRefresh()
                }
            }
            .show()
    }

    /** v2.88 — playlist selector dialog (NextGenTV ke "JioTV+ 2 ⌄" jaisa). */
    private fun pickPlaylist() {
        val names = Iptv.lists(act).map { it.name }
        if (names.isEmpty()) return
        val items = mutableListOf("All Playlists") + names
        android.app.AlertDialog.Builder(act)
            .setTitle("Playlist select karo")
            .setItems(items.toTypedArray()) { _, w ->
                selPls = if (w == 0) null else names[w - 1]
                plsPill.text = (selPls ?: "All Playlists") + " ⌄"
                selCat = "All"; query = ""
                applyFilter()
            }
            .show()
    }

    private fun applyFilter() {
        // v2.88 — playlist filter (pill se select) -> categories/counts usi playlist ke
        baseList = if (selPls == null) master else master.filter { it.tag == selPls }
        val counts = LinkedHashMap<String, Int>()
        for (ch in baseList) counts[ch.category] = (counts[ch.category] ?: 0) + 1
        cats = counts.entries.sortedBy { it.key.lowercase() }.map { it.key to it.value }
        shown = when {
            query.isNotEmpty() -> baseList.filter { it.name.lowercase().contains(query.lowercase()) }
            selCat == "★ Favourites" -> baseList.filter { isFav(it) }
            selCat == "All" -> baseList
            else -> baseList.filter { it.category == selCat }
        }
        if (focusPos >= shown.size) focusPos = 0
        val label = when {
            query.isNotEmpty() -> "'$query'"
            selCat == "All" -> "All Channels"
            selCat == "★ Favourites" -> "Favourites"
            else -> selCat
        }
        headTitle.text = "$label  |  ${shown.size} channels"
        emptyBox.visibility = if (master.isEmpty()) View.VISIBLE else View.GONE
        chList.visibility = if (master.isEmpty()) View.GONE else View.VISIBLE
        sideAd.notifyDataSetChanged()
        chAd.notifyDataSetChanged()
        showInfo(focusPos)
        if (shown.isNotEmpty()) chList.post {
            (chList.findViewHolderForAdapterPosition(focusPos)?.itemView
                ?: chList.getChildAt(0))?.requestFocus()
        }
    }

    // ---------------- adapters ----------------

    private fun catIcon(name: String): String = when (name) {
        "All" -> "☰"
        "★ Favourites" -> "★"
        else -> "▣"
    }

    inner class SideAdapter : RecyclerView.Adapter<SideVH>() {
        override fun onCreateViewHolder(p: ViewGroup, t: Int): SideVH {
            val r = LinearLayout(act).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(10), 0, dp(10), 0)
                isFocusable = true; isClickable = true
                layoutParams = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(42)).apply { topMargin = dp(3) }
            }
            val ic = txt("▣", 13f, cAcc, true).apply {
                layoutParams = LinearLayout.LayoutParams(dp(24), ViewGroup.LayoutParams.WRAP_CONTENT)
            }
            val name = txt("", 13f, cTxt, true, 1).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(6) }
            }
            val count = txt("", 12f, cDim, false)
            r.addView(ic); r.addView(name); r.addView(count)
            return SideVH(r, ic, name, count)
        }
        override fun getItemCount(): Int = cats.size + 2
        override fun onBindViewHolder(h: SideVH, i: Int) {
            val isAll = i == 0
            val isFavR = i == 1
            val name = if (isAll) "All Channels" else if (isFavR) "Favourites" else cats[i - 2].first
            val count = if (isAll) baseList.size else if (isFavR) baseList.count { isFav(it) } else cats[i - 2].second
            val key = if (isAll) "All" else if (isFavR) "★ Favourites" else cats[i - 2].first
            val sel = key == selCat && query.isEmpty()
            h.ic.text = catIcon(key)
            h.name.text = name
            h.count.text = count.toString()
            h.count.setTextColor(if (sel) Color.WHITE else cDim)
            h.name.setTextColor(if (sel) Color.WHITE else cTxt)
            h.itemView.background = if (sel) rrect(cSel, dp(10)) else null
            h.itemView.setOnFocusChangeListener { v, f ->
                microFocus(v, f)
                v.background = rrect(if (f || sel) cSel else Color.parseColor("#101620"), dp(10))
            }
            h.itemView.setOnClickListener {
                selCat = if (selCat == key) "All" else key
                query = ""
                applyFilter()
            }
        }
    }

    inner class SideVH(v: View, val ic: TextView, val name: TextView, val count: TextView) : RecyclerView.ViewHolder(v)

    inner class ChAdapter : RecyclerView.Adapter<ChVH>() {
        override fun onCreateViewHolder(p: ViewGroup, t: Int): ChVH {
            val r = LinearLayout(act).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(8), 0, dp(8), 0)
                isFocusable = true; isClickable = true
                layoutParams = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(50)).apply { topMargin = dp(3) }
            }
            val num = txt("", 12f, cTxt, true).apply {
                gravity = Gravity.CENTER
                background = rrect(Color.parseColor("#222B38"), dp(8))
                layoutParams = LinearLayout.LayoutParams(dp(38), dp(30))
            }
            val logo = ImageView(act).apply {
                layoutParams = LinearLayout.LayoutParams(dp(36), dp(36)).apply { marginStart = dp(8) }
            }
            val name = txt("", 14f, cTxt, true, 1).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(10) }
            }
            val star = txt("", 15f, cYel, true).apply {
                layoutParams = LinearLayout.LayoutParams(dp(24), ViewGroup.LayoutParams.WRAP_CONTENT)
                gravity = Gravity.CENTER
            }
            r.addView(num); r.addView(logo); r.addView(name); r.addView(star)
            return ChVH(r, num, logo, name, star)
        }
        override fun getItemCount() = shown.size
        override fun onBindViewHolder(h: ChVH, i: Int) {
            val ch = shown[i]
            h.num.text = num(ch).toString()
            h.name.text = ch.name
            h.star.text = if (isFav(ch)) "★" else ""
            IptvLogo.load(h.logo, ch.logo)
            h.itemView.setOnFocusChangeListener { v, f ->
                microFocus(v, f)
                v.background = if (f) rrect(cSel, dp(12)) else null
                if (f) {
                    focusPos = h.bindingAdapterPosition
                    showInfo(focusPos)
                }
            }
            h.itemView.setOnClickListener { onPlay(shown[h.bindingAdapterPosition]) }
            // v2.80 wala TiviMate menu — long-press (favourite add/remove + play)
            h.itemView.setOnLongClickListener { favMenu(ch); true }
        }
    }

    inner class ChVH(v: View, val num: TextView, val logo: ImageView, val name: TextView, val star: TextView) : RecyclerView.ViewHolder(v)

    /** TiviMate jaisa long-press menu (guide jaisa hi). */
    private fun favMenu(ch: Channel) {
        val items = arrayOf(
            if (isFav(ch)) "★ Favourites se hatao" else "★ Favourites me add karo",
            "▶  ${ch.name} chalao"
        )
        android.app.AlertDialog.Builder(act)
            .setTitle(ch.name)
            .setItems(items) { _, w ->
                if (w == 0) toggleFav(ch) else onPlay(ch)
            }
            .show()
    }

    private fun toggleFav(ch: Channel) {
        val key = ch.name.lowercase().trim()
        val favs = App.inst.prefs.iptvFavs.toMutableSet()
        val added = if (favs.contains(key)) { favs.remove(key); false } else { favs.add(key); true }
        App.inst.prefs.iptvFavs = favs
        android.widget.Toast.makeText(act,
            if (added) "★ ${ch.name} — favourites me add ho gaya" else "${ch.name} — favourites se hata diya",
            android.widget.Toast.LENGTH_SHORT).show()
        refresh()
    }

    // ---------------- info + preview ----------------

    private fun showInfo(pos: Int) {
        if (!this::root.isInitialized) return
        if (pos < 0 || pos >= shown.size) {
            infoCat.text = ""
            infoName.text = if (master.isEmpty()) "" else if (query.isNotEmpty()) "'$query' — koi channel nahi mila"
            else if (selCat == "★ Favourites") "Abhi koi favourite nahi — channel par OK LAMBA dabao" else ""
            nowTitle.text = ""; nowRem.text = ""; nowBar.progress = 0
            nowLabel.text = "Now Playing"; nextTitle.text = ""
            player?.release(); player = null; pv.player = null
            return
        }
        val ch = shown[pos]
        infoCat.text = "${ch.category} · ${num(ch)}"
        infoName.text = ch.name
        val now = System.currentTimeMillis()
        val p = Iptv.programAt(ch, now)
        if (p == null) {
            nowLabel.text = "Now Playing"
            nowTitle.text = if (Iptv.hasEpg()) "No information" else "EPG load ho raha hai…"
            nowRem.text = ""; nowBar.progress = 0
            nextTitle.text = ""
        } else {
            nowLabel.text = "Now Playing"
            nowTitle.text = p.t
            val dur = (p.en - p.st).toInt(); val el = (now - p.st).toInt()
            nowRem.text = "${((dur - el).coerceAtLeast(0)) / 60000} min left"
            nowBar.max = dur; nowBar.progress = el.coerceIn(0, dur)
            val nx = Iptv.programNext(ch, p.en)
            nextTitle.text = nx?.let { "${hmFmt.format(Date(it.st))} – ${hmFmt.format(Date(it.en))}   ${it.t.take(44)}" } ?: ""
        }
        btnFav.text = if (isFav(ch)) "★  Favourited" else "★  Favourite"
        previewDebounced(ch)
    }

    private fun previewDebounced(ch: Channel) {
        previewTok++
        val tok = previewTok
        main.postDelayed({ if (tok == previewTok) preview(ch) }, 350)
    }

    private fun previewAllowed(): Boolean = System.currentTimeMillis() >= previewBlockedUntil

    private fun preview(ch: Channel) {
        pvLogo.setImageDrawable(null)
        IptvLogo.load(pvLogo, ch.logo)
        player?.release()
        player = null
        if (ch.license.isNotEmpty()) { pv.player = null; return }   // DRM — preview skip, logo
        if (!previewAllowed()) return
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

    // ---------------- helpers ----------------

    private fun txt(s: String, sz: Float, color: Int, bold: Boolean, maxLines: Int = 0): TextView =
        TextView(act).apply {
            text = s
            textSize = sz
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            if (maxLines > 0) setMaxLines(maxLines)
            Fonts.apply(this)
        }

    /** v2.88 — MICRO-INTERACTION: focus par halka scale-pop (property animator — TV par sasta). */
    private fun microFocus(v: View, f: Boolean) {
        v.animate().scaleX(if (f) 1.045f else 1f).scaleY(if (f) 1.045f else 1f)
            .setDuration(120).start()
    }

    private fun rrect(color: Int, rDp: Int): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(rDp).toFloat() }

    private fun dp(v: Int) = (v * act.resources.displayMetrics.density).toInt()
}
