package com.rgbotz.tv

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

/**
 * v2.73 - IPTV BROWSE (channel list + TiviMate-style EPG guide) — Live TV se POORA ALAG.
 *
 * Pehle ye screen Live TV wali hi activity ka "IPTV section" tha (ek activity dono ke liye).
 * Ab IPTV ka apna activity hai: apna player (IptvPlaybackActivity), apna network layer
 * (IptvNet), apna layout (activity_iptv_browser). Har line yahan purane IPTV path ka
 * verbatim copy hai — sirf Live TV wale branches (server tabs, grid, chips, workers) nahi hain.
 * Live TV wali activities ko ye file reference nahi karti (sirf `Channel` model common).
 */
class IptvBrowseActivity : BaseActivity() {

    private lateinit var grid: RecyclerView
    private lateinit var sub: TextView
    private lateinit var search: EditText
    private lateinit var serverRow: LinearLayout
    private lateinit var chipsRow: LinearLayout
    private lateinit var loading: View
    private lateinit var emptyBox: View
    private lateinit var empty: TextView
    private lateinit var btnRetry: TextView
    private lateinit var btnRemovePls: TextView

    private var all: List<Channel> = emptyList()
    private var iptvMaster: List<Channel> = emptyList()
    private lateinit var guideBox: FrameLayout
    private var guide: IptvGuide? = null
    // v2.87 — NAYA NextGenTV-style home screen + TiviMate guide ab "Info" se khulta hai
    private var home: IptvHome? = null
    private var guideMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_iptv_browser)

        grid = findViewById(R.id.grid)
        sub = findViewById(R.id.sub)
        search = findViewById(R.id.search)
        // v2.81 — purana header guide ke NEECHE off-screen hai, par iska EditText focusable
        // tha: kholte hi initial focus isse le leta tha aur TV-keyboard (IME) poore guide par
        // khul jata tha (user: "IPTV kholte hi overflow bahut zyada — search ke wajah se?").
        // Ye field guide mode me kabhi use nahi hoti (search dialog alag hai) — focus band.
        search.isFocusable = false
        search.isFocusableInTouchMode = false
        serverRow = findViewById(R.id.serverRow)
        chipsRow = findViewById(R.id.chipsRow)
        loading = findViewById(R.id.loading)
        emptyBox = findViewById(R.id.emptyBox)
        empty = findViewById(R.id.empty)
        btnRetry = findViewById(R.id.btnRetry)
        btnRemovePls = findViewById(R.id.btnRemovePls)
        btnRemovePls.setOnClickListener { removeDialog() }
        grid.itemAnimator = null
        grid.layoutManager = GridLayoutManager(this, 5)

        btnRetry.setOnClickListener {
            // playlist nahi hai to Retry button = "+ ADD PLAYLIST" dialog
            if (Iptv.lists(this).isEmpty()) addDialog() else reload()
        }

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) { applyFilter() }
        })
        // v2.80 — IPTV favourites ab APNE set me (Live TV ke tvFavs se alag). Pehli baar
        // Live TV ke purane favourites seed hote hain, uske baad dono poore alag chalte hain.
        if (!App.inst.prefs.iptvFavsSeeded) {
            App.inst.prefs.iptvFavs = App.inst.prefs.tvFavs
            App.inst.prefs.iptvFavsSeeded = true
        }
        guideBox = findViewById(R.id.guideBox)
        guide = IptvGuide(this, { ch -> playFromGuide(ch) }, { addDialog() }, { guideSearchDialog() }, { removeDialog() })
        guideBox.addView(guide!!.view())

        // v2.87 — NAYA IPTV HOME (user ka NextGenTV-style design): top bar (logo+search+time)
        // + Categories sidebar (counts) + numbered channel list (logo + ★) + right panel
        // (preview + Now Playing/Next + Watch/Favourite/Info). TiviMate EPG guide "ⓘ Info" se.
        home = IptvHome(this,
            { ch -> playFromHome(ch) },
            { openGuide() },
            { guideSearchDialog() },
            { addDialog() },
            { removeDialog() })
        addContentView(home!!.view(), android.view.ViewGroup.LayoutParams(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
            android.view.ViewGroup.LayoutParams.MATCH_PARENT))

        // TiviMate guide full-screen; purana grid / playlist-row / category-chips hamesha GONE
        grid.visibility = View.GONE
        serverRow.visibility = View.GONE
        chipsRow.visibility = View.GONE
        // v2.82 — root FrameLayout hai: header ka title/sub/search aur footer guide ke UPAR
        // OVERLAY ho rahe the (screenshot: "Live TV" + DOOSRA search box + footer sab guide
        // par chipke hue = saara "overflow" + "2 search option"). Guide mode me in sab ka
        // use nahi — ab sirf sidebar ka ⌕ Search bachta hai. (loading/emptyBox/btnRetry
        // fallback ke liye upar hi rakhe hain — v2.63 ka intent waisa hi)
        findViewById<View>(R.id.title).visibility = View.GONE
        findViewById<View>(R.id.footer).visibility = View.GONE
        sub.visibility = View.GONE
        search.visibility = View.GONE
        guideBox.visibility = View.GONE   // v2.87 — default ab IptvHome; guide "ⓘ Info" se
        Iptv.onEpg = { guide?.refreshEpg(); home?.refresh() }   // EPG aate hi dono refresh
        // playlist na ho to purana cache bhi NA dikhao (removed channels) — fresh reload
        val cached = if (Iptv.lists(this).isEmpty()) emptyList() else IptvNet.loadCache(this)
        iptvMaster = cached
        if (cached.isNotEmpty()) {
            all = iptvFilter()
            afterData()
        } else {
            loading.visibility = View.VISIBLE
        }
        reload()
    }

    /** Playlists fetch: pehle bot ke naye /iptv commands, phir Iptv.fetch + EPG ensure. */
    private fun reload() {
        loading.visibility = View.VISIBLE
        emptyBox.visibility = View.GONE
        App.inst.io.launch {
            Iptv.pull(this@IptvBrowseActivity)
            val list = try {
                Iptv.fetch(this@IptvBrowseActivity)
            } catch (_: Throwable) { emptyList() }
            if (list.isNotEmpty()) Iptv.epgEnsure(this@IptvBrowseActivity, list)
            runOnUiThread {
                loading.visibility = View.GONE
                if (list.isNotEmpty()) {
                    IptvNet.saveCache(this@IptvBrowseActivity, list)
                    App.inst.prefs.tvIptvCount = list.size
                    iptvMaster = list
                    all = iptvFilter()
                    afterData()
                    if (guideMode) guideBox.visibility = View.VISIBLE   // v2.87 — home default hai
                } else if (all.isEmpty() || Iptv.lists(this@IptvBrowseActivity).isEmpty()) {
                    // playlists remove ho gayi to stale channels bhi hatao
                    if (Iptv.lists(this@IptvBrowseActivity).isEmpty() && iptvMaster.isNotEmpty()) {
                        iptvMaster = emptyList()
                        all = emptyList()
                        afterData()
                    }
                    guideBox.visibility = View.GONE   // playlist nahi / fetch fail — instructions
                    iptvEmpty()
                }
            }
        }
    }

    private fun afterData() {
        guide!!.setData(iptvMaster)   // guide refresh (ⓘ Info se khulta hai)
        home?.setData(iptvMaster)     // v2.87 — naye home screen ko bhi
        applyFilter()
    }

    private fun applyFilter() {
        // v2.80 — hidden EditText (hamesha khali) guide ki query ROZ wipe kar raha tha:
        // search/favourites chalte hi background reload unhe uda deta tha ("search/fav
        // kaam nahi kar raha"). Ab sirf non-empty EditText text guide ko jata hai, warna
        // guide apna query/favourites state khud rakhta hai.
        val q = search.text.toString().trim()
        if (q.isNotEmpty()) guide?.search(q)
        sub.text = "${guide?.currentList()?.size ?: 0} channels · IPTV (TiviMate guide)"
        return
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    /** Selected playlist ("" = All) ke channels — chips row ka filter. */
    private fun iptvFilter(): List<Channel> {
        val t = App.inst.prefs.iptvTag
        if (t.isEmpty() || iptvMaster.isEmpty()) return iptvMaster
        val f = iptvMaster.filter { it.tag == t }
        return if (f.isEmpty()) iptvMaster else f
    }

    /** IPTV empty state — playlist na ho to TiviMate-jaisa add instructions. */
    private fun iptvEmpty() {
        val n = Iptv.lists(this).size
        empty.text = if (n == 0)
            "IPTV ab TiviMate-STYLE hai — purane sab channels remove. Apni playlist add karo:\n\n" +
                "1) niche + ADD PLAYLIST dabao (M3U URL ya Xtream host/user/pass)\n" +
                "2) ya bot ko DM bhejo: /iptv add <m3u-url>\n" +
                "    Xtream: /iptv xtream <host> <user> <pass>\n" +
                "    EPG: /iptv epg <xmltv-url>   ·   List: /iptv list"
        else {
            // v2.61 — wajah bhi dikhaao (Iptv.lastNote: per-playlist ✓/✗ status)
            val note = Iptv.lastNote
            if (note.isEmpty()) "Playlist fetch nahi hui — internet check karke dobara try karo"
            else "Playlist fetch fail ($n playlists):\n$note\n\nNiche ✕ REMOVE PLAYLIST dabao — kharab/dead URL hatao, phir RETRY"
        }
        btnRetry.text = if (n == 0) "+  ADD PLAYLIST" else "RETRY"
        btnRetry.visibility = View.VISIBLE
        // v2.62 — remove ka ASLI button (pehle sirf text me likha tha, option nahi tha)
        btnRemovePls.visibility = if (n > 0) View.VISIBLE else View.GONE
        emptyBox.visibility = View.VISIBLE
        btnRetry.requestFocus()
    }

    /** v2.62 — TiviMate ka "Playlist type" dialog FULL parity (screenshot): dark full-width
     *  bottom sheet — left: hamburger+plus icon + "Playlist type", middle: options
     *  (M3U / Xtream / Stalker / Remove / Use-your-phone), right: Cancel. */
    private fun addDialog() {
        val dlg = android.app.Dialog(this)
        dlg.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(0xFF10151C.toInt())
            setPadding(dp(34), dp(30), dp(34), dp(34))
            gravity = Gravity.CENTER_VERTICAL
        }
        // ---- left: icon + title ----
        val left = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 4f)
        }
        left.addView(PlusListIcon(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(62), dp(62)).apply { marginEnd = dp(18) }
        })
        val title = TextView(this)
        title.text = "Playlist type"
        title.textSize = 24f
        title.setTypeface(title.typeface, Typeface.BOLD)
        Fonts.apply(title)
        title.setTextColor(0xFFFFFFFF.toInt())
        left.addView(title)
        root.addView(left)

        // ---- middle: options ----
        val mid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 5f)
        }
        fun opt(main: String, sub: String? = null, onClick: () -> Unit): View {
            val r = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(8), dp(11), dp(8), dp(11))
                isFocusable = true; isClickable = true
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            }
            val t = TextView(this)
            t.text = main
            t.textSize = 16f
            t.setTypeface(t.typeface, Typeface.BOLD)
            Fonts.apply(t)
            t.setTextColor(0xFFFFFFFF.toInt())
            r.addView(t)
            sub?.let {
                val s = TextView(this)
                s.text = it
                s.textSize = 12f
                Fonts.apply(s)
                s.setTextColor(0x88FFFFFF.toInt())
                r.addView(s)
            }
            r.setOnFocusChangeListener { v, f -> v.setBackgroundColor(if (f) 0x33FFFFFF else 0x00000000) }
            r.setOnClickListener { onClick() }
            return r
        }
        mid.addView(opt("M3U playlist") { dlg.dismiss(); urlDialog() })
        mid.addView(opt("Xtream Codes") { dlg.dismiss(); xtreamDialog() })
        // Stalker Portal — TiviMate dialog me dikhta hai; parser abhi nahi hai, honest toast
        mid.addView(opt("Stalker Portal") {
            android.widget.Toast.makeText(this, "Stalker Portal abhi support nahi — M3U ya Xtream use karo", android.widget.Toast.LENGTH_SHORT).show()
        })
        // v2.61 se — in-app REMOVE (pehle sirf bot DM /iptv del se hota tha)
        val nPls = Iptv.lists(this).size
        if (nPls > 0) mid.addView(opt("Remove playlist", "$nPls playlist${if (nPls > 1) "s" else ""} added") { dlg.dismiss(); removeDialog() })
        mid.addView(opt("Use your phone or computer", "Type the details there instead of with the remote") { dlg.dismiss(); dmHelpDialog() })
        root.addView(mid)

        // ---- right: Cancel ----
        val cancel = TextView(this)
        cancel.text = "Cancel"
        cancel.textSize = 16f
        Fonts.apply(cancel)
        cancel.setTextColor(0xFFAAAAAA.toInt())
        cancel.gravity = Gravity.CENTER
        cancel.isFocusable = true; cancel.isClickable = true
        cancel.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 2f)
        cancel.setOnFocusChangeListener { v, f -> v.setBackgroundColor(if (f) 0x33FFFFFF else 0x00000000) }
        cancel.setOnClickListener { dlg.dismiss() }
        root.addView(cancel)

        dlg.setContentView(root)
        dlg.window?.apply {
            setBackgroundDrawable(android.graphics.drawable.ColorDrawable(0x00000000))
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.BOTTOM)
            setDimAmount(0.6f)
        }
        dlg.show()
        mid.getChildAt(0)?.requestFocus()
    }

    /** TiviMate ka playlist-add icon (hamburger + plus) — custom draw, font-safe. */
    private class PlusListIcon(context: android.content.Context) : android.view.View(context) {
        private val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt(); style = android.graphics.Paint.Style.FILL
        }
        override fun onDraw(c: android.graphics.Canvas) {
            val w = width.toFloat(); val h = height.toFloat()
            val bar = h * 0.11f; val gap = h * 0.13f
            var y = h * 0.06f
            for (i in 0..2) {
                c.drawRoundRect(android.graphics.RectF(0f, y, w * 0.68f, y + bar), bar, bar, paint)
                y += bar + gap
            }
            val cx = w * 0.84f; val cy = h * 0.62f; val arm = h * 0.26f; val t = h * 0.10f
            c.drawRoundRect(android.graphics.RectF(cx - arm, cy - t / 2, cx + arm, cy + t / 2), t / 2, t / 2, paint)
            c.drawRoundRect(android.graphics.RectF(cx - t / 2, cy - arm, cx + t / 2, cy + arm), t / 2, t / 2, paint)
        }
    }

    /** M3U URL input (Playlist type → M3U playlist). */
    private fun urlDialog() {
        val et = EditText(this)
        et.hint = "http://host/playlist.m3u  [naam]"
        et.setSingleLine(true)
        android.app.AlertDialog.Builder(this)
            .setTitle("M3U playlist")
            .setView(et)
            .setPositiveButton("ADD") { _, _ -> handleAddInput("/iptv add ${et.text.toString().trim()}") }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /** Xtream Codes input (Playlist type → Xtream Codes): host/user/pass. */
    private fun xtreamDialog() {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0) }
        fun f(hint: String): EditText = EditText(this).apply {
            this.hint = hint
            setSingleLine(true)
            box.addView(this, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(6) })
        }
        val host = f("Server URL (http://host:port)")
        val user = f("Username")
        val pass = f("Password")
        android.app.AlertDialog.Builder(this)
            .setTitle("Xtream Codes")
            .setView(box)
            .setPositiveButton("ADD") { _, _ ->
                handleAddInput("/iptv xtream ${host.text} ${user.text} ${pass.text}")
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /** v2.61 — in-app playlist REMOVE: list → confirm → /iptv del (toast + reload handleAddInput se). */
    private fun removeDialog() {
        val pls = Iptv.lists(this)
        if (pls.isEmpty()) {
            android.widget.Toast.makeText(this, "Koi playlist nahi — pehle + ADD PLAYLIST se add karo", android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        val names = pls.map { it.name }.toTypedArray()
        android.app.AlertDialog.Builder(this)
            .setTitle("Remove playlist")
            .setItems(names) { _, which ->
                val nm = names[which]
                android.app.AlertDialog.Builder(this)
                    .setTitle("Remove \"$nm\"?")
                    .setMessage("Is playlist ke saare channels IPTV se hat jayenge.")
                    .setPositiveButton("REMOVE") { _, _ ->
                        // selected tag isi playlist ka ho to clear (warna chips/filter stale)
                        if (App.inst.prefs.iptvTag.equals(nm, true)) App.inst.prefs.iptvTag = ""
                        handleAddInput("/iptv del $nm")
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /** "Use your phone or computer" — bot DM par commands (TiviMate dialog ka 4th option). */
    private fun dmHelpDialog() {
        android.app.AlertDialog.Builder(this)
            .setTitle("Use your phone or computer")
            .setMessage("Bot ko DM bhejo (yahi remote ki jagah type ho jata hai):\n\n" +
                "/iptv add <m3u-url>\n/iptv xtream <host> <user> <pass>\n/iptv epg <xmltv-url>\n/iptv list\n/iptv del <naam>\n\n" +
                "Command bhejne ke baad IPTV screen dobara kholo — playlist auto aa jayegi.")
            .setPositiveButton("OK", null)
            .show()
    }

    /** Dono dialogs ka common: command chalao + toast + reload. */
    private fun handleAddInput(cmd: String) {
        // khali/malformed input → Iptv.handle help text toast karega (guard ki zarurat nahi)
        loading.visibility = View.VISIBLE
        App.inst.io.launch {
            val reply = Iptv.handle(this@IptvBrowseActivity, cmd)
            runOnUiThread {
                android.widget.Toast.makeText(this@IptvBrowseActivity, reply, android.widget.Toast.LENGTH_LONG).show()
                reload()
            }
        }
    }

    private fun open(list: List<Channel>, index: Int) {
        IptvPlaybackActivity.queue = list
        startActivity(Intent(this, IptvPlaybackActivity::class.java).putExtra("index", index))
    }

    /** v2.87 — naye home ka Watch: current filtered list + index player ko jata hai. */
    private fun playFromHome(ch: Channel) {
        val list = home?.currentList() ?: return
        val i = list.indexOfFirst { it === ch }
        if (i >= 0) open(list, i)
    }

    /** v2.87 — Info/EPG: TiviMate guide mode (BACK = wapas naye home par). */
    private fun openGuide() {
        guideMode = true
        home?.pause()
        home?.view()?.visibility = View.GONE
        guideBox.visibility = View.VISIBLE
        guide?.refreshEpg()
    }

    private fun closeGuide() {
        guideMode = false
        guide?.pause()
        guideBox.visibility = View.GONE
        home?.view()?.visibility = View.VISIBLE
        home?.resume()
    }

    /** v2.60 — guide me row click → TiviMate player (guide ki filtered list ke saath). */
    private fun playFromGuide(ch: Channel) {
        val list = guide?.currentList() ?: return
        val i = list.indexOfFirst { it.url == ch.url && it.name == ch.name }
        if (i >= 0) open(list, i)
    }

    /** v2.60 — guide ka Search row: TV-keyboard dialog → guide filter.
     *  v2.80 — purani query PREFILL (edit/clear asaan); khali "Search" = search clear. */
    private fun guideSearchDialog() {
        val et = EditText(this)
        et.hint = "Channel ka naam… (khali = search clear)"
        et.setSingleLine(true)
        et.setText(guide?.currentQuery() ?: "")
        android.app.AlertDialog.Builder(this)
            .setTitle("Channel dhundo")
            .setView(et)
            .setPositiveButton("Search") { _, _ -> val q = et.text.toString(); guide?.search(q); home?.setQuery(q) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onPause() {
        super.onPause()
        guide?.pause()   // preview player release (TiviGuide)
        home?.pause()    // v2.87 — home preview bhi
    }

    override fun onResume() {
        super.onResume()
        if (guideMode) guide?.resume() else home?.resume()   // v2.87 — jo screen dikh rahi hai
        // v2.81 — wapas aane par EPG bhi fresh rakho (epgEnsure khud 6h TTL guard karta hai)
        if (iptvMaster.isNotEmpty()) App.inst.io.launch { Iptv.epgEnsure(this@IptvBrowseActivity, iptvMaster) }
    }

    override fun dispatchKeyEvent(e: KeyEvent): Boolean {
        if (e.action == KeyEvent.ACTION_DOWN && e.keyCode == KeyEvent.KEYCODE_MENU) { reload(); return true }
        // v2.87 — guide (EPG) mode se BACK = wapas naye home par
        if (e.action == KeyEvent.ACTION_DOWN && e.keyCode == KeyEvent.KEYCODE_BACK && guideMode) { closeGuide(); return true }
        // v2.80 — search chalu ho to BACK pehle usse clear kare (TiviMate jaisa); dobara BACK = screen band
        if (e.action == KeyEvent.ACTION_DOWN && e.keyCode == KeyEvent.KEYCODE_BACK && guide?.backClearsSearch() == true) return true
        if (e.action == KeyEvent.ACTION_DOWN && e.keyCode == KeyEvent.KEYCODE_BACK && home?.backClearsSearch() == true) return true
        return super.dispatchKeyEvent(e)
    }

}
