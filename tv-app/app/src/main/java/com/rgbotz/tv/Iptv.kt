package com.rgbotz.tv

import android.content.Context
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** Ek EPG programme (XMLTV <programme>) — start/end epoch ms + title. */
class IptvProg(val st: Long, val en: Long, val t: String)

/**
 * v2.59 — IPTV tile TiviMate-STYLE hai: user APNI playlists add karta hai (jaise TiviMate me
 * Add playlist):
 *  - In-app: LIVE TV → IPTV → "+ ADD" chip (M3U URL ya Xtream host/user/pass)
 *  - Bot DM (TV pe typing mushkil isliye): /iptv add <m3u-url> | /iptv xtream <host> <user>
 *    <pass> | /iptv epg <xmltv-url> | /iptv del <naam> | /iptv list | /iptv clear
 * M3U/Xtream(get.php) parse Channels.parseM3U pipeline se hi (groups, logos, #KODIPROP
 * headers/license sab) — playback IptvPlaybackActivity (v2.73: IPTV ka apna player).
 * EPG = XMLTV (xmltv_url): card pe "ab chal raha" (title + next) dikhta hai.
 *
 * v2.65 — add/remove option YAHIN RAHEGA (user: "Built in nahi chahiye add remove wala option
 * chahiye"). Reliability fixes:
 *  1) sflex panel ka directory casing origin-sensitive hai — "SFlex-Jio/ZioTvPlus.php" par 404,
 *     "Sflex-Jio/ZioTvPlus.php" par 200/1001 channels (CF cache kabhi-kabhi purani casing bhi
 *     serve karta hai, isliye TiviMate me kabhi-kabhi chal jata hai). Har playlist URL ke
 *     casing variants bhi fallback sources ban gaye hain.
 *  2) Same channel doosri playlist par mila to BACKUP stream — play fail → auto-switch.
 */
object Iptv {
    class Pls(val name: String, val url: String, val epg: String)

    private const val EPG_TTL = 6 * 3600_000L

    /** Per-playlist fetch status (v2.61) — "✓ naam: 214" / "✗ naam: wajah". Fetch fail
     *  par iptvEmpty() isi ko dikhati hai, taaki kharab URL samajh aaye. */
    @Volatile var lastNote: String = ""

    // ---------------- playlists (prefs-backed) ----------------

    fun lists(ctx: Context): List<Pls> {
        return try {
            val a = JSONArray(App.inst.prefs.iptvPls)
            (0 until a.length()).mapNotNull { i ->
                val o = a.optJSONObject(i) ?: return@mapNotNull null
                val u = o.optString("url")
                if (u.startsWith("http")) Pls(o.optString("name"), u, o.optString("epg", "")) else null
            }
        } catch (_: Throwable) { emptyList() }
    }

    private fun save(ctx: Context, list: List<Pls>) {
        val a = JSONArray()
        for (p in list) a.put(JSONObject().put("name", p.name).put("url", p.url).put("epg", p.epg))
        App.inst.prefs.iptvPls = a.toString()
    }

    // ---------------- fetch — har playlist IptvNet.fetch/parseM3U pipeline se (v2.73: Live TV se alag) ----------------

    private val pool = Executors.newFixedThreadPool(4)

    fun fetch(ctx: Context): List<Channel> {
        val pls = lists(ctx)
        if (pls.isEmpty()) { lastNote = ""; return emptyList() }
        // v2.61 — har playlist apna future + status note (90s: bade Xtream lists bhi poore aayein)
        val futs = pls.map { pl ->
            pl to pool.submit(Callable<Pair<List<Channel>, String>> {
                try {
                    // v2.65 — sources=urlVariants → primary + casing-variant fallback;
                    // fetchStatic har source ka future alag chalata hai, 404 wala silently skip
                    val l = IptvNet.fetch(urlVariants(pl.url)).map { ch ->
                        // Channel data-class nahi hai — seedha naya bana ke playlist tag lagao
                        Channel(ch.id, ch.name, ch.logo, ch.category, ch.url, ch.backup,
                            ch.headers, ch.license, ch.licenseHeaders, ch.mime, pl.name)
                    }
                    l to ""
                } catch (e: Throwable) { emptyList<Channel>() to why(e) }
            })
        }
        val byName = LinkedHashMap<String, Channel>()
        val notes = ArrayList<String>(pls.size)
        for ((pl, f) in futs) try {
            val (l, err) = f.get(90, TimeUnit.SECONDS)
            // v2.83 — M3U header ka x-tvg-url apne aap set (TiviMate jaisa) — sirf khali epg me;
            // /iptv epg se manually diya gaya URL override rehta hai
            if (pl.epg.isEmpty()) {
                val tvg = urlVariants(pl.url).firstNotNullOfOrNull { s -> IptvNet.headerTvg(s).ifEmpty { null } } ?: ""
                if (tvg.isNotEmpty()) {
                    val cur = lists(ctx).toMutableList()
                    val i = cur.indexOfFirst { it.url == pl.url }
                    if (i >= 0) { cur[i] = Pls(pl.name, pl.url, tvg); save(ctx, cur) }
                }
            }
            if (err.isNotEmpty()) notes.add("✗ ${pl.name}: $err")
            else if (l.isEmpty()) notes.add("✗ ${pl.name}: 0 channels — playlist khali/HTML/redirect hai (URL browser me kholke dekho)")
            else notes.add("✓ ${pl.name}: ${l.size} channels")
            for (ch in l) {
                val key = ch.name.lowercase().trim()
                val ex = byName[key]
                if (ex == null) byName[key] = ch
                else if (ex.backup.isEmpty() && ex.url != ch.url)
                    // v2.65 — same channel doosri playlist par bhi hai → backup stream
                    // (play fail hone par LivePlayActivity auto-switch karega)
                    byName[key] = Channel(ex.id, ex.name, ex.logo, ex.category, ex.url, ch.url,
                        ex.headers, ex.license, ex.licenseHeaders, ex.mime, ex.tag)
            }
        } catch (e: Throwable) {
            notes.add("✗ ${pl.name}: ${e.message ?: e.javaClass.simpleName}")
        }
        lastNote = notes.joinToString("\n")
        return byName.values.toList()
    }

    // ---------------- v2.65 — URL casing fallback + playlist merge ----------------

    /** sflex panel directory casing: origin par sirf ye canonical paths 200 dete hain
     *  (live-tested 2026-12-28). CF cache kabhi galat casing ko bhi chhupa leta hai,
     *  isliye dono taraf ka swap variant fallback me rakhna zaroori hai. */
    private val CASING_SWAP = listOf(
        "SFlex-Jio" to "Sflex-Jio", "Sflex-Jio" to "SFlex-Jio",
        "SFlex-Vzy" to "Sflex-Vzy", "Sflex-Vzy" to "SFlex-Vzy",
    )

    /** Primary URL + casing-swapped variants (jo match karein) — fetchStatic har source
     *  parallel try karta hai, jo parsed non-empty de wahi channels me aayega. */
    private fun urlVariants(url: String): List<String> {
        val out = LinkedHashSet<String>()
        out.add(url)
        for ((a, b) in CASING_SWAP) if (a in url) out.add(url.replace(a, b))
        return out.toList()
    }

    // ---------------- TG bot commands (getUpdates polling) ----------------

    /** IPTV screen khulte hi: bot ke naye /iptv commands uthao. true = kuch add/del hua. */
    fun pull(ctx: Context): Boolean {
        val tok = Secrets.botToken()
        if (tok.isEmpty()) return false
        return try {
            val off = App.inst.prefs.iptvUpdOffset
            if (off == 0L) return skipBacklog(ctx, tok)   // purana history skip, fresh 24h chalega
            val resp = JSONObject(getText("https://api.telegram.org/bot$tok/getUpdates?timeout=2&offset=$off", 9_000))
            var maxId = off - 1
            var changed = false
            val arr = resp.optJSONArray("result") ?: JSONArray()
            for (k in 0 until arr.length()) {
                val o = arr.optJSONObject(k) ?: continue
                maxId = maxOf(maxId, o.optLong("update_id", maxId))
                val msg = o.optJSONObject("message") ?: continue
                val chat = msg.optJSONObject("chat")?.optLong("id") ?: continue
                val fromId = msg.optJSONObject("from")?.optLong("id") ?: chat
                val admin = BuildConfig.TG_ADMIN_ID.toLongOrNull()
                val grp = BuildConfig.TG_CHAT_ID.toLongOrNull()
                // sirf admin (user khud) ya app ka apna chat — doosre logon ke commands nahi
                if (admin != null && fromId != admin && chat != admin && chat != grp) continue
                val text = msg.optString("text").trim()
                if (!text.startsWith("/iptv", true)) continue
                send(chat, handle(ctx, text))
                changed = true
            }
            if (maxId >= off) App.inst.prefs.iptvUpdOffset = maxId + 1
            changed
        } catch (_: Throwable) { false }
    }

    /** Pehli baar: purana backlog (24h se purane) execute NA karo — offset unke aage badha do. */
    private fun skipBacklog(ctx: Context, tok: String): Boolean {
        var changed = false
        try {
            val resp = JSONObject(getText("https://api.telegram.org/bot$tok/getUpdates?timeout=0", 9_000))
            val arr = resp.optJSONArray("result") ?: return false
            var maxId = 0L
            val cutoff = System.currentTimeMillis() / 1000 - 86_400
            for (k in 0 until arr.length()) {
                val o = arr.optJSONObject(k) ?: continue
                maxId = maxOf(maxId, o.optLong("update_id", 0))
                val msg = o.optJSONObject("message") ?: continue
                if (msg.optLong("date", 0) < cutoff) continue
                val chat = msg.optJSONObject("chat")?.optLong("id") ?: continue
                val text = msg.optString("text").trim()
                if (text.startsWith("/iptv", true)) { send(chat, handle(ctx, text)); changed = true }
            }
            if (maxId > 0) App.inst.prefs.iptvUpdOffset = maxId + 1
        } catch (_: Throwable) {}
        return changed
    }

    /** "/iptv ..." command YA add-dialog ka raw input — return = confirm/report message. */
    fun handle(ctx: Context, raw: String): String {
        val t = raw.trim().removePrefix("/iptv").removePrefix("/IPTV").trim()
        val parts = t.split(Regex("\\s+"))
        val cmd = parts.getOrNull(0)?.lowercase() ?: ""
        val rest = parts.drop(1)
        val cur = lists(ctx).toMutableList()
        return try {
            when {
                cmd == "add" && rest.isNotEmpty() -> {
                    // v2.61 — scheme missing ho to http:// lagao (warna lists() me silent-drop)
                    val url = normUrl(rest[0])
                    val name = if (rest.size > 1) rest.drop(1).joinToString(" ") else suggestName(url)
                    addPl(ctx, cur, Pls(name, url, ""))
                    "✅ Playlist add: $name (${cur.size} playlists) — IPTV screen dobara kholo."
                }
                cmd == "xtream" && rest.size >= 3 -> {
                    var host = rest[0]
                    if (!host.startsWith("http")) host = "http://$host"
                    val base = host.trimEnd('/')
                    val u = rest[1]; val p = rest[2]
                    val name = if (rest.size > 3) rest.drop(3).joinToString(" ") else suggestName(base)
                    addPl(ctx, cur, Pls(name,
                        "$base/get.php?username=$u&password=$p&type=m3u_plus&output=ts",
                        "$base/xmltv.php?username=$u&password=$p"))
                    "✅ Xtream add: $name — m3u + EPG (xmltv) dono set."
                }
                cmd == "epg" && rest.isNotEmpty() -> {
                    if (cur.isEmpty()) "❌ Pehle playlist add karo (/iptv add)."
                    else {
                        // naam diya to usi playlist pe, warna LAST added pe
                        val idx = if (rest.size >= 2)
                            cur.indexOfFirst { it.name.equals(rest.last(), true) }.takeIf { it >= 0 } ?: cur.size - 1
                        else cur.size - 1
                        val pl = cur[idx]
                        cur[idx] = Pls(pl.name, pl.url, normUrl(rest[0]))
                        save(ctx, cur)
                        "✅ EPG set: ${pl.name} — IPTV screen dobara kholo."
                    }
                }
                cmd == "del" && rest.isNotEmpty() -> {
                    val q = rest.joinToString(" ")
                    val idx = q.toIntOrNull()?.let { n -> if (n in 1..cur.size) n - 1 else -1 }
                        ?: cur.indexOfFirst { it.name.equals(q, true) }
                    if (idx >= 0) {
                        val nm = cur[idx].name; cur.removeAt(idx); save(ctx, cur)
                        "✅ Deleted: $nm (${cur.size} bache)"
                    } else "❌ Playlist nahi mili: $q — /iptv list se naam/number dekho"
                }
                cmd == "clear" -> { save(ctx, emptyList()); "✅ Sab playlists removed." }
                cmd == "list" -> {
                    if (cur.isEmpty()) "IPTV me koi playlist nahi.\n\nAdd: /iptv add <m3u-url>\nXtream: /iptv xtream <host> <user> <pass>\nEPG: /iptv epg <xmltv-url>"
                    else cur.mapIndexed { i, p -> "${i + 1}. ${p.name}" + if (p.epg.isNotEmpty()) "  (epg ✓)" else "" }
                        .joinToString("\n")
                }
                else -> {
                    // bina /iptv ke: add-dialog se bare URL ya "host user pass" bhi aata hai
                    if (t.startsWith("http")) handle(ctx, "/iptv add $t")
                    else if (parts.size >= 3) handle(ctx, "/iptv xtream $t")
                    "IPTV (TiviMate-style) commands:\n/iptv add <m3u-url> [naam]\n/iptv xtream <host> <user> <pass> [naam]\n/iptv epg <xmltv-url>\n/iptv del <naam|number>\n/iptv list\n/iptv clear"
                }
            }
        } catch (e: Throwable) { "❌ Command fail: ${e.message ?: "error"}" }
    }

    private fun addPl(ctx: Context, cur: MutableList<Pls>, pl: Pls) {
        var nm = pl.name
        var i = 2
        while (cur.any { it.name.equals(nm, true) }) { nm = "${pl.name} $i"; i++ }
        cur.add(Pls(nm, pl.url, pl.epg))
        save(ctx, cur)
    }

    private fun suggestName(url: String) =
        Regex("://([^/:]+)").find(url)?.groupValues?.get(1)?.take(24) ?: "Playlist"

    /** "host/get.m3u" → "http://host/get.m3u" — bina scheme ke playlists() me silent-drop hota tha. */
    private fun normUrl(u: String) = u.trim().let { if (it.startsWith("http", true)) it else "http://$it" }

    // ---------------- EPG (XMLTV) — card pe "ab chal raha" ----------------

    private val epgLock = Any()
    private var epg = HashMap<String, MutableList<IptvProg>>()   // key = normKey(tvg-id|channel)
    private var epgTs = 0L
    /** v2.90 — EPG fetch fail hone ki wajah (UI me "load ho raha hai" hamesha na dikhe). */
    @Volatile var epgErr: String = ""
        private set
    @Volatile private var lastReported = ""
    private val main = Handler(Looper.getMainLooper())

    /** EPG aane ke baad cards refresh karna — LiveTvActivity set karta hai. */
    var onEpg: (() -> Unit)? = null

    /** Stale/empty ho to background me XMLTV fetch+parse (channels ke tvg-id/naam hi rakhta hai). */
    fun epgEnsure(ctx: Context, channels: List<Channel>, force: Boolean = false) {
        val urls = lists(ctx).mapNotNull { it.epg.takeIf { e -> e.isNotEmpty() } }
        if (urls.isEmpty()) return
        if (!force && System.currentTimeMillis() - epgTs < EPG_TTL && epg.isNotEmpty()) return
        val want = HashSet<String>()
        for (ch in channels) {
            if (ch.id.isNotEmpty()) want.add(normKey(ch.id))
            want.add(normKey(ch.name))
        }
        if (want.isEmpty()) return
        App.inst.io.launch {
            // v2.89 — SPEED: har EPG url APNA thread (parallel) + parse ke DORAAN partial UI
            // updates (2s throttle) — bade epg.xml.gz me poora parse khatam hone ka intezaar
            // na ho, programs screen par dheere-dheere bharne lagte hain. App.start par bhi prefetch.
            val pool = java.util.concurrent.Executors.newFixedThreadPool(minOf(4, urls.size).coerceAtLeast(1))
            for (u in urls) pool.execute {
                val m = HashMap<String, MutableList<IptvProg>>()
                var lastUi = 0L
                var got = false
                val tried = StringBuilder()
                // v2.90 — FALLBACK: sflex.fun (M3U header ka proxy) fail ho to seedha Jio origin
                val candidates = if (u.contains("sflex.fun"))
                    listOf(u, u.replace("sflex.fun/", ""))
                else listOf(u)
                for (cand in candidates) {
                    if (got) break
                    val st = try { epgStream(cand) } catch (t: Throwable) {
                        tried.append(cand.substringAfter("//").substringBefore('/').take(22)
                            + ": " + (t.message ?: t.javaClass.simpleName) + "; ")
                        null
                    }
                    if (st == null) continue
                    parseEpg(st, want, m) { partial ->
                        val now = System.currentTimeMillis()
                        if (now - lastUi >= 2000) {
                            lastUi = now
                            synchronized(epgLock) { for ((k, v) in partial) epg[k] = v.toMutableList() }
                            main.post { onEpg?.invoke() }
                        }
                    }
                    try { st.close() } catch (_: Throwable) {}
                    got = true
                }
                if (got) {
                    synchronized(epgLock) { for ((k, v) in m) epg[k] = v.toMutableList() }
                    epgErr = ""
                    main.post { onEpg?.invoke() }
                } else {
                    epgErr = ("EPG load fail - " + tried.toString()).take(180)
                    // v2.94 — DEDUPE: same device par same error ek baar hi bot jaye
                    // (in-process lastReported + prefs me persisted — restart par bhi na duhrae)
                    if (epgErr != lastReported && epgErr != App.inst.prefs.epgErrReported) {
                        lastReported = epgErr
                        App.inst.prefs.epgErrReported = epgErr
                        try { Report.send("iptv_epg", "IPTV EPG load fail", epgErr) } catch (_: Throwable) {}
                    }
                    main.post { onEpg?.invoke() }
                }
            }
            pool.shutdown()
            synchronized(epgLock) { epgTs = System.currentTimeMillis() }
            main.post { onEpg?.invoke() }
        }
    }

    /** Card ka category line: group + "ab chal raha" (EPG mile to). TV channels untouched. */
    fun cardCat(ch: Channel): String {
        if (ch.tag.isEmpty()) return ch.category
        val p = now(ch) ?: return ch.category
        return "${ch.category}  •  $p"
    }

    // v2.60 — TiviMate EPG guide ke liye public accessors

    /** EPG data loaded hai? (kisi playlist ka xmltv set + fetch ho chuka) */
    fun hasEpg(): Boolean = synchronized(epgLock) { epg.isNotEmpty() }

    // v2.94 — JIO EPG (user ka dusra app ISI ka use karta hai — libapp.so se nikala):
    //   https://jiotv.data.cdn.jio.com/apis/v1.3/getepg/get?channel_id=<jio-id>&offset=0&langId=1
    // Live TV ke worker servers khud EPG nahi bhejte, isliye yahan se channel-id par fetch
    // hota hai (on-demand, per session) aur shared EPG store me store hota hai — Live TV
    // tmPanel + IPTV (naam-match) dono me dikh jata hai. Fail = chup (kuch na dikhe).
    private val jioEpgFetched = HashSet<String>()
    @Volatile private var jioErrReported = false
    private const val JIO_EPG_URL = "https://jiotv.data.cdn.jio.com/apis/v1.3/getepg/get?channel_id="
    /** v2.95 — PlusTV APK ke dex strings se nikala x-api-key (getepg isi key se 200 hota hai —
     *  bina key ke 401 XHTML error page aata tha, user ki report). */
    private const val JIO_EPG_API_KEY = "l7xx75e822925f184370b2e25170c5d5820a"

    /** Live TV channel ka Jio EPG on-demand fetch (jio numeric id wale channels par). */
    fun jioEpgFor(ch: Channel, onDone: (() -> Unit)? = null) {
        val id = ch.id.trim()
        if (id.isEmpty() || !id.all { it.isDigit() } || jioEpgFetched.contains(id)) return
        jioEpgFetched.add(id)
        App.inst.io.launch {
            try {
                // v2.95 — PlusTV jaisa: x-api-key header + jio query params (401 isi wajah se tha)
                val url = JIO_EPG_URL + id + "&offset=0&langId=1&os=android&devicetype=phone&usertype=tvYR7NSNn7rymo3F"
                val body = IptvNet.getTextOk(url, IptvNet.JIO_UA, 20_000,
                    mapOf("x-api-key" to JIO_EPG_API_KEY, "Accept" to "application/json"))
                val arr = JSONObject(body).optJSONArray("epg")
                val list = mutableListOf<IptvProg>()
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val st = jioTime(o.optString("start_time"))
                        val en = jioTime(o.optString("end_time"))
                        val t = o.optString("series_title").ifEmpty { o.optString("programme_desc") }
                            .ifEmpty { o.optString("episode_title") }.trim()
                        if (st > 0 && en > st && t.isNotEmpty() && list.size < 200) list.add(IptvProg(st, en, t))
                    }
                }
                if (list.isNotEmpty()) {
                    synchronized(epgLock) {
                        epg[normKey(ch.id)] = list
                        epg[normKey(ch.name)] = list.toMutableList()
                    }
                    main.post { onEpg?.invoke() }
                } else if (!jioErrReported) {
                    jioErrReported = true
                    try { Report.send("jio_epg", "Jio EPG khali mila", "channel_id=$id — HTTP ok par epg array khali") } catch (_: Throwable) {}
                }
            } catch (t: Throwable) {
                if (!jioErrReported) {
                    jioErrReported = true
                    try { Report.send("jio_epg", "Jio EPG fetch fail", (t.message ?: t.javaClass.simpleName).take(140)) } catch (_: Throwable) {}
                }
            }
            onDone?.invoke()
        }
    }

    /** Jio EPG time parse — "2024-01-01T10:00:00[+05:30]" / "20240101100000" / epoch, sab IST. */
    private fun jioTime(s0: String): Long {
        val s = s0.trim()
        if (s.isEmpty()) return 0
        if (s.all { it.isDigit() }) {
            if (s.length >= 14) {
                val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"), Locale.US)
                cal.clear()
                cal.set(s.substring(0, 4).toInt(), s.substring(4, 6).toInt() - 1, s.substring(6, 8).toInt(),
                    s.substring(8, 10).toInt(), s.substring(10, 12).toInt(), s.substring(12, 14).toInt())
                return cal.timeInMillis
            }
            return s.toLongOrNull() ?: 0
        }
        val m = Regex("(\\d{4})-(\\d{2})-(\\d{2})[T ](\\d{2}):(\\d{2}):(\\d{2})").find(s) ?: return 0
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"), Locale.US)
        cal.clear()
        cal.set(m.groupValues[1].toInt(), m.groupValues[2].toInt() - 1, m.groupValues[3].toInt(),
            m.groupValues[4].toInt(), m.groupValues[5].toInt(), m.groupValues[6].toInt())
        return cal.timeInMillis
    }

    /** Channel ke programmes (sorted). */
    fun programs(ch: Channel): List<IptvProg> {
        val key = if (ch.id.isNotEmpty()) normKey(ch.id) else ""
        val l = synchronized(epgLock) {
            (if (key.isNotEmpty()) epg[key] else null) ?: epg[normKey(ch.name)]
        } ?: return emptyList()
        return synchronized(l) { l.toList() }
    }

    fun programAt(ch: Channel, t: Long): IptvProg? = programs(ch).firstOrNull { it.st <= t && t < it.en }

    fun programNext(ch: Channel, t: Long): IptvProg? = programs(ch).firstOrNull { it.st >= t }

    private fun now(ch: Channel): String? {
        val key = if (ch.id.isNotEmpty()) normKey(ch.id) else ""
        val l = synchronized(epgLock) {
            (if (key.isNotEmpty()) epg[key] else null) ?: epg[normKey(ch.name)]
        } ?: return null
        val n = System.currentTimeMillis()
        val cur = l.firstOrNull { it.st <= n && n < it.en } ?: return null
        val nx = l.firstOrNull { it.st >= cur.en }?.t
        return "${hm(cur.st)} ${cur.t.take(44)}" + (nx?.let { "  ▸ ${it.take(26)}" } ?: "")
    }

    private fun parseEpg(raw: java.io.InputStream, want: Set<String>, out: HashMap<String, MutableList<IptvProg>>,
                         onPartial: ((Map<String, MutableList<IptvProg>>) -> Unit)? = null) {
        try {
            val xp = XmlPullParserFactory.newInstance().newPullParser()
            // v2.83 — stream parse: bade .xml.gz par bhi OOM nahi (poora text memory me nahi)
            xp.setInput(java.io.BufferedInputStream(raw, 64 * 1024), null)
            var ev = xp.eventType
            var key = ""; var st = 0L; var en = 0L; var sb: StringBuilder? = null; var inT = false
            var scanned = 0   // v2.89 — partial-update counter
            // v2.91 — XMLTV <channel> display-name -> HAMARA channel key (iptv-org jaise
            // sources ke ids hamare tvg-id se match nahi hote; display-name se map hota hai)
            val id2want = HashMap<String, String>()
            var curXid = ""
            var dn: StringBuilder? = null
            while (ev != XmlPullParser.END_DOCUMENT) {
                when (ev) {
                    XmlPullParser.START_TAG -> when (xp.name) {
                        "channel" -> {
                            curXid = xp.getAttributeValue(null, "id") ?: ""
                            dn = StringBuilder()
                        }
                        "display-name" -> if (curXid.isNotEmpty()) { dn = dn ?: StringBuilder(); dn.append(xp.text).append('\n') }
                        "programme" -> {
                            key = normKey(xp.getAttributeValue(null, "channel") ?: "")
                            st = tvTime(xp.getAttributeValue(null, "start"))
                            en = tvTime(xp.getAttributeValue(null, "stop"))
                            sb = null; inT = false
                            // v2.89 — har 20k programmes par partial UI update (throttle upar hota hai)
                            scanned++
                            if (onPartial != null && scanned % 20000 == 0) onPartial(out)
                        }
                        "title" -> if (st > 0 && key.isNotEmpty()) { inT = true; sb = StringBuilder() }
                    }
                    XmlPullParser.TEXT -> if (inT) sb?.append(xp.text)
                    XmlPullParser.END_TAG -> when (xp.name) {
                        "title" -> inT = false
                        "channel" -> {
                            val xid = key0(curXid)
                            dn?.toString()?.trim()?.split('\n')?.forEach { d1 ->
                                val nk = key0(d1)
                                if (xid.isNotEmpty() && nk.isNotEmpty() && want.contains(nk)) id2want[xid] = nk
                            }
                            dn = null; curXid = ""
                        }
                        "programme" -> {
                            val t = sb?.toString()?.trim()
                            val tgt = id2want[key] ?: key.takeIf { want.contains(it) }
                            if (!t.isNullOrEmpty() && en > st && tgt != null) {
                                val l = out.getOrPut(tgt) { mutableListOf() }
                                if (l.size < 200) l.add(IptvProg(st, en, t))
                            }
                            sb = null; inT = false
                        }
                    }
                }
                ev = xp.next()
            }
            for (l in out.values) l.sortBy { it.st }
        } catch (_: Throwable) {}
    }

    private fun key0(s: String) = normKey(s)

    /** "20261226150000 +0530" -> epoch ms (timezone offset GMT se minus — UTC nikalna). */
    private fun tvTime(s0: String?): Long {
        val s = s0?.trim() ?: return 0
        val m = Regex("^(\\d{4})(\\d{2})(\\d{2})(\\d{2})?(\\d{2})?(\\d{2})?\\s*([+-]\\d{4})?").find(s) ?: return 0
        val y = m.groupValues[1].toInt(); val mo = m.groupValues[2].toInt(); val d = m.groupValues[3].toInt()
        val hh = m.groupValues[4].takeIf { it.isNotEmpty() }?.toInt() ?: 0
        val mm = m.groupValues[5].takeIf { it.isNotEmpty() }?.toInt() ?: 0
        val ss = m.groupValues[6].takeIf { it.isNotEmpty() }?.toInt() ?: 0
        val cal = Calendar.getInstance(TimeZone.getTimeZone("GMT"), Locale.US)
        cal.clear(); cal.set(y, mo - 1, d, hh, mm, ss)
        val tz = m.groupValues[7]
        if (tz.isEmpty()) return cal.timeInMillis
        val off = (tz.substring(1, 3).toInt() * 3600 + tz.substring(3, 5).toInt() * 60) * 1000L
        return cal.timeInMillis - (if (tz[0] == '-') -off else off)
    }

    /** "19:30" style time (player meta bhi use karta hai — v2.60). */
    fun fmtHM(t: Long) = SimpleDateFormat("HH:mm", Locale.US).format(Date(t))

    private fun hm(t: Long) = fmtHM(t)

    private fun normKey(s: String) = s.lowercase().trim().replace(Regex("[^a-z0-9]"), "")

    // ---------------- TG send + http ----------------

    private fun send(chat: Long, text: String) {
        try {
            val tok = Secrets.botToken(); if (tok.isEmpty()) return
            val c = URL("https://api.telegram.org/bot$tok/sendMessage").openConnection() as HttpURLConnection
            c.requestMethod = "POST"; c.doOutput = true
            val body = "chat_id=$chat&text=" + java.net.URLEncoder.encode(text, "UTF-8")
            c.outputStream.use { it.write(body.toByteArray()) }
            c.responseCode; c.disconnect()
        } catch (_: Throwable) {}
    }

    /** v2.83 — EPG STREAM: .gz (sflex x-tvg-url = epg.xml.gz) auto-gunzip, warna raw stream.
     *  Poora body memory me nahi aata — parseEpg stream se khelta hai (OOM-safe). */
    private fun epgStream(u: String): java.io.InputStream {
        val resp = IptvNet.getStreamOk(u, IptvNet.IPTV_UAS[0], 60_000)
        val body = resp.body?.byteStream()
        if (body == null) { try { resp.close() } catch (_: Throwable) {}; throw java.io.IOException("empty body") }
        val pb = java.io.PushbackInputStream(body, 2)
        val h = ByteArray(2); val n = pb.read(h)
        if (n == 2 && h[0] == 0x1F.toByte() && h[1] == 0x8B.toByte()) {
            pb.unread(h)
            return try { java.util.zip.GZIPInputStream(pb) } catch (e: Throwable) { try { pb.close() } catch (_: Throwable) {}; throw e }   // close -> body -> resp release
        }
        if (n > 0) pb.unread(h, 0, n)
        return pb
    }

    /** v2.71 — EPG/Telegram fetch bhi TiviMate transport (OkHttp) se — panels ka xmltv.php
     *  bhi HttpURLConnection TLS-fingerprint reject kar sakta hai. */
    private fun getText(url: String, timeoutMs: Int): String =
        IptvNet.getTextOk(url, IptvNet.IPTV_UAS[0], timeoutMs)

    /** Fetch error ka user-readable reason (lastNote pe dikhta hai). */
    private fun why(e: Throwable): String = when (e) {
        is java.net.UnknownHostException -> "DNS fail — domain resolve nahi hua (server dead ya ISP/DNS block)"
        is java.net.SocketTimeoutException -> "timeout — server slow ya unreachable"
        else -> (e.message ?: e.javaClass.simpleName).take(90)
    }
}
