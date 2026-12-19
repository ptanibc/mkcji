package com.rgbotz.tv

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * IPTV tile: M3U / JSON playlists se channels (PlayZ TV style) — TV tile ke LEFT me wala tile.
 * Playlists:
 *  - Sflex IPTV: v2.29 wale 4 working sflex playlists (Jio / Artl-Digital / Vzy / StarShare)
 *  - RC TV Live: is app ke sab live channels (rctv-data + npoint + yashuu + geolive sources)
 *  - PlayZ TV: PlayZ TV 2.6 APK ke andar baked built-in playlist URL (khhjjshv.com/pro.m3u8)
 *  - India / World: iptv-org ke public playlists (hazaar channels, group-title categories)
 *  - "Apni List": user khud apna M3U/JSON URL jod sakta hai (Prefs me yaad rehta hai)
 * M3U me tvg-logo/group-title/EXTVLCOPT + pipe-headers parse hote hain; ek hi naam ke
 * multiple links merge hote hain (url -> backup -> extras) — player auto-switch inhi par.
 * XXX/adult categories skip hoti hain (World list me bahut saari aati hain).
 */
object Iptv {
    class Src(val name: String, val urls: List<String>, val builtin: Boolean) {
        constructor(name: String, url: String, builtin: Boolean) : this(name, listOf(url), builtin)
    }

    private const val PLAYZ_URL = "https://khhjjshv.com/pro.m3u8"
    private val ADULT = Regex("(xxx|porn|adult|erotic|sex|18\\+|plus\\s?18|hot\\b)", RegexOption.IGNORE_CASE)

    /** Builtin playlists + user-added (long-press se remove ho sakti hain). */
    fun sources(): List<Src> {
        val out = ArrayList<Src>()
        out.add(Src("Sflex IPTV", listOf(
            "http://sflex.fun/Sflex-Jio/ZioTvPlus.php",
            "https://sflex.fun/Artl-Digital/playlist.php",
            "https://sflex.fun/SFlex-Vzy/playlist.php",
            "https://sflex.fun/SFlex-StarShare/playlist.php",
        ), true))
        out.add(Src("RC TV Live", listOf(
            "https://raw.githubusercontent.com/ptanibc/rctv-data/main/channels.json",
            "https://api.npoint.io/e112a75d034ce3281824",
            "https://yashuu1.streamxlive.workers.dev",
            "https://geolive.streamxlive.workers.dev/",
        ), true))
        out.add(Src("PlayZ TV", PLAYZ_URL, true))
        out.add(Src("India", "https://iptv-org.github.io/iptv/countries/in.m3u", true))
        out.add(Src("World", "https://iptv-org.github.io/iptv/index.m3u", true))
        App.inst.prefs.iptvPlaylists.forEachIndexed { i, u -> out.add(Src("Apni ${i + 1}", u, false)) }
        return out
    }

    fun fetch(src: Src): List<Channel> {
        val raw = ArrayList<Channel>()
        for (u in src.urls) {
            val text = httpGet(u) ?: continue
            raw.addAll(parse(text))
        }
        return merge(raw)
    }

    private fun httpGet(url: String): String? = try {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 15_000; c.readTimeout = 15_000
        c.setRequestProperty("User-Agent", Channels.UA)
        c.setRequestProperty("Origin", "https://streamxyash.vercel.app")
        c.setRequestProperty("Referer", "https://streamxyash.vercel.app/")
        c.inputStream.use { it.readBytes().toString(Charsets.UTF_8) }
    } catch (_: Throwable) { null }

    /** M3U text -> channels. JSON (array / {channels:[]} / {data:[]}) bhi chal jata hai. */
    fun parse(text: String): List<Channel> {
        val t = text.trim()
        if (t.startsWith("[") || t.startsWith("{")) {
            return Channels.parse(t).mapNotNull { Channels.map(it) }
        }
        val out = ArrayList<Channel>()
        var pendName = ""; var pendLogo = ""; var pendGroup = ""; var pendId = ""
        var pendHdrs = HashMap<String, String>()
        val proto = Regex("^[a-zA-Z][a-zA-Z0-9+.-]*://")
        for (line in t.lines()) {
            val l = line.trim()
            when {
                l.startsWith("#EXTINF:") -> {
                    val rest = l.substring(8)
                    val comma = rest.lastIndexOf(',')
                    val meta = if (comma > 0) rest.substring(0, comma) else rest
                    pendName = if (comma > 0) rest.substring(comma + 1).trim() else ""
                    pendLogo = Regex("tvg-logo=\"([^\"]*)\"").find(meta)?.groupValues?.get(1)?.trim() ?: ""
                    pendGroup = Regex("group-title=\"([^\"]*)\"").find(meta)?.groupValues?.get(1)?.trim() ?: ""
                    pendId = Regex("tvg-id=\"([^\"]*)\"").find(meta)?.groupValues?.get(1)?.trim() ?: ""
                    pendHdrs = HashMap()
                }
                l.startsWith("#EXTGRP:") -> if (pendGroup.isEmpty()) pendGroup = l.substring(8).trim()
                l.startsWith("#EXTVLCOPT:http-user-agent=") -> pendHdrs["User-Agent"] = l.substring(27).trim()
                l.startsWith("#EXTVLCOPT:http-referrer=") -> pendHdrs["Referer"] = l.substring(25).trim()
                l.startsWith("#") -> {}
                else -> {
                    if (l.isEmpty() || !proto.containsMatchIn(l)) continue
                    var url = l
                    val hdrs = HashMap(pendHdrs)
                    if (url.contains('|')) { // pipe style: url|User-Agent=x&Referer=y (ya | se alag pairs)
                        val parts = url.split('|')
                        url = parts[0].trim()
                        for (p in parts.drop(1)) for (pair in p.split('&')) {
                            val i = pair.indexOf('=')
                            if (i > 0) hdrs[pair.substring(0, i).trim().lowercase()] = pair.substring(i + 1).trim()
                        }
                    }
                    val name = pendName.ifEmpty {
                        url.substringAfterLast('/').substringBefore('?').ifEmpty { "Channel ${out.size + 1}" }
                    }
                    out.add(Channel(pendId, name, pendLogo, cat(pendGroup, name), url, "", hdrs, ""))
                    pendName = ""; pendLogo = ""; pendGroup = ""; pendId = ""; pendHdrs = HashMap()
                }
            }
        }
        return out
    }

    private fun cat(group: String, name: String): String {
        if (group.isNotEmpty() && !group.equals("null", true)) return group
        return when {
            Regex("\\b(SPORTS?|CRICKET|FOOTBALL|ESPN|TENNIS|HOCKEY|KABADDI|TEN\\s?SPORTS?|WWE)\\b", RegexOption.IGNORE_CASE).containsMatchIn(name) -> "Sports"
            Regex("\\b(NEWS|AAJ TAK|NDTV|CNN|BBC|REPUBLIC|ABP|INDIA TV|TIMES NOW|NEWS18|ZEE NEWS)\\b", RegexOption.IGNORE_CASE).containsMatchIn(name) -> "News"
            Regex("\\b(KIDS?|CARTOON|DISNEY|POGO|NICK|NICKELODEON|CHUTTI|SONY YAY|BABYTV|ANIMATION)\\b", RegexOption.IGNORE_CASE).containsMatchIn(name) -> "Kids"
            Regex("\\b(MOVIES?|CINEMA|MAX|HBO|PICTURES|PIX|MINIPLEX|STAR GOLD|GOLDMINES|FILM)\\b", RegexOption.IGNORE_CASE).containsMatchIn(name) -> "Movies"
            Regex("\\b(MUSIC|MTV|SANGEET|9XM|B4U|SONG)\\b", RegexOption.IGNORE_CASE).containsMatchIn(name) -> "Music"
            Regex("\\b(DOCU|HISTORY|NATGEO|DISCOVERY|ANIMAL|SCIENCE)\\b", RegexOption.IGNORE_CASE).containsMatchIn(name) -> "Documentary"
            Regex("\\b(DEVOTIONAL|ASTRO|DHARMA|GURU|TEMPLE|QURAN|BIBLE|GANESH|BHAKTI)\\b", RegexOption.IGNORE_CASE).containsMatchIn(name) -> "Religious"
            else -> "Entertainment"
        }
    }

    /** Ek hi channel (naam same) ke saare links ek entry me: url, backup, extras… — auto-switch ka fuel. */
    fun merge(raw: List<Channel>): List<Channel> {
        val groups = LinkedHashMap<String, MutableList<Channel>>()
        for (ch in raw) {
            val k = key(ch.name)
            if (k.isEmpty()) continue
            groups.getOrPut(k) { ArrayList() }.add(ch)
        }
        val out = ArrayList<Channel>(groups.size)
        for (g in groups.values) {
            val best = g.sortedByDescending { c ->
                (if (c.logo.isNotEmpty()) 2 else 0) + (if (c.category.isNotEmpty()) 1 else 0) +
                    (if (c.url.contains(".m3u8")) 1 else 0) + (if (c.headers.isNotEmpty()) 1 else 0)
            }.first()
            val urls = ArrayList<String>()
            fun add(u: String) { if (u.isNotEmpty() && !urls.contains(u)) urls.add(u) }
            val sorted = g.sortedByDescending { c -> if (c.url.contains(".m3u8")) 1 else 0 }
            for (c in sorted) { add(c.url); add(c.backup); c.extras.forEach { add(it) } }
            if (ADULT.containsMatchIn(best.category) || ADULT.containsMatchIn(best.name)) continue
            out.add(Channel(best.id, best.name, best.logo, best.category,
                urls.getOrElse(0) { "" }, urls.getOrElse(1) { "" }, best.headers, best.license, urls.drop(2)))
        }
        return out.sortedBy { it.name.lowercase() }
    }

    fun key(name: String) = name.lowercase().replace(Regex("[^a-z0-9]+"), "")

    // ---- offline cache (per playlist) — instant open, playlist down ho to bhi list dikhe ----
    private fun cacheFile(c: Context, idx: Int) = File(c.filesDir, "iptv_channels_$idx.json")

    fun saveCache(c: Context, idx: Int, list: List<Channel>) {
        try {
            val arr = JSONArray()
            for (ch in list) {
                val ext = JSONArray(); ch.extras.forEach { ext.put(it) }
                arr.put(JSONObject().put("id", ch.id).put("name", ch.name).put("logo", ch.logo).put("cat", ch.category)
                    .put("url", ch.url).put("backup", ch.backup).put("hdr", JSONObject(ch.headers)).put("drm", ch.license)
                    .put("ext", ext))
            }
            cacheFile(c, idx).writeText(arr.toString())
        } catch (_: Throwable) {}
    }

    fun loadCache(c: Context, idx: Int): List<Channel> = try {
        val arr = JSONArray(cacheFile(c, idx).readText())
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val hdr = HashMap<String, String>()
            o.optJSONObject("hdr")?.let { h -> for (k in h.keys()) hdr[k] = h.optString(k) }
            val ext = o.optJSONArray("ext") ?: JSONArray()
            Channel(o.optString("id"), o.optString("name"), o.optString("logo"), o.optString("cat"),
                o.optString("url"), o.optString("backup"), hdr, o.optString("drm"),
                (0 until ext.length()).map { ext.optString(it) }.filter { it.isNotEmpty() })
        }.filter { it.url.isNotEmpty() }
    } catch (_: Throwable) { emptyList() }
}

/** "IPTV" tile screen: playlist chips + category chips + channel grid + search + apna URL jodne ka dialog. */
class IptvActivity : BaseActivity() {
    companion object { const val FAV_CAT = "★ Favourites" }
    private lateinit var grid: RecyclerView
    private lateinit var sub: TextView
    private lateinit var search: EditText
    private lateinit var plRow: LinearLayout
    private lateinit var chipsRow: LinearLayout
    private lateinit var loading: View
    private lateinit var emptyBox: View
    private lateinit var empty: TextView
    private lateinit var btnRetry: TextView
    private var cards: ChannelAdapter? = null
    private var all: List<Channel> = emptyList()
    private var cat = "All"
    private var cur = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_iptv)
        grid = findViewById(R.id.grid)
        sub = findViewById(R.id.sub)
        search = findViewById(R.id.search)
        plRow = findViewById(R.id.plRow)
        chipsRow = findViewById(R.id.chipsRow)
        loading = findViewById(R.id.loading)
        emptyBox = findViewById(R.id.emptyBox)
        empty = findViewById(R.id.empty)
        btnRetry = findViewById(R.id.btnRetry)
        grid.itemAnimator = null
        grid.layoutManager = GridLayoutManager(this, 5)
        cards = ChannelAdapter({ list, i -> open(list, i) }, { App.inst.prefs.iptvFavs }, { ch -> toggleFav(ch) })
        grid.adapter = cards
        btnRetry.setOnClickListener { reload() }
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) { applyFilter() }
        })
        cur = App.inst.prefs.iptvPlaylist.coerceIn(0, Iptv.sources().lastIndex)
        val cached = Iptv.loadCache(this, cur)
        if (cached.isNotEmpty()) {
            all = cached
            afterData()
            grid.post { grid.getChildAt(0)?.requestFocus() }
        } else {
            loading.visibility = View.VISIBLE
            buildPlaylistRow()
        }
        reload()
    }

    private fun reload() {
        loading.visibility = View.VISIBLE
        emptyBox.visibility = View.GONE
        val src = Iptv.sources().getOrNull(cur) ?: return finish()
        App.inst.io.launch {
            val list = try { Iptv.fetch(src) } catch (_: Throwable) { emptyList() }
            runOnUiThread {
                loading.visibility = View.GONE
                if (list.isNotEmpty()) {
                    Iptv.saveCache(this@IptvActivity, cur, list)
                    App.inst.prefs.iptvCount = list.size
                    all = list
                    afterData()
                    if (!search.hasFocus()) grid.post { grid.getChildAt(0)?.requestFocus() }
                } else if (all.isEmpty()) {
                    empty.text = "Is playlist se channel nahi aaye — internet check karo, dusri playlist chuno ya apna URL jodo (+ URL chip)"
                    btnRetry.visibility = View.VISIBLE
                    emptyBox.visibility = View.VISIBLE
                    btnRetry.requestFocus()
                }
            }
        }
    }

    private fun afterData() {
        buildPlaylistRow()
        buildChips()
        applyFilter()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun chip(text: String, selected: Boolean, color: Int): TextView {
        val chip = TextView(this)
        chip.text = text
        chip.textSize = 12f
        chip.setTypeface(chip.typeface, Typeface.BOLD)
        Fonts.apply(chip)
        chip.setBackgroundResource(R.drawable.chip_bg)
        chip.setPadding(dp(14), dp(6), dp(16), dp(6))
        chip.gravity = Gravity.CENTER_VERTICAL
        chip.isFocusable = true; chip.isClickable = true
        chip.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { marginEnd = dp(10) }
        Focus.grow(chip, 1.06f)
        chip.setTextColor(if (selected) color else 0xFFFFFFFF.toInt())
        return chip
    }

    private fun buildPlaylistRow() {
        plRow.removeAllViews()
        val label = TextView(this)
        label.text = "Playlist:"
        label.textSize = 12f
        label.setTypeface(label.typeface, Typeface.BOLD)
        Fonts.apply(label)
        label.setTextColor(0x88FFFFFF.toInt())
        label.setPadding(0, dp(6), dp(8), dp(6))
        label.gravity = Gravity.CENTER_VERTICAL
        plRow.addView(label)
        val srcs = Iptv.sources()
        for ((i, s) in srcs.withIndex()) {
            val chip = chip(if (i == cur) "● " + s.name else s.name, i == cur, 0xFF00D2FF.toInt())
            chip.setOnClickListener { selectPlaylist(i) }
            if (!s.builtin) chip.setOnLongClickListener { removePlaylist(i); true }
            plRow.addView(chip)
        }
        val add = chip("+ URL", false, 0xFF30D158.toInt())
        add.setOnClickListener { addUrlDialog() }
        plRow.addView(add)
    }

    private fun selectPlaylist(i: Int) {
        val srcs = Iptv.sources()
        if (i == cur || i !in srcs.indices) return
        cur = i
        App.inst.prefs.iptvPlaylist = i
        cat = "All"
        App.inst.prefs.iptvCategory = "All"
        val cached = Iptv.loadCache(this, cur)
        all = cached
        afterData()
        if (cached.isEmpty()) loading.visibility = View.VISIBLE
        reload()
    }

    private fun removePlaylist(i: Int) {
        val srcs = Iptv.sources()
        if (i !in srcs.indices || srcs[i].builtin) return
        val custom = App.inst.prefs.iptvPlaylists.toMutableList()
        val off = srcs.count { it.builtin } // jitne builtin, custom uske baad shuru hote hain
        val removed = custom.getOrNull(i - off)
        if (removed == null) return
        custom.removeAt(i - off)
        App.inst.prefs.iptvPlaylists = custom
        if (cur == i) { cur = 0; App.inst.prefs.iptvPlaylist = 0; all = emptyList(); reload() }
        afterData()
        Toast.makeText(this, "Playlist hatadi: $removed", Toast.LENGTH_SHORT).show()
    }

    private fun addUrlDialog() {
        val d = Dialog(this)
        d.requestWindowFeature(Window.FEATURE_NO_TITLE)
        d.setContentView(R.layout.dialog_iptv_url)
        d.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
        d.window?.setDimAmount(0.65f)
        val et = d.findViewById<EditText>(R.id.urlEdit)
        d.findViewById<View>(R.id.btnClose).setOnClickListener { d.dismiss() }
        d.findViewById<View>(R.id.btnAdd).setOnClickListener {
            val u = et.text.toString().trim()
            if (!u.startsWith("http")) {
                Toast.makeText(this, "Ye URL nahi lag raha — http ya https se shuru hona chahiye", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val custom = App.inst.prefs.iptvPlaylists + u
            App.inst.prefs.iptvPlaylists = custom
            App.inst.prefs.iptvPlaylist = Iptv.sources().size - 1 // naya add hua last me
            cur = App.inst.prefs.iptvPlaylist
            all = emptyList()
            d.dismiss()
            afterData()
            loading.visibility = View.VISIBLE
            reload()
            Toast.makeText(this, "Playlist jod di — channels aa rahe hain…", Toast.LENGTH_SHORT).show()
        }
        et.requestFocus()
        d.show()
        et.post {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
            imm.showSoftInput(et, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT)
        }
    }

    private fun buildChips() {
        val cats = LinkedHashSet<String>()
        all.forEach { cats.add(it.category) }
        val order = listOf("All", "Sports", "Entertainment", "Movies", "News", "Music", "Kids", "Documentary", "Religious", "Regional")
        val sorted = cats.sortedBy { c -> order.indexOf(c).takeIf { it >= 0 } ?: (100 + c[0].code) }
        chipsRow.removeAllViews()
        val saved = App.inst.prefs.iptvCategory
        cat = if (saved == FAV_CAT || saved == "All" || sorted.contains(saved)) saved else "All"
        // ★ Favourites sabse pehle — kisi bhi channel par OK dabake rakho, favourite ban jayega
        for (c in listOf(FAV_CAT, "All") + sorted) {
            val chip = chip(c, c == cat, chipColor(c))
            chip.setOnClickListener { selectCat(c) }
            chipsRow.addView(chip)
        }
    }

    private fun chipColor(c: String) = if (c == FAV_CAT) 0xFFFFD54A.toInt() else 0xFF00D2FF.toInt()

    private fun selectCat(c: String) {
        cat = c
        App.inst.prefs.iptvCategory = c
        for (i in 0 until chipsRow.childCount) {
            val chip = chipsRow.getChildAt(i) as TextView
            val cc = chip.text.toString()
            chip.setTextColor(if (cc == c) chipColor(cc) else 0xFFFFFFFF.toInt())
        }
        applyFilter()
    }

    private fun isFav(ch: Channel) = App.inst.prefs.iptvFavs.contains(ch.name.lowercase().trim())

    private fun toggleFav(ch: Channel) {
        val key = ch.name.lowercase().trim()
        val favs = App.inst.prefs.iptvFavs.toMutableSet()
        val added = if (favs.contains(key)) { favs.remove(key); false } else { favs.add(key); true }
        App.inst.prefs.iptvFavs = favs
        Toast.makeText(this,
            if (added) "★ ${ch.name} — favourites me add ho gaya" else "${ch.name} — favourites se hata diya",
            Toast.LENGTH_SHORT).show()
        if (cat == FAV_CAT) applyFilter() else cards?.notifyDataSetChanged()
    }

    private fun applyFilter() {
        val q = search.text.toString().trim().lowercase()
        val list = when {
            q.isNotEmpty() -> all.filter { it.name.lowercase().contains(q) }
            cat == FAV_CAT -> all.filter { isFav(it) }
            cat == "All" -> all
            else -> all.filter { it.category == cat }
        }
        val srcName = Iptv.sources().getOrNull(cur)?.name ?: ""
        sub.text = when {
            all.isEmpty() -> "Channels load ho rahe hain…"
            q.isNotEmpty() -> "${Fmt.count(list.size)} mile"
            cat == FAV_CAT -> "★ ${Fmt.count(list.size)} favourite channels · (toggle: channel par OK dabake rakho)"
            cat != "All" -> "${Fmt.count(list.size)} channels · $cat · $srcName"
            else -> "${Fmt.count(list.size)} channels · $srcName"
        }
        cards?.set(list)
        if (list.isEmpty() && all.isNotEmpty()) {
            empty.text = if (cat == FAV_CAT) "Koi favourite nahi abhi — kisi channel par OK dabake rakho, ★ lag jayega"
                         else "Is category / search me kuch nahi mila"
            btnRetry.visibility = View.GONE
            emptyBox.visibility = View.VISIBLE
        } else if (loading.visibility != View.VISIBLE) {
            emptyBox.visibility = View.GONE
        }
    }

    private fun open(list: List<Channel>, index: Int) {
        LivePlayActivity.queue = list
        startActivity(Intent(this, LivePlayActivity::class.java).putExtra("index", index).putExtra("iptv", true))
    }

    override fun dispatchKeyEvent(e: KeyEvent): Boolean {
        if (e.action == KeyEvent.ACTION_DOWN && e.keyCode == KeyEvent.KEYCODE_MENU) { reload(); return true }
        return super.dispatchKeyEvent(e)
    }
}
