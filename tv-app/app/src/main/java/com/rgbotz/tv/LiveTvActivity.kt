package com.rgbotz.tv

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.LruCache
import android.view.Gravity
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** One live channel, exactly the data the JioStar+ app feeds its player. */
class Channel(
    val id: String,
    val name: String,
    val logo: String,
    val category: String,
    val url: String,
    val backup: String,
    val headers: Map<String, String>,
    val license: String,
    val licenseHeaders: Map<String, String> = emptyMap(),
    val mime: String = "",
)

/** Ek live TV server: apni channel-list sources (JSON ya M3U — fetch khud pehchan leta hai). */
class LServer(val name: String, val sources: List<String>)

/**
 * Live channel sources. 5 servers hain:
 *  - TV tile (server 0..3, chip-switch): JioStar, +PlusTV, InPlex+, JioTV+
 *  - IPTV tile (server 4, alag screen, switcher nahi): sflex 4 playlists + iptv-org 12 India lists
 *
 * Sources asli apps se nikale gaye hain (APKs ke andar ke config URLs):
 *  - ZioSTAR APK: lemajekaat1.streamxlive.workers.dev (naya worker; purana lemajekaat 404 dead) + npoint
 *  - +PlusTV APK: npoint 9db02feba76eb297fc65
 *  - inPlex APK: npoint 6dd4e6633c5c07b76d47
 *  - JioTV+ Flutter APK (Google Drive): npoint config → rctv-data repo ka jiotv.json (864 ch, clearkey)
 *  - IPTV: sflex.fun ke 4 M3U (JioTv+, Airtel Digital har-2h-update, Vzy widevine, StarShare)
 *    + Stream vibe app ke 2 packs (India All Languages Mega Pack = countries/in + 11 language lists,
 *    Hindi Live TV & Entertainment = hin). v2.37 se theme lists (sports/kids/animation/movies) hati —
 *    1917 foreign channels; ab indiaOnly() filter har iptv-org list pe sirf .in (tvg-id) rakhta hai.
 *    v2.38 se StarShare pe bhi groupIndiaOnly() — 15031 ch ke 162 groups me se sirf 39 India groups
 *    (INDIA|*, HINDI|*, regional langs, SPORTS|INDIA) + foreign name-prefix guard ("BD:", "UK:").
 *    v2.39 me lag fix: filter regexes loop ke bahar precompile (pehle har EXTINF line pe naya
 *    Pattern ban raha tha — StarShare ke 15k lines pe 15k compiles = IPTV load atakna), aur
 *    StringBuilder churn hataya (ab sirf kept entries me string concat).
 * List merge + dedupe by name (best entry wins: HLS/MPD over bare, extras over bare URLs).
 */
object Channels {
    const val UA = "Mozilla/5.0 (Linux; Android 9; Mi TV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
    const val IPTV_SERVER = 4          // SERVERS index — IPTV tile isi ko seedha kholta hai
    const val TV_SERVER_LAST = 3       // TV section ka last index (0..3); IPTV alag section hai
    private const val CACHE_V = 2      // cache schema — badne par purane (dead-URL) caches skip

    val SERVERS = listOf(
        LServer("JioStar", listOf(
            "https://lemajekaat1.streamxlive.workers.dev/",
            "https://api.npoint.io/5122554ee81206923fa7",
        )),
        LServer("+PlusTV", listOf("https://api.npoint.io/9db02feba76eb297fc65")),
        LServer("InPlex+", listOf("https://api.npoint.io/6dd4e6633c5c07b76d47")),
        LServer("JioTV+", listOf("https://raw.githubusercontent.com/ptanibc/rctv-data/main/jiotv.json")),
        LServer("IPTV", listOf(
            // sflex 4 playlists
            "https://sflex.fun/Sflex-Jio/ZioTvPlus.php",
            "https://sflex.fun/Artl-Digital/playlist.php",
            "https://sflex.fun/SFlex-Vzy/playlist.php",
            "https://sflex.fun/SFlex-StarShare/playlist.php",
            // Stream vibe app ke 2 packs (v2.36) — v2.37 se sirf India channels (tvg-id country filter):
            // 1) India All Languages Mega Pack — countries/in + 11 Indian languages
            // 2) Hindi Live TV & Entertainment — languages/hin (Mega ke andar bhi — ek hi fetch)
            "https://iptv-org.github.io/iptv/countries/in.m3u",
            "https://iptv-org.github.io/iptv/languages/hin.m3u",
            "https://iptv-org.github.io/iptv/languages/ben.m3u",
            "https://iptv-org.github.io/iptv/languages/guj.m3u",
            "https://iptv-org.github.io/iptv/languages/kan.m3u",
            "https://iptv-org.github.io/iptv/languages/mal.m3u",
            "https://iptv-org.github.io/iptv/languages/mar.m3u",
            "https://iptv-org.github.io/iptv/languages/nep.m3u",
            "https://iptv-org.github.io/iptv/languages/pan.m3u",
            "https://iptv-org.github.io/iptv/languages/tam.m3u",
            "https://iptv-org.github.io/iptv/languages/tel.m3u",
            "https://iptv-org.github.io/iptv/languages/urd.m3u",
        )),
    )

    // Sources parallel download hote hain (IPTV me 16 lists hain — serial me pehli load lambi hoti)
    private val fetchPool = Executors.newFixedThreadPool(6)

    // Regex sirf EK BAAR compile hote hain. v2.38 me ye loop ke andar ban rahe the — StarShare ke
    // 15031 EXTINF lines pe 15031 Pattern compiles = IPTV load ka lag (v2.39 me fix).
    private val RG_GROUP = Regex("group-title=\"([^\"]*)\"")
    private val RG_TVGID = Regex("tvg-id=\"([^\"]*)\"")

    // iptv-org lists me sirf India ke channels rakho (v2.37 — user request: dusri countries ke
    // channels hatao). Country tvg-id ke andar chhupa hai: tvg-id="7News.pk@SD" -> "pk".
    // Har entry me tvg-id hota hai (verify: 0 no-id), isliye bina-id wala bhi drop — nahi milte.
    private fun indiaOnly(text: String): String {
        val out = StringBuilder("#EXTM3U\n")
        var entry: String? = null          // null = abhi koi kept-entry open nahi
        for (ln in text.lines()) {
            val t = ln.trim()
            if (t.startsWith("#EXTINF")) {
                val id = RG_TVGID.find(t)?.groupValues?.get(1) ?: ""
                entry = if (id.substringBefore('@').substringAfterLast('.', "").lowercase() == "in") t else null
            } else if (t.startsWith("#")) {
                entry?.let { entry = "$it\n$t" }
            } else if (t.isNotEmpty()) {
                entry?.let { out.append(it).append('\n').append(t).append('\n') }
                entry = null
            }
        }
        return out.toString()
    }

    // StarShare (sflex) ka India group allow-list (v2.38 — "india ke alawa sab country hatao").
    // 15031 channels / 162 groups me se sirf 39 India groups (INDIA|*, HINDI|*, regional langs,
    // SPORTS | INDIA) — baaki USA/CANADA/AUSTRALIA/EUROPE/AFRICA/MIDDLE-EAST/PAKISTAN/foreign
    // sports (ESPN+/TSN+/beIN/VICTORY+ bhi US hai) drop.
    private val INDIA_GROUPS = setOf(
        "ASSAMESE | TV", "BENGALI | MOVIES 24/7", "BENGALI | TV", "BIGG BOSS 24X7", "BHOJPURI | TV",
        "GUJARATI | TV", "HINDI | AMAZON MOVIES 24/7", "HINDI | MOVIES & ACTORS 24/7",
        "HINDI | MOVIES 24/7", "HINDI | NETFLIX MOVIES 24/7", "HINDI | SINGERS 24/7",
        "HINDI | WEB SERIES 24/7", "INDIA | ACTIVE", "INDIA | DOCUMENTARY", "INDIA | ENGLISH MOVIES",
        "INDIA | ENTERTAINMENT", "INDIA | HINDI MOVIES", "INDIA | KIDS", "INDIA | MUSIC",
        "INDIA | NEWS", "INDIA | SD", "KANNADA | MOVIES 24/7", "KANNADA | TV",
        "MALAYALAM | ENTERTAINMENT", "MALAYALAM | MOVIES", "MALAYALAM | NEWS", "MALAYALAM | SONGS",
        "MARATHI | TV", "ODIA | TV", "PUNJABI | MOVIES 24/7", "PUNJABI | SINGERS 24/7",
        "PUNJABI | TV", "SPORTS | INDIA", "TAMIL | ENTERTAINMENT", "TAMIL | MOVIES",
        "TAMIL | NEWS", "TAMIL | TV", "TELUGU | MOVIES 24/7", "TELUGU | TV",
    )

    // Kept group ke andar bhi strays hote hain ("BD: BIGG BOSS BANGLA", "USA: NICK JR",
    // "PB | PTC PUNJABI | UK", "GURUSIKH SABHA CANADA LIVE") — naam jisme foreign country-word
    // shuru ya suffix me ho wo drop. Word-boundary lookarounds hain, isliye "DUKHNIVARAN",
    // "MUKESH", "SUKHWINDER", "UTSAV PLUS" jaise substrings wale Indian naam safe rehte hain.
    private val NAME_START_FOREIGN = Regex(
        "^(bd|pk|uk|us|usa|ca|canada|au|nz|pt|sg|np|lk|il|ir|iq)(?![a-z])",
        RegexOption.IGNORE_CASE
    )
    private val NAME_CONTAIN_FOREIGN = Regex(
        "(?<![a-z])(usa|uk|canada|australia|new zealand)(?![a-z])",
        RegexOption.IGNORE_CASE
    )

    private fun groupIndiaOnly(text: String): String {
        val out = StringBuilder("#EXTM3U\n")
        var entry: String? = null          // null = abhi koi kept-entry open nahi
        for (ln in text.lines()) {
            val t = ln.trim()
            if (t.startsWith("#EXTINF")) {
                val group = (RG_GROUP.find(t)?.groupValues?.get(1) ?: "").trim()
                // Naam ka foreign-guard sirf India-group entries pe chalta hai (short-circuit —
                // 1377 naam pe, poori 15k list pe nahi)
                val name = t.substringAfterLast(',').trim()
                entry = if (group in INDIA_GROUPS &&
                    !NAME_START_FOREIGN.containsMatchIn(name) &&
                    !NAME_CONTAIN_FOREIGN.containsMatchIn(name)
                ) t else null
            } else if (t.startsWith("#")) {
                entry?.let { entry = "$it\n$t" }
            } else if (t.isNotEmpty()) {
                entry?.let { out.append(it).append('\n').append(t).append('\n') }
                entry = null
            }
        }
        return out.toString()
    }

    fun fetch(server: LServer): List<Channel> {
        val futures = server.sources.map { s ->
            fetchPool.submit(Callable<List<Channel>> {
                try {
                    val c = URL(s).openConnection() as HttpURLConnection
                    c.connectTimeout = 12_000; c.readTimeout = 12_000
                    c.setRequestProperty("User-Agent", UA)
                    val text = c.inputStream.use { it.readBytes().toString(Charsets.UTF_8) }
                    // M3U pehchano (sflex + iptv-org), warna JSON (npoint / workers / jiotv.json)
                    if (text.contains("#EXTM3U") || text.contains("#EXTINF")) {
                        // India-only filters: iptv-org = tvg-id country, StarShare = group allow-list
                        // (Artl/Vzy apne aap Indian hain — filter ki zarurat nahi)
                        val filtered = when {
                            s.contains("iptv-org.github.io") -> indiaOnly(text)
                            s.contains("SFlex-StarShare") -> groupIndiaOnly(text)
                            else -> text
                        }
                        parseM3U(filtered)
                    } else parse(text).mapNotNull { map(it) }
                } catch (_: Throwable) { emptyList<Channel>() }
            })
        }
        val raw = ArrayList<Channel>()
        for (f in futures) try { raw.addAll(f.get(25, TimeUnit.SECONDS)) } catch (_: Throwable) {}
        val byName = LinkedHashMap<String, Channel>()
        for (ch in raw.sortedByDescending { score(it) }) byName.putIfAbsent(ch.name.lowercase().trim(), ch)
        return byName.values.toList()
    }

    private fun parse(text: String): List<JSONObject> {
        val t = text.trim()
        return try {
            if (t.startsWith("[")) {
                val a = JSONArray(t)
                List(a.length()) { a.optJSONObject(it) }.filterNotNull()
            } else {
                val o = JSONObject(t)
                val arr = o.optJSONArray("channels") ?: o.optJSONArray("data") ?: return emptyList()
                List(arr.length()) { arr.optJSONObject(it) }.filterNotNull()
            }
        } catch (_: Throwable) { emptyList() }
    }

    private fun map(o: JSONObject): Channel? {
        val name = o.optString("name").ifEmpty { o.optString("channel_name") }.trim()
        if (name.isEmpty() || name.equals("null", true)) return null
        var raw = listOf("mpd_url", "m3u8_url", "url", "channel_url", "link", "stream_url")
            .firstOrNull { f -> o.optString(f).let { v -> v.isNotEmpty() && v != "null" } }?.let { o.getString(it) } ?: ""
        if (raw.isEmpty()) return null
        val headers = HashMap<String, String>()
        if (raw.contains('|')) { // pipe style: url|Cookie=...|User-Agent=...
            val parts = raw.split('|')
            raw = parts[0].trim()
            for (p in parts.drop(1)) { val i = p.indexOf('='); if (i > 0) headers[p.substring(0, i).trim().lowercase()] = p.substring(i + 1).trim() }
        }
        val cookie = o.optString("cookie").takeIf { it.isNotEmpty() && it != "null" }
            ?: o.optJSONObject("headers")?.let { hd -> hd.optString("cookie").ifEmpty { hd.optString("Cookie") }.takeIf { it.isNotEmpty() && it != "null" } }
        cookie?.let { headers["Cookie"] = it }
        // top-level referer/origin + headers object ke SAARE fields (403 bahut baar missing Referer/Origin se hota hai)
        for (f in listOf("referer", "referrer")) o.optString(f).takeIf { it.isNotEmpty() && it != "null" }?.let { headers["Referer"] = it }
        o.optString("origin").takeIf { it.isNotEmpty() && it != "null" }?.let { headers["Origin"] = it }
        o.optJSONObject("headers")?.let { hd ->
            for (k in hd.keys()) hd.optString(k).takeIf { it.isNotEmpty() && it != "null" }?.let { v -> headers[k.trim().lowercase()] = v }
        }
        val logo = o.optString("logo").takeIf { it.isNotEmpty() && it != "null" }
            ?: o.optString("channel_logo").takeIf { it.isNotEmpty() && it != "null" } ?: ""
        val backup = o.optString("url_backup").takeIf { it.isNotEmpty() && it != "null" } ?: ""
        return Channel(o.optString("id"), name, logo, guessCategory(o, name), raw, backup, headers,
            buildLicense(o), emptyMap(), guessMime(raw))
    }

    private fun buildLicense(o: JSONObject): String {
        val allKeys = o.optString("all_keys").ifEmpty { o.optString("allKeys").ifEmpty { o.optString("allkeys") } }
        if (allKeys.isNotEmpty() && allKeys != "null" && allKeys.contains(':')) return allKeys
        val lu = o.optString("license_url").ifEmpty { o.optString("licenseUrl").ifEmpty { o.optString("drmLicense").ifEmpty { o.optString("drm_license") } } }
        if (lu.isNotEmpty() && lu != "null") return lu
        val kid = o.optString("keyId").ifEmpty { o.optString("kid").ifEmpty { o.optString("key_id") } }
        val key = o.optString("key").ifEmpty { o.optString("KID").ifEmpty { o.optString("drm_key") } }
        if (kid.isNotEmpty() && key.isNotEmpty() && kid != "null" && key != "null") return "$kid:$key"
        // rctv-data jiotv.json schema: license = "kid:key" ya comma-joined pairs (make_jiotv_json.py ka output)
        val lic = o.optString("license")
        if (lic.isNotEmpty() && lic != "null" && lic.contains(':')) return lic
        return ""
    }

    private fun guessMime(url: String): String = when {
        url.contains(".mpd") -> "mpd"
        url.contains(".m3u8") || url.contains(".m3u") -> "hls"
        else -> ""
    }

    // ---------------- M3U (#EXTM3U) parsing — sflex + iptv-org ----------------

    // attr() regexes key se cache — parseM3U har channel pe 3-4 baar bulata hai; pehle har call pe
    // naya Pattern compile hota tha (IPTV load me ~12k compiles). Fetch pool ke 6 threads parallel
    // parse karte hain, isliye ConcurrentHashMap.
    private val ATTR_CACHE = java.util.concurrent.ConcurrentHashMap<String, Regex>()

    private fun attr(s: String, key: String): String =
        ATTR_CACHE.getOrPut(key) { Regex("$key=\"([^\"]*)\"", RegexOption.IGNORE_CASE) }
            .find(s)?.groupValues?.get(1)?.trim() ?: ""

    /** KODIPROP/EXTVLCOPT key → HTTP header name (canonical). Value ke quotes bhi utaar do
     *  (#KODIPROP:http-referrer="http://..." me quotes header ko bigaad dete). */
    private fun hdrPair(k: String, v0: String): Pair<String, String> {
        val v = v0.trim().trim('"', '\'')
        return when (k.lowercase()) {
            "http-user-agent" -> "User-Agent" to v
            "http-referrer", "referrer", "referer" -> "Referer" to v
            "http-origin", "origin" -> "Origin" to v
            else -> k to v
        }
    }

    /**
     * M3U parser: #EXTINF attrs (tvg-id/tvg-logo/group-title), #KODIPROP + #EXTVLCOPT
     * (per-channel headers, widevine license_url|Header=Value, manifest type), URL line
     * with optional pipe headers. Vzy (DRM), StarShare (headers), Airtel/JioTv+ (plain) — sab isi se.
     */
    private fun parseM3U(text: String): List<Channel> {
        val out = ArrayList<Channel>()
        var name = ""; var logo = ""; var group = ""; var cid = ""
        var license = ""; var mime = ""
        val hdr = HashMap<String, String>()
        val licHdr = HashMap<String, String>()

        fun reset() {
            name = ""; logo = ""; group = ""; cid = ""; license = ""; mime = ""
            hdr.clear(); licHdr.clear()
        }
        for (line0 in text.lines()) {
            val line = line0.trim()
            when {
                line.startsWith("#EXTINF") -> {
                    reset()
                    val after = line.substringAfter(':', "")
                    name = after.substringAfterLast(',').trim()
                    if (name.isEmpty()) name = attr(after, "tvg-name")
                    cid = attr(after, "tvg-id")
                    logo = attr(after, "tvg-logo")
                    group = attr(after, "group-title").ifEmpty { "Channels" }
                }
                line.startsWith("#KODIPROP:") || line.startsWith("#EXTVLCOPT:") -> {
                    val kv = line.substringAfter(':')
                    val i = kv.indexOf('=')
                    if (i > 0) {
                        val k = kv.substring(0, i).trim()
                        val v = kv.substring(i + 1).trim()
                        when {
                            k.equals("inputstream.adaptive.license_key", true) -> {
                                // URL|Header=Value (widevine license server) YA seedha kid:key (clearkey)
                                val parts = v.trim().trim('"').split('|')
                                license = parts[0].trim()
                                for (p in parts.drop(1)) {
                                    val e = p.indexOf('=')
                                    if (e > 0) licHdr[p.substring(0, e).trim()] = p.substring(e + 1).trim().trim('"')
                                }
                            }
                            k.equals("inputstream.adaptive.manifest_type", true) ->
                                mime = if (v.equals("mpd", true)) "mpd" else if (v.equals("hls", true)) "hls" else ""
                            else -> hdrPair(k, v).let { (hk, hv) -> if (hv.isNotEmpty()) hdr[hk] = hv }
                        }
                    }
                }
                line.isNotEmpty() && !line.startsWith("#") -> {
                    var url = line
                    val uhdr = HashMap<String, String>(hdr)
                    if (url.contains('|')) { // url|Cookie=...|User-Agent=... style
                        val parts = url.split('|')
                        url = parts[0].trim()
                        for (p in parts.drop(1)) {
                            val e = p.indexOf('=')
                            if (e > 0) hdrPair(p.substring(0, e).trim(), p.substring(e + 1).trim()).let { (hk, hv) -> uhdr[hk] = hv }
                        }
                    }
                    if (url.startsWith("http") && name.isNotEmpty()) {
                        val m = mime.ifEmpty { guessMime(url).ifEmpty { if (license.isNotEmpty()) "mpd" else "" } }
                        out.add(Channel(cid, name, logo, group, url, "", uhdr, license, HashMap<String, String>(licHdr), m))
                    }
                    reset()
                }
            }
        }
        return out
    }

    private val CAT_FIELDS = listOf("group", "category", "cat", "channel_genre", "genre", "type", "language")

    // Category regexes bhi ek baar compile (JSON sources ke channels pe guessCategory chalta hai)
    private val CAT_SPORTS = Regex("\\b(SPORTS?|CRICKET|FOOTBALL|ESPN|STARZPLAY|TENNIS|HOCKEY|KABADDI|TEN\\s?SPORTS?)\\b", RegexOption.IGNORE_CASE)
    private val CAT_NEWS = Regex("\\b(NEWS|AAJ TAK|NDTV|CNN|BBC|REPUBLIC|ABP|INDIA TV|TIMES NOW|NEWS18)\\b", RegexOption.IGNORE_CASE)
    private val CAT_KIDS = Regex("\\b(KIDS?|CARTOON|DISNEY|POGO|NICK|NICKELODEON|CHUTTI|SONY YAY|KUSHI|KOCHU|CHINTU|BABYTV)\\b", RegexOption.IGNORE_CASE)
    private val CAT_MOVIES = Regex("\\b(MOVIES?|CINEMA|MAX|HBO|PICTURES|PIX|MINIPLEX|STAR GOLD|GOLDMINES)\\b", RegexOption.IGNORE_CASE)
    private val CAT_MUSIC = Regex("\\b(MUSIC|MTV|SANGEET|9XM|B4U)\\b", RegexOption.IGNORE_CASE)

    private fun guessCategory(o: JSONObject, name: String): String {
        for (f in CAT_FIELDS) {
            val v = o.optString(f).trim()
            if (v.isNotEmpty() && !v.equals("null", true)) return v
        }
        return when {
            CAT_SPORTS.containsMatchIn(name) -> "Sports"
            CAT_NEWS.containsMatchIn(name) -> "News"
            CAT_KIDS.containsMatchIn(name) -> "Kids"
            CAT_MOVIES.containsMatchIn(name) -> "Movies"
            CAT_MUSIC.containsMatchIn(name) -> "Music"
            else -> "Entertainment"
        }
    }

    private fun score(ch: Channel): Int =
        (if (ch.url.isEmpty()) 0 else 2) + (if (ch.mime == "hls") 2 else if (ch.mime == "mpd") 1 else 0) +
            (if (ch.license.isNotEmpty()) 1 else 0) + (if (ch.backup.isNotEmpty()) 1 else 0) +
            (if (ch.headers.isNotEmpty()) 1 else 0)

    // ---- offline cache (per server): pehli baar ke baad instant open, server down ho to bhi list dikhe ----
    private fun cacheFile(c: Context, idx: Int) = File(c.filesDir, "live_channels_v${CACHE_V}_$idx.json")

    fun saveCache(c: Context, idx: Int, list: List<Channel>) {
        try {
            val arr = JSONArray()
            for (ch in list) arr.put(
                JSONObject().put("id", ch.id).put("name", ch.name).put("logo", ch.logo).put("cat", ch.category)
                    .put("url", ch.url).put("backup", ch.backup).put("hdr", JSONObject(ch.headers)).put("drm", ch.license)
                    .put("lhdr", JSONObject(ch.licenseHeaders)).put("mime", ch.mime)
            )
            cacheFile(c, idx).writeText(arr.toString())
        } catch (_: Throwable) {}
    }

    fun loadCache(c: Context, idx: Int): List<Channel> {
        return try {
            val arr = JSONArray(cacheFile(c, idx).readText())
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                val hdr = HashMap<String, String>()
                o.optJSONObject("hdr")?.let { h -> for (k in h.keys()) hdr[k] = h.optString(k) }
                val lhdr = HashMap<String, String>()
                o.optJSONObject("lhdr")?.let { h -> for (k in h.keys()) lhdr[k] = h.optString(k) }
                Channel(o.optString("id"), o.optString("name"), o.optString("logo"), o.optString("cat"),
                    o.optString("url"), o.optString("backup"), hdr, o.optString("drm"), lhdr, o.optString("mime"))
            }.filter { it.url.isNotEmpty() }
        } catch (_: Throwable) { emptyList() }
    }
}

/** Channel logos from URLs (same pattern as Thumbs, but https). */
object LiveLogo {
    private val mem = object : LruCache<String, Bitmap>((Runtime.getRuntime().maxMemory() / 16).coerceAtMost(24L shl 20).toInt()) {
        override fun sizeOf(key: String, value: Bitmap) = value.byteCount
    }
    private val exec = Executors.newFixedThreadPool(3)
    private val main = Handler(Looper.getMainLooper())

    fun load(iv: ImageView, url: String) {
        iv.tag = url
        mem.get(url)?.let { iv.setImageBitmap(it); return }
        iv.setImageDrawable(null)
        if (url.isEmpty()) return
        exec.submit {
            try {
                if (iv.tag != url) return@submit
                val c = URL(url).openConnection() as HttpURLConnection
                c.connectTimeout = 10_000; c.readTimeout = 10_000
                c.setRequestProperty("User-Agent", Channels.UA)
                val data = c.inputStream.use { it.readBytes() }
                val bm = Thumbs.decodeBytes(data, 220) ?: return@submit
                mem.put(url, bm)
                main.post { if (iv.tag == url) iv.setImageBitmap(bm) }
            } catch (_: Throwable) {}
        }
    }
}

/**
 * "TV" tile screen (server 0..3) aur "IPTV" tile screen (server 4) — ek hi activity.
 * TV screen me server chips hain; IPTV screen me switcher nahi (v2.33 design).
 * IPTV tile Intent me "server"=4 bhejta hai — prefs.tvServer (0..3) untouched rehta hai.
 */
class LiveTvActivity : BaseActivity() {
    companion object { const val FAV_CAT = "★ Favourites" }
    private lateinit var grid: RecyclerView
    private lateinit var sub: TextView
    private lateinit var search: EditText
    private lateinit var serverRow: LinearLayout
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
        setContentView(R.layout.activity_live_tv)
        grid = findViewById(R.id.grid)
        sub = findViewById(R.id.sub)
        search = findViewById(R.id.search)
        serverRow = findViewById(R.id.serverRow)
        chipsRow = findViewById(R.id.chipsRow)
        loading = findViewById(R.id.loading)
        emptyBox = findViewById(R.id.emptyBox)
        empty = findViewById(R.id.empty)
        btnRetry = findViewById(R.id.btnRetry)
        grid.itemAnimator = null
        grid.layoutManager = GridLayoutManager(this, 5)
        cards = ChannelAdapter({ list, i -> open(list, i) }, { App.inst.prefs.tvFavs }, { ch -> toggleFav(ch) })
        grid.adapter = cards
        btnRetry.setOnClickListener { reload() }
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) { applyFilter() }
        })
        // IPTV tile "server"=4 bhejta hai; TV tile prefs (0..3) use karta hai
        cur = if (intent.hasExtra("server")) intent.getIntExtra("server", 0).coerceIn(0, Channels.SERVERS.lastIndex)
              else App.inst.prefs.tvServer.coerceIn(0, Channels.TV_SERVER_LAST)
        val cached = Channels.loadCache(this, cur)
        if (cached.isNotEmpty()) {
            all = cached
            afterData()
            grid.post { grid.getChildAt(0)?.requestFocus() }
        } else {
            loading.visibility = View.VISIBLE
            buildServerRow()
        }
        reload()
    }

    private fun reload() {
        loading.visibility = View.VISIBLE
        emptyBox.visibility = View.GONE
        App.inst.io.launch {
            val list = try { Channels.fetch(Channels.SERVERS[cur]) } catch (_: Throwable) { emptyList() }
            runOnUiThread {
                loading.visibility = View.GONE
                if (list.isNotEmpty()) {
                    Channels.saveCache(this@LiveTvActivity, cur, list)
                    if (cur == Channels.IPTV_SERVER) App.inst.prefs.tvIptvCount = list.size
                    else App.inst.prefs.tvCount = list.size
                    all = list
                    afterData()
                    if (!search.hasFocus()) grid.post { grid.getChildAt(0)?.requestFocus() }
                } else if (all.isEmpty()) {
                    empty.text = "Channel list nahi aayi — internet check karke dobara try karo"
                    btnRetry.visibility = View.VISIBLE
                    emptyBox.visibility = View.VISIBLE
                    btnRetry.requestFocus()
                }
            }
        }
    }

    private fun afterData() {
        buildServerRow()
        buildChips()
        applyFilter()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun buildServerRow() {
        serverRow.removeAllViews()
        if (cur == Channels.IPTV_SERVER) return  // IPTV screen me server switcher nahi — sirf IPTV content
        val label = TextView(this)
        label.text = "Server:"
        label.textSize = 12f
        label.setTypeface(label.typeface, Typeface.BOLD)
        Fonts.apply(label)
        label.setTextColor(0x88FFFFFF.toInt())
        label.setPadding(0, dp(6), dp(8), dp(6))
        label.gravity = Gravity.CENTER_VERTICAL
        serverRow.addView(label)
        for ((i, s) in Channels.SERVERS.withIndex()) {
            if (i == Channels.IPTV_SERVER) continue  // TV screen ke chips me IPTV nahi (alag tile hai)
            val chip = TextView(this)
            chip.text = if (i == cur) "● " + s.name else s.name
            chip.textSize = 12f
            chip.setTypeface(chip.typeface, Typeface.BOLD)
            Fonts.apply(chip)
            chip.setBackgroundResource(R.drawable.chip_bg)
            chip.setPadding(dp(14), dp(6), dp(16), dp(6))
            chip.gravity = Gravity.CENTER_VERTICAL
            chip.isFocusable = true; chip.isClickable = true
            chip.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { marginEnd = dp(10) }
            Focus.grow(chip, 1.06f)
            chip.setOnClickListener { selectServer(i) }
            chip.setTextColor(if (i == cur) 0xFF00D2FF.toInt() else 0xFFFFFFFF.toInt())
            serverRow.addView(chip)
        }
    }

    private fun selectServer(i: Int) {
        if (i == cur || i !in 0..Channels.TV_SERVER_LAST) return
        cur = i
        App.inst.prefs.tvServer = i
        cat = "All"
        App.inst.prefs.tvCategory = "All"
        // dusre server ka cache turant dikha do (offline bhi), fresh list peeche se aa jayegi
        val cached = Channels.loadCache(this, cur)
        all = cached
        afterData()
        if (cached.isEmpty()) loading.visibility = View.VISIBLE
        reload()
    }

    private fun buildChips() {
        val cats = LinkedHashSet<String>()
        all.forEach { cats.add(it.category) }
        val order = listOf("All", "Sports", "Entertainment", "Movies", "News", "Music", "Kids", "Regional", "Channels")
        val sorted = cats.sortedBy { c -> order.indexOf(c).takeIf { it >= 0 } ?: (100 + c[0].code) }
        chipsRow.removeAllViews()
        val saved = App.inst.prefs.tvCategory
        cat = if (saved == FAV_CAT || saved == "All" || sorted.contains(saved)) saved else "All"
        // ★ Favourites sabse pehle — koi bhi channel par OK dabake rakho, favourite ban jayega
        for (c in listOf(FAV_CAT, "All") + sorted) {
            val chip = TextView(this)
            chip.text = c
            chip.textSize = 12f
            chip.setTypeface(chip.typeface, Typeface.BOLD)
            Fonts.apply(chip)
            chip.setBackgroundResource(R.drawable.chip_bg)
            chip.setPadding(dp(14), dp(6), dp(16), dp(6))
            chip.gravity = Gravity.CENTER_VERTICAL
            chip.isFocusable = true; chip.isClickable = true
            chip.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { marginEnd = dp(10) }
            Focus.grow(chip, 1.06f)
            chip.setOnClickListener { selectCat(c) }
            chip.setTextColor(if (c == cat) chipColor(c) else 0xFFFFFFFF.toInt())
            chipsRow.addView(chip)
        }
    }

    private fun chipColor(c: String) = if (c == FAV_CAT) 0xFFFFD54A.toInt() else 0xFFFF4FA3.toInt()

    private fun selectCat(c: String) {
        cat = c
        App.inst.prefs.tvCategory = c
        for (i in 0 until chipsRow.childCount) {
            val chip = chipsRow.getChildAt(i) as TextView
            chip.setTextColor(if (chip.text.toString() == c) chipColor(c) else 0xFFFFFFFF.toInt())
        }
        applyFilter()
    }

    private fun isFav(ch: Channel) = App.inst.prefs.tvFavs.contains(ch.name.lowercase().trim())

    /** Channel card par long-press (OK dabake rakho) — favourite on/off, favourites view me turant refresh */
    private fun toggleFav(ch: Channel) {
        val key = ch.name.lowercase().trim()
        val favs = App.inst.prefs.tvFavs.toMutableSet()
        val added = if (favs.contains(key)) { favs.remove(key); false } else { favs.add(key); true }
        App.inst.prefs.tvFavs = favs
        android.widget.Toast.makeText(this,
            if (added) "★ ${ch.name} — favourites me add ho gaya" else "${ch.name} — favourites se hata diya",
            android.widget.Toast.LENGTH_SHORT).show()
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
        sub.text = when {
            all.isEmpty() -> "Channels load ho rahe hain…"
            q.isNotEmpty() -> "${Fmt.count(list.size)} mile"
            cat == FAV_CAT -> "★ ${Fmt.count(list.size)} favourite channels · (toggle: channel par OK dabake rakho)"
            cat != "All" -> "${Fmt.count(list.size)} channels · $cat · ${Channels.SERVERS[cur].name}"
            else -> "${Fmt.count(list.size)} channels · ${Channels.SERVERS[cur].name}"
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
        // section bhi bhejo — player ka retry isi section ke servers me dhoondhta hai
        startActivity(Intent(this, LivePlayActivity::class.java).putExtra("index", index).putExtra("server", cur))
    }

    override fun dispatchKeyEvent(e: KeyEvent): Boolean {
        if (e.action == KeyEvent.ACTION_DOWN && e.keyCode == KeyEvent.KEYCODE_MENU) { reload(); return true }
        return super.dispatchKeyEvent(e)
    }
}

class ChannelAdapter(
    private val click: (List<Channel>, Int) -> Unit,
    private val favs: () -> Set<String>,
    private val toggle: (Channel) -> Unit,
) : RecyclerView.Adapter<ChannelAdapter.VH>() {
    private var items: List<Channel> = emptyList()
    fun set(list: List<Channel>) { items = list; notifyDataSetChanged() }
    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val logo: ImageView = v.findViewById(R.id.logo)
        val name: TextView = v.findViewById(R.id.name)
        val cat: TextView = v.findViewById(R.id.cat)
        val fav: View = v.findViewById(R.id.favBadge)
    }
    override fun onCreateViewHolder(p: ViewGroup, t: Int): VH {
        val v = LayoutInflater.from(p.context).inflate(R.layout.item_channel, p, false)
        Focus.grow(v, 1.07f)
        v.findViewById<View>(R.id.thumbWrap).clipToOutline = true
        return VH(v)
    }
    override fun getItemCount() = items.size
    override fun onBindViewHolder(h: VH, i: Int) {
        val ch = items[i]
        LiveLogo.load(h.logo, ch.logo)
        h.name.text = ch.name
        h.cat.text = ch.category
        h.fav.visibility = if (favs().contains(ch.name.lowercase().trim())) View.VISIBLE else View.GONE
        h.itemView.setOnClickListener { _ -> click(items, i) }
        h.itemView.setOnLongClickListener { toggle(ch); true }
    }
}
