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
 *  - +PlusTV APK: npoint 9db02feba76eb297fc65 — v2.42 se LIVE (npoint dead tha; ab Jio ka
 *    getMobileChannelList har session fresh tokened URLs deta hai, keys jiotv-keys-byid se)
 *  - inPlex APK: npoint 6dd4e6633c5c07b76d47 — v2.42 me HATA (npoint khud 404)
 *  - JioTV+ Flutter APK (Google Drive, npoint config): rctv-data repo ka jiotv.json — v2.41/JioTV
 *    fix ke baad 1001 ch, sflex redirector URLs (fresh __hdnea__ token har play pe) + 540 inline
 *    clearkey. Akamai token-auth aane se bare tokenless .mpd dead ho gaye the, isi se channels
 *    nahi chal rahe the.
 *  - IPTV: sflex.fun ke 4 M3U (JioTv+, Airtel Digital har-2h-update, Vzy widevine, StarShare)
 *    + Stream vibe app ke 2 packs (India All Languages Mega Pack = countries/in + 11 language lists,
 *    Hindi Live TV & Entertainment = hin). v2.37 se theme lists (sports/kids/animation/movies) hati —
 *    1917 foreign channels; ab indiaOnly() filter har iptv-org list pe sirf .in (tvg-id) rakhta hai.
 *    v2.38/v2.39 me StarShare pe runtime groupIndiaOnly() tha (4.9MB download + 15k lines ka
 *    filter har open pe — IPTV atakta tha). v2.40 se WO POORA REVERT: StarShare ab pre-filtered
 *    static playlist (rctv-data/starshare-india.m3u, 420KB/1322 India ch) se aata hai — TV pe
 *    na bada download, na filtering. India-only waise hi rahta hai (file generator: scripts/
 *    gen_starshare_india.py, 39 India groups + foreign name guard).
 * List merge + dedupe by name (best entry wins: HLS/MPD over bare, extras over bare URLs).
 */
object Channels {
    const val UA = "Mozilla/5.0 (Linux; Android 9; Mi TV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
    const val IPTV_SERVER = 3          // SERVERS index — IPTV tile isi ko seedha kholta hai
    const val TV_SERVER_LAST = 2       // TV section ka last index (0..2); IPTV alag section hai
    private const val CACHE_V = 2      // cache schema — badne par purane (dead-URL) caches skip

    // v2.42 — JioTV LIVE channel list (reference JioTV+ Flutter app ka exact flow): har session
    // pe getMobileChannelList se fresh stream URLs aate hain (Jio ke naye Akamai token-auth
    // __hdnea__ ke saath — tokenless static .mpd isi se dead hue the). Clearkeys npoint-derived
    // jiotv-keys-byid.json (channel_id + name match) se. v3.0 fail ho to v3.1.
    private const val JIO_LIST_V30 =
        "https://jiotv.data.cdn.jio.com/apis/v3.0/getMobileChannelList/get/?os=android&devicetype=phone&usertype=tvYR7NSNn7rymo3F"
    private const val JIO_LIST_V31 =
        "https://jiotv.data.cdn.jio.com/apis/v3.1/getMobileChannelList/get/?os=android&devicetype=phone&usertype=tvYR7NSNn7rymo3F"
    private const val JIO_KEYS_URL = "https://raw.githubusercontent.com/ptanibc/rctv-data/main/jiotv-keys-byid.json"
    private const val JIO_CATCHUP = "https://jiotv.catchup.cdn.jio.com"
    // npoint 9db02f ka static snapshot (rctv-data) — API entries ke BACKUP URLs + npoint-only
    // channels. Tokenless .mpd agar India me chalta hai to backup pe chalega, warna fresh/cross
    // retry pe JioTV+/IPTV (sflex redirector) pakad lega.
    private const val JIO_FALLBACK_URL = "https://raw.githubusercontent.com/ptanibc/rctv-data/main/plustv-npoint.json"
    // v2.44 — PlusTV/InPlex APKs (Dec 22) ke do naye sources: geolive worker (25 ch, fresh
    // __hdnea__ Akamai tokens har 6h rotate — "Dynamic DRM & cookie rotation") + naya npoint
    // mirror (3564a6de = 9db02f ka cleaned copy, 28 dead URLs nulled). Worker entries
    // cookie-backed hain — map() ka cookie→headers + keyId/key→license pehle se handled.
    private const val GEO_LIVE_URL = "https://geolive.streamxlive.workers.dev/"
    private const val JIO_NPOINT_NEW = "https://api.npoint.io/3564a6de494bfc2d5d00"
    private const val JIO_UA = "plaYtv/7.0.8 (Linux;Android 10) ExoPlayerLib/2.11.7"  // Jio CDN ka known-good UA
    private val jioKeysLock = Any()
    private var jioKeys: JSONObject? = null   // {channel_id|norm-naam: {license, name}}

    val SERVERS = listOf(
        LServer("JioStar", listOf(
            "https://lemajekaat1.streamxlive.workers.dev/",
            "https://api.npoint.io/5122554ee81206923fa7",
        )),
        // +PlusTV LIVE (v2.42→v2.44): Jio getMobileChannelList (v3.0→v3.1) har session FRESH
        // tokened URLs deta hai; PlusTV/InPlex APKs ke naye sources (v2.44) — geolive worker
        // (25 ch, cookie/token-backed, har 6h rotate) + npoint 3564a6de mirror + purana static
        // snapshot — backup URLs aur extra channels ke liye.
        LServer("+PlusTV", listOf(JIO_LIST_V30, JIO_LIST_V31, GEO_LIVE_URL, JIO_NPOINT_NEW, JIO_FALLBACK_URL)),
        LServer("JioTV+", listOf("https://raw.githubusercontent.com/ptanibc/rctv-data/main/jiotv.json")),
        LServer("IPTV", listOf(
            // v2.50 — USER DECISION: IPTV me sirf 2 cheezein — (a) HD-STREAM app ke sources,
            // (b) user ka uploaded "India-Free-Channels-Working" playlist. Baaki sab REMOVE.
            //
            // (a) HD-STREAM app sources (v2.48/49 se, sab HK-probe verified):
            // 1) allinonereborn2.online — JioTV proxy ~1235 ch: play-time pe 302 → Jio CDN
            //    FRESH __hdnea__ token ke saath.
            // 2) eliteyash worker — ~1255 Jio ch, direct __hdnea__-tokened .mpd.
            // 3-4) Sony×2 — 45 ch, playlist.php har fetch pe naye hdnea tokens (3h window).
            // 5) ppx-jiotv (v2.49) — 1304 Jio ch INLINE CLEARKEYS + UA + logos, fresh tokens.
            "https://allinonereborn2.online/jiotv-m3u/jtv3889.m3u8",
            "https://eliteyashm3u.mehengipadegi.workers.dev/",
            "https://raw.githubusercontent.com/sportlive18/Sonyliv-Playlist-Autoupdate/main/sony.m3u",
            "https://premiumplugx.com/sony2/playlist.php?m3u",
            "https://premiumplugx.live/jiotv/playlist.php",
            //
            // v2.51 — USER ke 3 naye premiumplugx sources (sab HK-probe verified):
            // 6) premiumplugx.net — 1275 ch PROXY-STYLE (stream?id=stable-id): token play-time
            //    pe inject hota hai, playlist URLs KABHI expire nahi hote (allino2 jaisa).
            //    guessMime() ab stream?id= ko mpd hint deta hai (ExoPlayer progressive-fail fix).
            // 7) premiumplugx.live/stb/playlist.php — 1201 ch direct jiotvpllive .mpd
            //    (STB variant; sample URLs 451 = India-geo CDN, GEO-OK).
            // 8) stb.premiumplugx.net — 1160 ch proxy-style STB (stream?id=, 451 = GEO-OK;
            //    kuch dead ids 404 dete hain — app live fetch pe fresh list leta hai).
            "https://premiumplugx.net",
            "https://premiumplugx.live/stb/playlist.php",
            "https://stb.premiumplugx.net/",
            //
            // (b) user ka India FREE channels playlist (v2.50): 737 ch — HK probe me 685
            // ALIVE + 52 GEO-OK + 0 DEAD. 0 tokens (free CDN streams) — kabhi expire nahi
            // hote. rctv-data pe hosted (india-free-channels.m3u), groups "09-INDIA-FREE | ...".
            "https://raw.githubusercontent.com/ptanibc/rctv-data/main/india-free-channels.m3u",
            //
            // v2.50 REMOVED from IPTV (user: "only keep that app and this playlist"):
            // - JioTV live API (JIO_LIST_V30/V31, GEO_LIVE_URL, JIO_NPOINT_NEW) — Jio
            //   playback JioStar section me waise hi chalta hai (sirf IPTV list se hata)
            // - sflex jiotvplus + airtel (HK-unverifiable, HD-STREAM sources se overlap)
            // - iptvorg-india snapshot (iska HK-verified subset hi ab user playlist me hai)
            // History: hdstream-jio.json REMOVE (v2.47), vzy/starshare REMOVE (v2.48),
            // mxplayer REMOVE (v2.49), live-api/sflex/iptvorg REMOVE (v2.50),
            // ppx.net + stb×2 ADD (v2.51 — user request).
        )),
    )

    // Sources parallel download hote hain (IPTV v2.51 se 9 lists — HD-STREAM 5 + ppx 3 + INDIA-FREE 1)
    private val fetchPool = Executors.newFixedThreadPool(6)

    // Regex sirf EK BAAR compile hote hain (v2.39 se — v2.38 me har line pe naya Pattern banta tha)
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

    fun fetch(server: LServer): List<Channel> {
        val raw = if (server.sources.any { it.contains("getMobileChannelList") }) fetchJioLive(server)
                  else fetchStatic(server)
        val byName = LinkedHashMap<String, Channel>()
        for (ch in raw.sortedByDescending { score(it) }) byName.putIfAbsent(ch.name.lowercase().trim(), ch)
        return byName.values.toList()
    }

    private fun getText(url: String, ua: String, timeoutMs: Int = 12_000): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = timeoutMs; c.readTimeout = timeoutMs
        c.setRequestProperty("User-Agent", ua)
        return c.inputStream.use { it.readBytes().toString(Charsets.UTF_8) }
    }

    /** Purane servers: har source apna future (M3U/JSON fetch() khud pehchan leta hai). */
    private fun fetchStatic(server: LServer): List<Channel> {
        val futures = server.sources.map { s ->
            fetchPool.submit(Callable<List<Channel>> {
                try {
                    val text = getText(s, UA)
                    // M3U pehchano (sflex + iptv-org), warna JSON (npoint / workers / jiotv.json)
                    if (text.contains("#EXTM3U") || text.contains("#EXTINF")) {
                        // India-only filters: iptv-org = tvg-id country, StarShare = group allow-list
                        // (Artl/Vzy apne aap Indian hain — filter ki zarurat nahi)
                        val filtered = when {
                            s.contains("iptv-org.github.io") -> indiaOnly(text)
                            else -> text
                        }
                        parseM3U(filtered)
                    } else parse(text).mapNotNull { map(it) }
                } catch (_: Throwable) { emptyList<Channel>() }
            })
        }
        val raw = ArrayList<Channel>()
        for (f in futures) try { raw.addAll(f.get(25, TimeUnit.SECONDS)) } catch (_: Throwable) {}
        return raw
    }

    /** v2.44 — +PlusTV live: getMobileChannelList se har session FRESH tokened URLs; worker
     *  (cookie-backed) + npoint mirror/snapshot se API entries ko cookie+backup+license aur
     *  apne extra channels. API url fail → backup (worker token/npoint) → fresh retry →
     *  cross-server — sab covered. */
    private fun fetchJioLive(server: LServer): List<Channel> {
        val urls = server.sources
        val futures = urls.map { s ->
            fetchPool.submit(Callable<String> {
                try { getText(s, if (s.contains("data.cdn.jio.com")) JIO_UA else UA) } catch (_: Throwable) { "" }
            })
        }
        val texts = ArrayList<Pair<String, String>>()
        for ((i, f) in futures.withIndex()) {
            try { val t = f.get(25, TimeUnit.SECONDS); if (t.isNotEmpty()) texts.add(urls[i] to t) } catch (_: Throwable) {}
        }
        // v2.44 — worker (cookie-backed) entries pehle process: byId/byName index me worker jeete,
        // npoint mirror/snapshot sirf gaps bharte hain
        texts.sortByDescending { it.first.contains("streamxlive.workers.dev") }
        val api = ArrayList<Channel>()
        val fb = ArrayList<Channel>()
        for ((s, t) in texts) {
            if (t.contains("#EXTM3U") || t.contains("#EXTINF")) continue
            if (s.contains("getMobileChannelList")) api.addAll(parse(t).mapNotNull { map(it) })
            else fb.addAll(parse(t).mapNotNull { map(it) })
        }
        // fallback index: channel_id + naam dono pe
        val byId = HashMap<String, Channel>(); val byName = HashMap<String, Channel>()
        for (f in fb) {
            if (f.id.isNotEmpty()) byId.putIfAbsent(f.id, f)
            byName.putIfAbsent(normName(f.name), f)
        }
        val out = ArrayList<Channel>(api.size + 64)
        val seen = HashSet<String>()
        for (a in api) {
            seen.add(normName(a.name)); if (a.id.isNotEmpty()) seen.add(a.id)
            if (a.backup.isEmpty()) {
                val f = byId[a.id] ?: byName[normName(a.name)]
                if (f != null && f.url.isNotEmpty()) {
                    // API entry jeetegi (dedupe me pehle), par worker/npoint ka cookie + backup
                    // + license (API me na ho to) sab inject — dono sources ka best ek entry me
                    out.add(Channel(a.id, a.name, if (a.logo.isEmpty()) f.logo else a.logo,
                        a.category, a.url, f.url,
                        if (f.headers.isNotEmpty()) f.headers else a.headers,
                        if (a.license.isNotEmpty()) a.license else f.license,
                        a.licenseHeaders, a.mime))
                    continue
                }
            }
            out.add(a)
        }
        // npoint-only channels (API me nahi mile) standalone — score 4, API ke baad hi jeetenge
        for (f in fb) if (normName(f.name) !in seen && f.id !in seen) out.add(f)
        return out
    }

    private fun parse(text: String): List<JSONObject> {
        val t = text.trim()
        return try {
            if (t.startsWith("[")) {
                val a = JSONArray(t)
                List(a.length()) { a.optJSONObject(it) }.filterNotNull()
            } else {
                val o = JSONObject(t)
                // Jio getMobileChannelList: {"code":..,"message":..,"result":[...]} — result
                // object ho ({"result":{"<key>":[...]}}) to usme bhi pehla array-of-objects
                // dhoondo; warna object me kahin bhi pehla array-of-objects (generic fallback).
                val arr = o.optJSONArray("channels") ?: o.optJSONArray("data") ?: o.optJSONArray("result")
                    ?: jioArray(o) ?: return emptyList()
                List(arr.length()) { arr.optJSONObject(it) }.filterNotNull()
            }
        } catch (_: Throwable) { emptyList() }
    }

    /** JSONObject me kahin bhi pehla non-empty array-of-objects (Jio result-object wrap ke liye). */
    private fun jioArray(o: JSONObject): JSONArray? {
        val r = o.optJSONObject("result")
        if (r != null) for (k in r.keys()) r.optJSONArray(k)?.let { if (it.optJSONObject(0) != null) return it }
        for (k in o.keys()) o.optJSONArray(k)?.let { if (it.optJSONObject(0) != null) return it }
        return null
    }

    private fun map(o: JSONObject): Channel? {
        val name = o.optString("name").ifEmpty { o.optString("channel_name") }.trim()
        if (name.isEmpty() || name.equals("null", true)) return null
        var raw = listOf("mpd_url", "m3u8_url", "url", "channel_url", "link", "stream_url",
                "play_url", "channelUrl", "streamUrl", "playUrl", "m3u8Url", "mpdUrl")
            .firstOrNull { f -> o.optString(f).let { v -> v.isNotEmpty() && v != "null" } }?.let { o.getString(it) } ?: ""
        if (raw.isEmpty()) {
            // Jio live API ka stream field naam badal sakta hai — koi bhi *url* key chalegi
            // (logo/img/thumbnail/backup URLs chhod kar)
            raw = o.keys().asSequence()
                .filter { it.contains("url", true) &&
                    !it.contains("logo", true) && !it.contains("img", true) &&
                    !it.contains("image", true) && !it.contains("thumb", true) && !it.contains("backup", true) }
                .firstOrNull { o.optString(it).startsWith("http") || o.optString(it).startsWith("/") }
                ?.let { o.getString(it) } ?: ""
        }
        if (raw.isEmpty()) return null
        // Jio relative catchup path ("/bpk-tv/...") — reference app jaisa catchup base lagao
        if (raw.startsWith("/")) raw = JIO_CATCHUP + raw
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
        val mime = guessMime(raw)
        // Jio live API items license nahi laate — CENC (.mpd) ke liye clearkey jiotv-keys-byid
        // se (channel_id pehle, phir naam). HLS (.m3u8) pe clearkey galat hota — nahi lagta.
        var license = buildLicense(o)
        if (license.isEmpty() && mime == "mpd") license = jioKeyFor(o.optString("channel_id"), name)
        return Channel(o.optString("id").ifEmpty { o.optString("channel_id") }, name, logo,
            guessCategory(o, name), raw, backup, headers, license, emptyMap(), mime)
    }

    /** JioTV clearkey lookup (v2.42): jiotv-keys-byid.json — keys = channel_id + normalized naam.
     *  Ek hi baar lazy fetch, phir memory (har channel pe network nahi). */
    private fun jioKeyFor(id: String, name: String): String {
        val k = synchronized(jioKeysLock) {
            if (jioKeys == null) {
                jioKeys = try {
                    val c = URL(JIO_KEYS_URL).openConnection() as HttpURLConnection
                    c.connectTimeout = 8_000; c.readTimeout = 8_000
                    c.setRequestProperty("User-Agent", UA)
                    JSONObject(c.inputStream.use { it.readBytes().toString(Charsets.UTF_8) })
                } catch (_: Throwable) { JSONObject() }
            }
            jioKeys ?: JSONObject()
        }
        if (id.isNotEmpty() && id != "null") k.optJSONObject(id)?.let { return it.optString("license") }
        val n = normName(name)
        if (n.isNotEmpty()) k.optJSONObject(n)?.let { return it.optString("license") }
        return ""
    }

    private fun normName(s: String): String = s.lowercase().trim().replace(Regex("[^a-z0-9]"), "")

    private fun buildLicense(o: JSONObject): String {
        val allKeys = o.optString("all_keys").ifEmpty { o.optString("allKeys").ifEmpty { o.optString("allkeys") } }
        if (allKeys.isNotEmpty() && allKeys != "null" && allKeys.contains(':')) return allKeys
        val lu = o.optString("license_url").ifEmpty { o.optString("licenseUrl").ifEmpty { o.optString("drmLicense").ifEmpty { o.optString("drm_license") } } }
        if (lu.isNotEmpty() && lu != "null") return lu
        val kid = o.optString("keyId").ifEmpty { o.optString("kid").ifEmpty { o.optString("key_id") } }
        val key = o.optString("key").ifEmpty { o.optString("KID").ifEmpty { o.optString("drm_key") } }
        if (kid.isNotEmpty() && key.isNotEmpty() && kid != "null" && key != "null") return "$kid:$key"
        // v2.45 — HD-STREAM schema: drm nested object {"type":"clearkey","keyId":..,"key":..}
        o.optJSONObject("drm")?.let { d ->
            val dkid = d.optString("keyId").ifEmpty { d.optString("kid") }
            val dkey = d.optString("key")
            if (dkid.isNotEmpty() && dkey.isNotEmpty() && dkid != "null" && dkey != "null") return "$dkid:$dkey"
        }
        // rctv-data jiotv.json schema: license = "kid:key" ya comma-joined pairs (make_jiotv_json.py ka output)
        val lic = o.optString("license")
        if (lic.isNotEmpty() && lic != "null" && lic.contains(':')) return lic
        return ""
    }

    private fun guessMime(url: String): String = when {
        url.contains(".mpd") -> "mpd"
        url.contains(".m3u8") || url.contains(".m3u") -> "hls"
        // v2.51 — extension-less proxy streams (premiumplugx stream?id=...): ye Jio DASH
        // (.mpd) serve karte hain; bina hint ke ExoPlayer progressive samajh ke fail hota
        // hai (wahi Vzy manifest.php wala case). Dono ppx proxy lists Jio hi dete hain.
        url.contains("stream?id=") -> "mpd"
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
 * IPTV tile Intent me Channels.IPTV_SERVER bhejta hai — prefs.tvServer untouched rehta hai.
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
        // IPTV tile Channels.IPTV_SERVER bhejta hai; TV tile prefs (0..TV_SERVER_LAST) use karta hai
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
