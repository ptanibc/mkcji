package com.rgbotz.tv

import android.content.Context
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.util.LruCache
import android.widget.ImageView
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * v2.73 - IPTV ka APNA network layer (Live TV se poora ALAG).
 *
 * Pehle IPTV (Iptv.kt / IptvGuide.kt / IPTV section / IPTV player) sab `Channels` aur
 * `LiveLogo` (LiveTvActivity.kt) ke upar chalte the - matlab Live TV aur IPTV SHARED the.
 * Ab IPTV ke liye jo bhi chahiye wo yahan hai: HTTP client + UA chains, M3U parser,
 * playlist fetch, channel-list cache, logo loader. Sab kuch `Channels` ke IPTV-wale members
 * ka VERBATIM copy hai (same behaviour), sirf LServer/JSON-list wala Live TV hissa nahi hai.
 *
 * Ye file Live TV ke kisi code ko reference nahi karti (sirf `Channel` model common hai).
 */
object IptvNet {
    const val UA = "Mozilla/5.0 (Linux; Android 9; Mi TV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
    const val DESKTOP_UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
    const val JIO_UA = "plaYtv/7.0.8 (Linux;Android 10) ExoPlayerLib/2.11.7"  // Jio LIST API ka UA
    /** v2.76 — TiviMate ka wire-par UA (okhttp default, dex-proven). Preview/player/logos SAB
     *  isi se — koi bhi sflex request isse hat ke UA na bheje (warna WAF 403-poison). */
    const val TIVIMATE_UA = "okhttp/5.5.1"
    val IPTV_UAS = listOf("okhttp/5.5.1", "VLC/3.0.21", "okhttp/4.12.0", DESKTOP_UA)
    /** v2.77 — chain order WAF-minimal (live-tested 2026-12-29 clean IP):
     *  - SFlex-Vzy/playlist.php: okhttp/5.5.1 = 403 (Apache UA rule), VLC/3.0.21 = 200
     *  - Sflex-Jio/ZioTvPlus.php: okhttp/5.5.1 = 200 (pehla hi TiviMate-exact)
     *  - manifest.mpd: sab UA ka 302. Isliye okhttp pehla, VLC doosra — VZY ek hi retry me
     *    chal jata hai, beech ka Chrome/DESKTOP attempt (403+WAF hit) hata diya gaya hai. */
    val IPTV_PLAY_UAS = listOf(
        "okhttp/5.5.1",   // TiviMate dex UA — sflex Zio panel + playlist verified
        "VLC/3.0.21",     // VZY playlist/panel pe okhttp 403, VLC 200 (live-tested)
        DESKTOP_UA,       // Chrome — 3no working apps ka proven UA (v2.69)
        "TiviMate/6.0.0", // rctv module v2.67 ka TiviMate candidate
        "okhttp/4.12.0",
        JIO_UA            // Jio official app UA — Akamai pe reject ho sakta hai (v2.69), last
    )
    /** v2.71 — TiviMate-EXACT OkHttp client (playlist + stream + license sab isi se).
     *  v2.74 — library ab ASLI okhttp 5.5.1 hai (TiviMate dex wali): UA string + TLS fingerprint
     *  dono match. v2.75 — okhttp-android 5.5.1 (TiviMate ka EXACT artifact, AndroidPlatform:
     *  session tickets + cleartext policy) — iske liye compileSdk 37 (TiviMate jaisa).
     *  v2.75 — EventListener: last failed request ka host+code yaad rakhta hai (error panel me
     *  dikhata hai — pata chalta hai 403/451 KIS hop par: sflex panel / jio CDN / license). */
    @Volatile var lastFailure: String = ""

    /** v2.79 — Jio Akamai token (__hdnea__) per host. sflex panel ka 302 Location token sirf
     *  QUERY me deta hai — ExoPlayer ke segment/playlist requests BaseURL se bina token jaate
     *  hain (Akamai acl /bpk-tv/<channel>/... segments ko bhi cover karta hai) => Akamai 401 Unauthorized.
     *  Jio ke official apps (aur hamare Live TV workers) token COOKIE se bhejte hain — same yahan. */
    private val hdneaTokens = java.util.concurrent.ConcurrentHashMap<String, String>()

    val IPTV_HTTP: okhttp3.OkHttpClient = okhttp3.OkHttpClient.Builder()
        .connectTimeout(12, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(25, java.util.concurrent.TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .addInterceptor(object : okhttp3.Interceptor {
            override fun intercept(chain: okhttp3.Interceptor.Chain): okhttp3.Response {
                val req = chain.request()
                val host = req.url.host
                val tok = req.url.queryParameter("__hdnea__")
                if (tok != null) hdneaTokens[host] = tok      // manifest/redirect URL se token yaad
                val known = tok ?: hdneaTokens[host]
                val enriched = if (known != null && tok == null) {
                    val url = req.url.newBuilder().setQueryParameter("__hdnea__", known).build()
                    val prev = req.header("Cookie")?.let { "$it; " } ?: ""
                    req.newBuilder().url(url).header("Cookie", prev + "__hdnea__=" + known).build()
                } else req
                val resp = chain.proceed(enriched)
                // sflex 302 ko OkHttp ANDAR follow karta hai — token wali asli request (CDN)
                // yahan response.request par dikhti hai, original request par nahi
                val rt = resp.request.url.queryParameter("__hdnea__")
                if (rt != null) hdneaTokens[resp.request.url.host] = rt
                return resp
            }
        })
        .eventListener(object : okhttp3.EventListener() {
            override fun responseHeadersEnd(call: okhttp3.Call, response: okhttp3.Response) {
                if (!response.isSuccessful) {
                    // v2.79 — call.request() ORIGINAL url deta hai (redirect se pehle wala);
                    // response.request wali asli request hai jisne ye code diya. Path + token
                    // ki bachi hui validity (min, negative = expired) bhi — agla report se
                    // seedha pata chalta hai ki 401 manifest par tha ya segment par.
                    val u = response.request.url
                    val tokMin = u.queryParameter("__hdnea__")?.let { t ->
                        Regex("~exp=(\\d+)").find(t)?.groupValues?.get(1)?.toLongOrNull()?.let { exp ->
                            (exp * 1000 - System.currentTimeMillis()) / 60000
                        }
                    }
                    val tokNote = if (tokMin != null) " tok:${tokMin}m" else ""
                    lastFailure = u.host + " HTTP " + response.code + " " + u.encodedPath.takeLast(28) + tokNote
                }
            }

            override fun callFailed(call: okhttp3.Call, e: java.io.IOException) {
                lastFailure = call.request().url.host + " " + (e.message ?: e.javaClass.simpleName)
            }
        })
        .build()
    fun getTextOk(url: String, ua: String, timeoutMs: Int = 20_000, headers: Map<String, String> = emptyMap()): String {
        val client = IPTV_HTTP.newBuilder()
            .connectTimeout(12L, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(timeoutMs.toLong(), java.util.concurrent.TimeUnit.SECONDS)
            .build()
        val rb = okhttp3.Request.Builder().url(url).header("User-Agent", ua)
        for ((k, v) in headers) rb.header(k, v)
        val req = rb.build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                val body = try { resp.body?.string()?.take(90) } catch (_: Throwable) { null }
                throw java.io.IOException("HTTP ${resp.code}" + if (body.isNullOrEmpty()) "" else " — $body")
            }
            return resp.body?.string() ?: ""
        }
    }

    /** v2.83 — response STREAM (EPG .xml.gz stream-parse ke liye — poora body memory me nahi).
     *  Caller Response ko close kare (body stream close karne par release ho jata hai). */
    fun getStreamOk(url: String, ua: String, timeoutMs: Int = 20_000): okhttp3.Response {
        val client = IPTV_HTTP.newBuilder()
            .connectTimeout(12L, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(timeoutMs.toLong(), java.util.concurrent.TimeUnit.SECONDS)
            .build()
        val req = okhttp3.Request.Builder().url(url).header("User-Agent", ua).build()
        val resp = client.newCall(req).execute()
        if (!resp.isSuccessful) {
            val code = resp.code
            try { resp.close() } catch (_: Throwable) {}
            throw java.io.IOException("HTTP $code")
        }
        return resp
    }

    /**
     * v2.78 — ClearKey license fetcher (IPTV + Live TV dono use karte hain).
     *
     * v2.77 ka bug (user report: DD News "DRM keys nahi mili", TiviMate me sab chal raha tha):
     *  1. License fetch ka UA alag list (IPTV_UAS[uaIdx], 4 entry) se aata tha aur retry loop
     *     playback chain (6 entry) ghoomta tha — mismatch: TiviMate/6.0.0 UA license ke liye
     *     KABHI try hi nahi hota tha, DESKTOP_UA 3 baar repeat hota tha.
     *  2. Live test (2026-12-29): sflex keylicense endpoint DESKTOP/Chrome UA par **404** deta
     *     hai, okhttp/VLC/TiviMate/jio UA par 200+keys. Ek transient fail (timeout/WAF) poore
     *     path ko fail karwa deta tha kyunki har re-entry par sirf 1 hi UA ka 1 attempt hota tha.
     *  3. POST bhi kaam karta hai (media3 HttpMediaDrmCallback style, live-tested 200+5keys) —
     *     isliye inline fetch fail ho to direct-callback fallback player START kar deta hai.
     *
     * Yahan: poora UA chain (TiviMate pehla, DESKTOP last), per-UA 2 attempts + backoff,
     * 1h in-memory cache (play() re-entries license server ko dobara hit nahi karti — WAF-safe),
     * aur failure par ASLI wajah (HTTP code / exception) return — error panel me dikhega.
     */
    object ClearKey {
        // licUrl -> (fetchedAtMs, keysJson)
        private val cache = java.util.concurrent.ConcurrentHashMap<String, Pair<Long, String>>()
        private val TTL_MS = 60L * 60 * 1000

        /** Chain banao: TiviMate pehla, VLC doosra, channel-ka-UA, baaki — DESKTOP sabse last
         *  (keylicense par 404 deta hai, live-tested). */
        fun chain(extraUa: String?): List<String> =
            (listOf(IptvNet.TIVIMATE_UA, "VLC/3.0.21") + listOfNotNull(extraUa) +
                IptvNet.IPTV_PLAY_UAS.filter { it != IptvNet.TIVIMATE_UA && it != "VLC/3.0.1" && it != "VLC/3.0.21" && it != IptvNet.DESKTOP_UA } +
                listOf(IptvNet.DESKTOP_UA)).distinct()

        /** Blocking — IO thread par bulao. Return (keysJson|null, failNote).
         *  keysJson null ho to failNote me har UA ka asli error hai (panel me dikhate hain). */
        @Synchronized
        fun fetchJson(licUrl: String, uas: List<String>): Pair<String?, String> {
            val cached = cache[licUrl]
            if (cached != null && System.currentTimeMillis() - cached.first < TTL_MS) return cached.second to ""
            val fails = StringBuilder()
            for (ua in uas) {
                repeat(2) { i ->
                    try {
                        val t = IptvNet.getTextOk(licUrl, ua, 12_000)
                        val keys = org.json.JSONObject(t).optJSONArray("keys")
                            ?: throw java.io.IOException("response me keys[] nahi (${t.take(40)}…)")
                        val out = org.json.JSONArray()
                        for (k in 0 until keys.length()) {
                            val e = keys.optJSONObject(k) ?: continue
                            val kk = e.optString("k").trim()
                            val kid = e.optString("kid").trim()
                            if (kk.isEmpty() || kid.isEmpty()) continue
                            out.put(org.json.JSONObject().put("kty", "oct").put("k", kk).put("kid", kid))
                        }
                        if (out.length() == 0) throw java.io.IOException("keys[] khali")
                        val json = org.json.JSONObject().put("type", "temporary").put("keys", out).toString()
                        cache[licUrl] = System.currentTimeMillis() to json
                        return json to ""
                    } catch (e: Throwable) {
                        fails.append(ua.substringBefore(' ')).append(": ")
                            .append(e.message?.take(70) ?: e.javaClass.simpleName).append(" | ")
                    }
                    if (i == 0) try { Thread.sleep(600) } catch (_: InterruptedException) {}
                }
            }
            // stale cache fallback (behtar than fail — keys badalne par DRM error aayega, wahan clear())
            if (cached != null) return cached.second to ""
            return null to fails.toString().trimEnd(' ', '|').ifEmpty { "koi attempt hi nahi hua" }
        }

        /** Keys server-side rotate ho gaye (DRM error aaya) — cache hatao, agla fetch fresh le. */
        fun invalidate() = cache.clear()
    }
    // v2.76 — fetch pool hataya: fetch ab SEQUENTIAL (TiviMate jaisa), ek waqt me ek hi sflex request
    private val RG_TVGID = Regex("tvg-id=\"([^\"]*)\"")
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
    /** Ek playlist (primary + casing-variant sources) -> channels. Na mile to exception
     *  (caller "0 channels - khali/HTML/redirect" message banata hai). Same naam wale dupes
     *  hatate hain (behtar score wala rakha jata hai) - bilkul purane fetch() jaisa. */
    fun fetch(sources: List<String>): List<Channel> {
        val raw = fetchStatic(sources)
        val byName = LinkedHashMap<String, Channel>()
        for (ch in raw.sortedByDescending { score(it) }) byName.putIfAbsent(ch.name.lowercase().trim(), ch)
        return byName.values.toList()
    }

    /** v2.83 — M3U header ka x-tvg-url/url-tvg (source-url -> EPG url). TiviMate isi se EPG
     *  automatic leta hai — parseM3U ke saath capture, Iptv.fetch playlist ke khali epg me daalta hai. */
    private val tvgBySrc = java.util.concurrent.ConcurrentHashMap<String, String>()
    fun headerTvg(source: String): String = tvgBySrc[source] ?: ""

    private fun fetchStatic(sources: List<String>): List<Channel> {
        // v2.76 — SEQUENTIAL (TiviMate jaisa): pehla source jo channels de wahi final —
        // parallel me dusre variant ka extra sflex-hit WAF/rate-limit poison karta tha.
        for (s in sources) {
            var parsed: List<Channel> = emptyList()
            var lastErr: Throwable? = null
            for (ua in IPTV_UAS) {
                try {
                    // v2.71 — TiviMate transport: OkHttp (getTextOk), HttpURLConnection nahi
                    val text = getTextOk(s, ua, 20_000)
                    // v2.83 — M3U header ka EPG url capture (x-tvg-url / url-tvg) — TiviMate
                    // isi se EPG automatic leta hai; Iptv.fetch isse playlist ke khali epg me daalta hai
                    val tvg = Regex("(?:x-tvg-url|url-tvg)=\"([^\"]+)\"").find(text.substringBefore('\n'))?.groupValues?.get(1) ?: ""
                    if (tvg.isNotEmpty()) tvgBySrc[s] = tvg
                    // M3U pehchano (sflex + iptv-org); JSON list (npoint/workers) yahan parse NAHI hota - agla UA
                    parsed = if (text.contains("#EXTM3U") || text.contains("#EXTINF")) {
                        val filtered = if (s.contains("iptv-org.github.io")) indiaOnly(text) else text
                        parseM3U(filtered)
                    } else emptyList()
                    if (parsed.isNotEmpty()) return parsed
                } catch (e: Throwable) {
                    lastErr = e
                    if (e is java.net.UnknownHostException || e is java.net.SocketTimeoutException) break
                }
            }
            // is source se kuch nahi mila — agla source (casing variant) try karo
            if (parsed.isEmpty() && lastErr != null && s == sources.last()) throw lastErr
        }
        return emptyList()
    }
    private fun score(ch: Channel): Int =
        (if (ch.url.isEmpty()) 0 else 2) + (if (ch.mime == "hls") 2 else if (ch.mime == "mpd") 1 else 0) +
            (if (ch.license.isNotEmpty()) 1 else 0) + (if (ch.backup.isNotEmpty()) 1 else 0) +
            (if (ch.headers.isNotEmpty()) 1 else 0)
    private fun guessMime(url: String): String = when {
        url.contains(".mpd") -> "mpd"
        url.contains(".m3u8") || url.contains(".m3u") -> "hls"
        // v2.51 — extension-less proxy streams (premiumplugx stream?id=...): ye Jio DASH
        // (.mpd) serve karte hain; bina hint ke ExoPlayer progressive samajh ke fail hota
        // hai (wahi Vzy manifest.php wala case). Dono ppx proxy lists Jio hi dete hain.
        url.contains("stream?id=") -> "mpd"
        else -> ""
    }
    private val ATTR_CACHE = java.util.concurrent.ConcurrentHashMap<String, Regex>()
    private fun attr(s: String, key: String): String =
        ATTR_CACHE.getOrPut(key) { Regex("$key=\"([^\"]*)\"", RegexOption.IGNORE_CASE) }
            .find(s)?.groupValues?.get(1)?.trim() ?: ""
    private fun hdrPair(k: String, v0: String): Pair<String, String> {
        val v = v0.trim().trim('"', '\'')
        return when (k.lowercase()) {
            "http-user-agent" -> "User-Agent" to v
            "http-referrer", "referrer", "referer" -> "Referer" to v
            "http-origin", "origin" -> "Origin" to v
            else -> k to v
        }
    }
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
                            // v2.64 — license_type=clearkey + license_key=<URL> ka matlab: URL ClearKey
                            // JSON deta hai (sflex keylicense/{keys:[{kty,k,kid}]}), Widevine NAHI.
                            // Marker licenseHeaders me — LivePlayActivity.drmPlan isko pehchanta hai.
                            k.equals("inputstream.adaptive.license_type", true) -> {
                                if (v.equals("clearkey", true)) licHdr["X-ClearKey-Url"] = "1"
                            }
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
    private const val CACHE_V = 10     // cache schema — v2.68: naye workers (plustvapi) + npoint list isi se invalidate
    const val CACHE_IDX = 3   // cache file index (purana Channels.IPTV_SERVER) - users ka purana cache wahi rahe
    private fun cacheFile(c: Context) = File(c.filesDir, "live_channels_v${CACHE_V}_${CACHE_IDX}.json")
    fun saveCache(c: Context, list: List<Channel>) {
        try {
            val arr = JSONArray()
            for (ch in list) arr.put(
                JSONObject().put("id", ch.id).put("name", ch.name).put("logo", ch.logo).put("cat", ch.category)
                    .put("url", ch.url).put("backup", ch.backup).put("hdr", JSONObject(ch.headers)).put("drm", ch.license)
                    .put("lhdr", JSONObject(ch.licenseHeaders)).put("mime", ch.mime).put("tag", ch.tag)
            )
            cacheFile(c).writeText(arr.toString())
        } catch (_: Throwable) {}
    }
    fun loadCache(c: Context): List<Channel> {
        return try {
            val arr = JSONArray(cacheFile(c).readText())
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                val hdr = HashMap<String, String>()
                o.optJSONObject("hdr")?.let { h -> for (k in h.keys()) hdr[k] = h.optString(k) }
                val lhdr = HashMap<String, String>()
                o.optJSONObject("lhdr")?.let { h -> for (k in h.keys()) lhdr[k] = h.optString(k) }
                Channel(o.optString("id"), o.optString("name"), o.optString("logo"), o.optString("cat"),
                    o.optString("url"), o.optString("backup"), hdr, o.optString("drm"), lhdr, o.optString("mime"),
                    o.optString("tag"))
            }.filter { it.url.isNotEmpty() }
        } catch (_: Throwable) { emptyList() }
    }
}

object IptvLogo {
    private val mem = object : LruCache<String, Bitmap>((Runtime.getRuntime().maxMemory() / 16).coerceAtMost(24L shl 20).toInt()) {
        override fun sizeOf(key: String, value: Bitmap) = value.byteCount
    }
    private val exec = Executors.newFixedThreadPool(3)
    private val main = Handler(Looper.getMainLooper())

    /** v2.76 — transport OkHttp (IPTV_HTTP) + okhttp/5.5.1 UA: HttpURLConnection ka TLS
     *  fingerprint + Mi-TV UA kuch logos/sflex-hosted images par WAF trigger karta tha. */
    fun load(iv: ImageView, url: String) {
        iv.tag = url
        mem.get(url)?.let { iv.setImageBitmap(it); return }
        iv.setImageDrawable(null)
        if (url.isEmpty()) return
        exec.submit {
            try {
                if (iv.tag != url) return@submit
                val req = okhttp3.Request.Builder().url(url)
                    .header("User-Agent", IptvNet.TIVIMATE_UA).build()
                IptvNet.IPTV_HTTP.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@submit
                    val data = resp.body?.bytes() ?: return@submit
                    val bm = Thumbs.decodeBytes(data, 220) ?: return@submit
                    mem.put(url, bm)
                    main.post { if (iv.tag == url) iv.setImageBitmap(bm) }
                }
            } catch (_: Throwable) {}
        }
    }
}
