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
import android.widget.FrameLayout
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

/** One live channel, exactly the data the JioStar+ app feeds its player.
 *  v2.59 — tag = IPTV playlist ka naam (TV channels pe "" — TiviMate-style playlist filter). */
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
    val tag: String = "",
)

/** Ek live TV server: apni channel-list sources (JSON ya M3U — fetch khud pehchan leta hai).
 *  v2.55 — worker = isi server ke channels ka PLAYBACK worker (?id= resolver pehle isi ko
 *  try karta hai, fail to baaki mirrors). Default = PlusTV ka eliteapiyash. */
class LServer(val name: String, val sources: List<String>, val worker: String = Channels.WORKER_PLUS)

/**
 * Live channel sources. 5 servers hain:
 *  - TV tile (server 0..3, chip-switch): JioStar, +PlusTV, InPlex+, JioTV+
 *  - IPTV tile (server 3, alag screen): v2.59 TiviMate-STYLE — user ki APNI playlists
 *    (M3U/Xtream, in-app "+ ADD" ya bot DM /iptv commands) + XMLTV EPG. RC TV ke apne
 *    IPTV channels ZERO — v2.52 ke sflex mirrors bhi removed (rctv-data pe hosted hain).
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
    // v2.70 — TiviMate 6.0 Beta 2 APK decompile: wo APNA koi custom UA NAHI bhejta — sirf
    // "okhttp/5.5.1" (dex me bas yahi string). User ki playlist TiviMate me chalti thi aur
    // RC-TV me nahi kyunki humari chain (VLC → Mi TV → okhttp/4.12.0) me TiviMate wala UA
    // tha hi nahi. Ab okhttp/5.5.1 PEHLE (TiviMate-proven), Mi TV UA HATA (v2.63-proven
    // blocked), VLC/okhttp/Chrome-desktop backup. Fetch + playback dono isi chain se.
    const val DESKTOP_UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
    val IPTV_UAS = listOf("okhttp/5.5.1", "VLC/3.0.21", "okhttp/4.12.0", DESKTOP_UA)
    /** v2.72 (IPTV-only 403 fix) — SIRF IPTV section ki PLAYBACK UA chain. Live TV (worker/
     *  jio / sflex mirror) aur playlist fetch purani IPTV_UAS se hi chalta rahega — untouched.
     *  Live test 2026-12-28: sflex VZY panel 'okhttp' family UA (okhttp/5.5.1, okhttp/4.12.0) ko 403 deta hai
     *  (Chrome/VLC OK), aur
     *  Jio CDN par wo UAs try hi nahi ho rahe the jo chal sakte hain (TiviMate/6.0.0, plaYtv).
     *  Rotation har channel par is poori chain ko try karti hai (LivePlayActivity.iptvUaChain). */
    val IPTV_PLAY_UAS = listOf(
        "okhttp/5.5.1",   // TiviMate dex UA — sflex Zio panel + playlist verified
        DESKTOP_UA,       // Chrome — 3no working apps ka proven UA (v2.69); Zio+VZY panel OK
        "VLC/3.0.21",     // sflex panel verified (VZY playlist okhttp pe 403, VLC pe 200)
        "TiviMate/6.0.0", // rctv module v2.67 ka TiviMate candidate — chain me missing tha
        "okhttp/4.12.0",
        JIO_UA            // Jio official app UA — Akamai pe reject ho sakta hai (v2.69), last
    )
    /** v2.71 — IPTV ka TiviMate-EXACT OkHttp client (TiviMate bhi OkHttp 5.x se playlist +
     *  streams + license sab fetch karta hai — dex-proven). followRedirects + followSslRedirects
     *  default true = http→https cross-protocol bhi auto (getText ka manual redirect yahi tha). */
    val IPTV_HTTP: okhttp3.OkHttpClient = okhttp3.OkHttpClient.Builder()
        .connectTimeout(12, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(25, java.util.concurrent.TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    /** v2.71 — OkHttp GET (IPTV transport): TiviMate ka exact HTTP layer. HttpURLConnection
     *  ka TLS fingerprint kuch panels/CDNs pe reject hota hai — OkHttp browser-jaisa hai. */
    fun getTextOk(url: String, ua: String, timeoutMs: Int = 20_000): String {
        val client = IPTV_HTTP.newBuilder()
            .connectTimeout(12L, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(timeoutMs.toLong(), java.util.concurrent.TimeUnit.SECONDS)
            .build()
        val req = okhttp3.Request.Builder().url(url).header("User-Agent", ua).build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                val body = try { resp.body?.string()?.take(90) } catch (_: Throwable) { null }
                throw java.io.IOException("HTTP ${resp.code}" + if (body.isNullOrEmpty()) "" else " — $body")
            }
            return resp.body?.string() ?: ""
        }
    }
    const val IPTV_SERVER = 3          // SERVERS index — IPTV tile isi ko seedha kholta hai
    const val TV_SERVER_LAST = 2       // TV section ka last index (0..2); IPTV alag section hai
    private const val CACHE_V = 10     // cache schema — v2.68: naye workers (plustvapi) + npoint list isi se invalidate

    // v2.53 — USER ke 3 apps (PlusTV.apk + InPlex.apk + JioTV+ Flutter Drive APK) ke stream
    // workers: ?id=<jio_channel_id> → JSON [{channel_id, mpd_url, cookie(__hdnea__), keyId,
    // key}] — har call pe FRESH token (+PlusTV-jaisa). v2.68 — workers APKs ke dex se DOBARA
    // nikale (asli): +PlusTV ka APNA worker plustvapi.streamxyess (eliteapiyash purana mirror
    // hai — ab bhi zinda, chain me last), InPlex ka inplexapi, Drive APK ka geolive.
    // PLAY ORDER (LivePlayActivity): tab ka APNA worker pehle (3no working APKs ka exact
    // model), phir baaki teen mirrors — auto server switch.
    const val WORKER_PLUS = "https://plustvapi.streamxyess.workers.dev"
    const val WORKER_PLUS_OLD = "https://eliteapiyash.streamxlive.workers.dev"
    const val WORKER_INPLEX = "https://inplexapi.yashishere.workers.dev"
    const val WORKER_GEO = "https://geolive.streamxlive.workers.dev"
    /** v2.68 — resolve chain ka order: apna worker resolveWorker khud pehle lagata hai. */
    val WORKERS_ALL = listOf(WORKER_PLUS, WORKER_INPLEX, WORKER_GEO, WORKER_PLUS_OLD)
    const val JIO_UA = "plaYtv/7.0.8 (Linux;Android 10) ExoPlayerLib/2.11.7"  // Jio LIST API ka UA
    // v2.69 — +PlusTV APK se DECOMPILE karke mila: wo worker-call AUR jio.com playback DONO me
    // ye EXACT Chrome UA bhejti hai (OkHttp interceptor: jio.com → Chrome/150 Pixel 9 + Cookie;
    // worker ?id= request pe bhi yahi UA). InPlex+ APK me bhi plaYtv UA hai hi nahi (per-host
    // UAs: Chrome/TiviMate/SunNXT). RC-TV ka purana Mi-TV/plaYtv UA isi liye ab worker/jio
    // playback me reject ho raha tha (3no apps chale, RC-TV nahi). Ye UA teeno working apps ka
    // PROVEN config hai — Live TV playback isi ko use karega (IPTV apni chain pe hi rahega).
    const val CHROME_UA = "Mozilla/5.0 (Linux; Android 15; Pixel 9) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Mobile Safari/537.36"
    /** v2.69 — worker calls ka shared OkHttp client (+PlusTV APK ka EXACT stack — Chrome UA
     *  resolveWorker me header hota hai). Ek hi client = connection-pool + browser-jaisa TLS. */
    val WORKER_HTTP: okhttp3.OkHttpClient = okhttp3.OkHttpClient.Builder()
        .connectTimeout(12, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(12, java.util.concurrent.TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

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
    // v2.55 — global backup list (942 ch, 890 channel_id, rctv-data global CDN) — teeno
    // TV tabs ka 3rd source; Jio API fail ho to bhi list kabhi khali nahi hoti (v2.53 bug)
    private const val PLUSTV_BACKUP = "https://raw.githubusercontent.com/ptanibc/rctv-data/main/plustv-npoint.json"
    // v2.68 — +PlusTV/InPlex APKs ke andar ka ASLI npoint config (942 ch, live — dono working
    // apps yahi list use karte hain). Jio API 450/geo-block ho to bhi list 100% aayegi —
    // entries me channel_id + key/keyId inline hote hain, playback worker se fresh token.
    private const val NPOINT_APPS = "https://api.npoint.io/3564a6de494bfc2d5d00"
    // v2.53 — GEO_LIVE_URL (list-mode ab 400 "Give a Valid ID" deta hai — worker per-channel
    // ho gaya), JIO_NPOINT_NEW (3564a6de) aur JIO_FALLBACK_URL (plustv-npoint snapshot) REMOVE
    // — purana Live TV user ke 3 apps ke worker-model pe shift (WORKER_* Channels object me).
    private val jioKeysLock = Any()
    private var jioKeys: JSONObject? = null   // {channel_id|norm-naam: {license, name}}
    // v2.57 — AUTO-SYNC: teeno TV tabs ka raw feed SHARED. Ek tab pe fetch safal hua to
    // wahi raw (10 min tak) doosre tabs bhi reuse karte hain — apne worker se map karke.
    // Jio API kisi tab pe fail ho to list kabhi khali nahi hoti (v2.53 bug ka final guard).
    private var jioSharedRaw: List<Pair<JSONObject, Boolean>>? = null   // (raw entry, isApi?)
    private var jioSharedTs = 0L

    val SERVERS = listOf(
        // v2.53 — LIVE TV RESET (user: "Live tv ka bhi purana delete karke ye 3 karo add"):
        // teeno APKs ka combined backend — JioTV+ Flutter (Drive APK) ka getMobileChannelList
        // v3.0→v3.1 channel-list + PlusTV/InPlex/Geo stream workers (?id= → fresh cookie+key,
        // resolver LivePlayActivity me). PURANE SAB REMOVE: JioStar tab (lemajekaat1 worker +
        // npoint 5122554ee81206923fa7), +PlusTV npoints (3564a6de + plustv-npoint.json
        // snapshot), JioTV+ tab (jiotv.json sflex redirectors), GEO_LIVE_URL-as-list.
        // v2.55 — USER: "me 3 app diya tha live tv ke liye, 3 no ke server name dikhao" —
        // teeno APKs ke naam ke TABS. Har tab me wahi channel-list (Jio getMobileChannelList
        // v3.0/v3.1 + npoint 3564a6de (APKs ka asli npoint, live) + plustv-npoint.json global
        // backup) par PLAYBACK WORKER alag = wahi app ka apna stream engine:
        // PlusTV = plustvapi (APK ka apna), InPlex = inplexapi, JioTV+ (Drive APK) = geolive.
        // Resolver pehle tab ka APNA worker try karta hai, fail to baaki TEENO (mirrors) —
        // auto server switch. v2.68 — plustvapi add + npoint teeno tabs pe.
        LServer("PlusTV", listOf(JIO_LIST_V30, JIO_LIST_V31, NPOINT_APPS, PLUSTV_BACKUP)),
        LServer("InPlex", listOf(JIO_LIST_V30, JIO_LIST_V31, NPOINT_APPS, PLUSTV_BACKUP), Channels.WORKER_INPLEX),
        LServer("JioTV+", listOf(JIO_LIST_V30, JIO_LIST_V31, NPOINT_APPS, PLUSTV_BACKUP), Channels.WORKER_GEO),
        // v2.59 — IPTV TiviMate-STYLE (user: "Remove all channels from iptv only and integrate
        // this app features in iptv only" + TiviMate Premium APK reference): IPTV me RC TV ke
        // apne channels ZERO — v2.52 ke sflex VZY/JioTV+ mirrors bhi REMOVE. IPTV tile ab
        // USER-DRIVEN PLAYER hai (TiviMate jaisa "Add playlist" model):
        //  - In-app "+ ADD" dialog (M3U URL ya Xtream host/user/pass) — LiveTvActivity.addDialog
        //  - Bot DM: /iptv add | xtream | epg | del | list | clear — Iptv.kt (getUpdates)
        // Har playlist Channels.fetch/parseM3U pipeline se (groups/logos/headers/license) +
        // XMLTV EPG (card pe "ab chal raha"). Purani sflex mirrors rctv-data repo pe hosted
        // hain agar kabhi wapas chahiye (sflex-vzy.m3u / sflex-jiotvplus.m3u).
        LServer("IPTV", emptyList()),
    )

    // Sources parallel download hote hain (IPTV v2.52 se sirf 2 lists — sflex VZY + JioTV+ mirrors)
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

    /** v2.62 — redirects KHUD follow karo: HttpURLConnection http→https cross-protocol redirect
     *  follow nahi karta (kaafi playlists isi se silently fail hoti thi), aur HTTP error body
     *  reason me return karo (lastNote pe dikhega). */
    fun getText(url: String, ua: String, timeoutMs: Int = 12_000): String {
        var u = url
        repeat(5) {
            val c = URL(u).openConnection() as HttpURLConnection
            c.connectTimeout = timeoutMs; c.readTimeout = timeoutMs
            c.instanceFollowRedirects = false
            c.setRequestProperty("User-Agent", ua)
            val code = c.responseCode
            if (code in 300..399) {
                val loc = c.getHeaderField("Location")
                c.disconnect()
                if (loc.isNullOrEmpty()) throw java.io.IOException("HTTP $code — redirect Location nahi mila")
                u = if (loc.startsWith("http")) loc else java.net.URI(u).resolve(loc).toString()
                return@repeat
            }
            if (code >= 400) {
                val body = try { c.errorStream?.use { it.readBytes().toString(Charsets.UTF_8).take(90) } } catch (_: Throwable) { null }
                c.disconnect()
                throw java.io.IOException("HTTP $code" + if (body.isNullOrEmpty()) "" else " — $body")
            }
            return c.inputStream.use { it.readBytes().toString(Charsets.UTF_8) }
        }
        throw java.io.IOException("bahut saare redirects (5+)")
    }

    /** Purane servers: har source apna future (M3U/JSON fetch() khud pehchan leta hai).
     *  v2.62 — exception ab swallow nahi: Iptv.fetch ka lastNote user ko ASLI wajah dikhayega.
     *  v2.63 — UA CANDIDATES (IPTV_UAS): sflex "Mi TV" UA ko 302→google block karta hai;
     *  VLC UA se 1001 channels. DNS/timeout pe candidates skip (UA se farak nahi padta). */
    private fun fetchStatic(server: LServer): List<Channel> {
        val futures = server.sources.map { s ->
            fetchPool.submit(Callable<List<Channel>> {
                var parsed: List<Channel> = emptyList()
                var lastErr: Throwable? = null
                for (ua in IPTV_UAS) {
                    try {
                        // v2.71 — TiviMate transport: OkHttp (getTextOk), HttpURLConnection nahi
                        val text = getTextOk(s, ua, 20_000)
                        // M3U pehchano (sflex + iptv-org), warna JSON (npoint / workers / jiotv.json)
                        parsed = if (text.contains("#EXTM3U") || text.contains("#EXTINF")) {
                            val filtered = if (s.contains("iptv-org.github.io")) indiaOnly(text) else text
                            parseM3U(filtered)
                        } else parse(text).mapNotNull { map(it, server.worker) }
                        if (parsed.isNotEmpty()) break
                    } catch (e: Throwable) {
                        lastErr = e
                        if (e is java.net.UnknownHostException || e is java.net.SocketTimeoutException) break
                    }
                }
                if (parsed.isEmpty())
                    throw (lastErr ?: java.io.IOException("saare UA try kiye — 0 channels (khali/HTML/redirect)"))
                parsed
            })
        }
        val raw = ArrayList<Channel>()
        for (f in futures) try { raw.addAll(f.get(120, TimeUnit.SECONDS)) } catch (e: Throwable) {
            if (server.sources.size == 1) throw (e.cause ?: e)   // IPTV single-source: wajah upar jaye
        }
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
                try { getText(s, if (s.contains("data.cdn.jio.com")) Channels.JIO_UA else UA) } catch (_: Throwable) { "" }
            })
        }
        val texts = ArrayList<Pair<String, String>>()
        for ((i, f) in futures.withIndex()) {
            try { val t = f.get(25, TimeUnit.SECONDS); if (t.isNotEmpty()) texts.add(urls[i] to t) } catch (_: Throwable) {}
        }
        // v2.44 — worker (cookie-backed) entries pehle process: byId/byName index me worker jeete,
        // npoint mirror/snapshot sirf gaps bharte hain
        texts.sortByDescending { it.first.contains("streamxlive.workers.dev") }
        val apiRaw = ArrayList<JSONObject>()
        val fbRaw = ArrayList<JSONObject>()
        for ((s, t) in texts) {
            if (t.contains("#EXTM3U") || t.contains("#EXTINF")) continue
            if (s.contains("getMobileChannelList")) apiRaw.addAll(parse(t)) else fbRaw.addAll(parse(t))
        }
        if (apiRaw.isNotEmpty() || fbRaw.isNotEmpty()) {
            jioSharedRaw = apiRaw.map { it to true } + fbRaw.map { it to false }
            jioSharedTs = System.currentTimeMillis()
        } else if (jioSharedRaw != null && System.currentTimeMillis() - jioSharedTs < 10 * 60_000L) {
            // fetch fail — doosre tab ka shared raw reuse (AUTO-SYNC)
            for ((o, isApi) in jioSharedRaw!!) { if (isApi) apiRaw.add(o) else fbRaw.add(o) }
        }
        val api = ArrayList<Channel>()
        val fb = ArrayList<Channel>()
        for (o in apiRaw) map(o, server.worker)?.let { api.add(it) }
        for (o in fbRaw) map(o, server.worker)?.let { fb.add(it) }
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

    private fun map(o: JSONObject, worker: String): Channel? {
        val name = o.optString("name").ifEmpty { o.optString("channel_name") }
            .ifEmpty { o.optString("channelName") }.trim()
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
        // v2.53/v2.54 — PlusTV/InPlex/Drive-APK model: playback WORKER (?id=<jio_channel_id>)
        // se — play-resolver (LivePlayActivity) har call pe fresh __hdnea__ cookie + clearkey
        // laata hai. Original URL (full-https ya relative /bpk-tv catchup) BACKUP ke roop me
        // zinda rehta hai — resolver fail ho to wahi chalega.
        // v2.54 FIX: Jio API v3.0/v3.1 ke fields MIXED hain — snake (channel_id) + camel
        // (channelId) dono (Drive-APK Flutter strings me dono mile). v2.53 sirf snake padhta
        // tha → cid khali → map() null → POORI LIST EMPTY. Ab dono styles + cid ho to HAR
        // entry (backup-npoint entries bhi) worker-URL pe jati hai (fresh tokens).
        val cid = o.optString("channel_id").takeIf { it.isNotEmpty() && it != "null" }
            ?: o.optString("channelId").takeIf { it.isNotEmpty() && it != "null" } ?: ""
        var bak = o.optString("url_backup").takeIf { it.isNotEmpty() && it != "null" } ?: ""
        if (cid.isNotEmpty()) {
            if (raw.isEmpty() || raw.startsWith("/")) {
                if (raw.startsWith("/")) bak = JIO_CATCHUP + raw
            } else {
                bak = raw   // npoint/static entries ka tokenless URL backup bana
            }
            raw = worker + "?id=" + cid
        } else if (raw.isEmpty() || raw.startsWith("/")) {
            if (raw.startsWith("/")) raw = JIO_CATCHUP + raw
            else return null
        }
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
            ?: o.optString("channel_logo").takeIf { it.isNotEmpty() && it != "null" }
            ?: o.optString("channel_logo_url").takeIf { it.isNotEmpty() && it != "null" }
            ?: o.optString("channelLogo").takeIf { it.isNotEmpty() && it != "null" }
            ?: o.optString("channel_image").takeIf { it.isNotEmpty() && it != "null" }
            ?: o.optString("channel_img").takeIf { it.isNotEmpty() && it != "null" } ?: ""
        val mime = guessMime(raw)
        // Worker URLs (?id=) ka mime RESOLVE ke baad lagta hai (LivePlayActivity) — list-time
        // pe "" rehta hai. Direct .mpd entries (backup/edge cases) ke liye clearkey
        // jiotv-keys-byid se (channel_id pehle, phir naam).
        var license = buildLicense(o)
        // v2.57 — mime gate hata: worker-URL entries (mime "") ko bhi clearkey PREFILL karo
        // (jiotv-keys-byid) — warna resolve fail hone par backup bina-license jata tha
        // (ERROR_DRM_NO_LICENSE, Colors HD wala case)
        if (license.isEmpty()) license = jioKeyFor(cid, name)
        return Channel(o.optString("id").ifEmpty { cid }, name, logo,
            guessCategory(o, name), raw, bak, headers, license, emptyMap(), mime)
    }

    /** JioTV clearkey lookup (v2.42): jiotv-keys-byid.json — keys = channel_id + normalized naam.
     *  Ek hi baar lazy fetch, phir memory (har channel pe network nahi).
     *  v2.57 — PUBLIC: LivePlayActivity ka resolve-worker fallback bhi isi ko use karta hai. */
    fun jioKeyFor(id: String, name: String): String {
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

    private val CAT_FIELDS = listOf("group", "category", "cat", "channel_genre", "genre", "type", "language", "categoryName")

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
                    .put("lhdr", JSONObject(ch.licenseHeaders)).put("mime", ch.mime).put("tag", ch.tag)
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
                    o.optString("url"), o.optString("backup"), hdr, o.optString("drm"), lhdr, o.optString("mime"),
                    o.optString("tag"))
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
    private lateinit var btnRemovePls: TextView
    private var cards: ChannelAdapter? = null
    private var all: List<Channel> = emptyList()
    private var cat = "All"
    private var cur = 0
    // v2.59 — IPTV TiviMate-style: saare playlists ke channels (tag = playlist name)
    private var iptvMaster: List<Channel> = emptyList()
    // v2.60 — TiviMate EPG guide (IPTV screen ka poora UI)
    private lateinit var guideBox: FrameLayout
    private var guide: IptvGuide? = null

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
        btnRemovePls = findViewById(R.id.btnRemovePls)
        btnRemovePls.setOnClickListener { removeDialog() }
        grid.itemAnimator = null
        grid.layoutManager = GridLayoutManager(this, 5)
        cards = ChannelAdapter({ list, i -> open(list, i) }, { App.inst.prefs.tvFavs }, { ch -> toggleFav(ch) })
        grid.adapter = cards
        btnRetry.setOnClickListener {
            // v2.59 — IPTV me playlist nahi hai to Retry button = "+ ADD PLAYLIST" dialog
            if (cur == Channels.IPTV_SERVER && Iptv.lists(this).isEmpty()) addDialog() else reload()
        }
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) { applyFilter() }
        })
        // IPTV tile Channels.IPTV_SERVER bhejta hai; TV tile prefs (0..TV_SERVER_LAST) use karta hai
        cur = if (intent.hasExtra("server")) intent.getIntExtra("server", 0).coerceIn(0, Channels.SERVERS.lastIndex)
              else App.inst.prefs.tvServer.coerceIn(0, Channels.TV_SERVER_LAST)
        val isIptv = cur == Channels.IPTV_SERVER
        // v2.60 — TiviMate EPG guide (IPTV ka poora UI: sidebar + preview + timeline grid)
        guideBox = findViewById(R.id.guideBox)
        if (isIptv) {
            guide = IptvGuide(this, { ch -> playFromGuide(ch) }, { addDialog() }, { guideSearchDialog() }, { removeDialog() })
            guideBox.addView(guide!!.view())
        }
        applySectionUI(isIptv)
        // v2.59 — IPTV (TiviMate-style): playlist na ho to purana cache bhi NA dikhao
        // (purane removed channels) — fresh reload + empty-state instructions
        if (isIptv) Iptv.onEpg = { cards?.notifyDataSetChanged(); guide?.refreshEpg() }   // EPG aate hi refresh
        val cached = if (isIptv && Iptv.lists(this).isEmpty()) emptyList() else Channels.loadCache(this, cur)
        if (isIptv) iptvMaster = cached
        if (cached.isNotEmpty()) {
            all = if (isIptv) iptvFilter() else cached
            afterData()
            if (!isIptv) grid.post { grid.getChildAt(0)?.requestFocus() }
        } else {
            loading.visibility = View.VISIBLE
            buildServerRow()
        }
        reload()
    }

    /** v2.60 — TV tabs = purana grid UI; IPTV = TiviMate guide full-screen. */
    private fun applySectionUI(isIptv: Boolean) {
        val tvViews = if (isIptv) View.GONE else View.VISIBLE
        grid.visibility = tvViews
        serverRow.visibility = tvViews
        chipsRow.visibility = tvViews
        // guideBox: IPTV me dikhao (playlist na ho to reload/iptvEmpty GONE kar dete hain)
        if (isIptv) guideBox.visibility = View.VISIBLE else guideBox.visibility = View.GONE
    }

    private fun reload() {
        loading.visibility = View.VISIBLE
        emptyBox.visibility = View.GONE
        val isIptv = cur == Channels.IPTV_SERVER
        App.inst.io.launch {
            // v2.59 — IPTV: pehle bot ke naye /iptv commands (chhota poll), phir playlists fetch
            if (isIptv) Iptv.pull(this@LiveTvActivity)
            val list = try {
                if (isIptv) Iptv.fetch(this@LiveTvActivity) else Channels.fetch(Channels.SERVERS[cur])
            } catch (_: Throwable) { emptyList() }
            // v2.68 — AUTO SERVER SWITCH (list-level): is server ki list khali aayi to baaki
            // TV servers khud try karo — jahan se list aayi wahi tab ban jata hai (chip bhi
            // ghumta hai). User ko manually server switch nahi karna padta.
            var effList = list
            var autoTo = -1
            if (!isIptv && list.isEmpty()) {
                for (i in 0..Channels.TV_SERVER_LAST) {
                    if (i == cur) continue
                    val l2 = try { Channels.fetch(Channels.SERVERS[i]) } catch (_: Throwable) { emptyList() }
                    if (l2.isNotEmpty()) { Channels.saveCache(this@LiveTvActivity, i, l2); autoTo = i; effList = l2; break }
                }
            }
            if (isIptv && effList.isNotEmpty()) Iptv.epgEnsure(this@LiveTvActivity, effList)
            runOnUiThread {
                loading.visibility = View.GONE
                if (autoTo >= 0) {
                    cur = autoTo
                    App.inst.prefs.tvServer = autoTo
                    cat = "All"
                }
                if (effList.isNotEmpty()) {
                    Channels.saveCache(this@LiveTvActivity, cur, effList)
                    if (isIptv) App.inst.prefs.tvIptvCount = effList.size
                    else App.inst.prefs.tvCount = effList.size
                    if (isIptv) iptvMaster = effList
                    all = if (isIptv) iptvFilter() else effList
                    afterData()
                    if (autoTo >= 0) {
                        // v2.68 — auto-switch hua to user ko bata do (kaunsa server laya list)
                        android.widget.Toast.makeText(this@LiveTvActivity,
                            "Server auto-switch → ${Channels.SERVERS[autoTo].name} (${effList.size} channels)",
                            android.widget.Toast.LENGTH_SHORT).show()
                    }
                    if (isIptv) guideBox.visibility = View.VISIBLE
                    if (!search.hasFocus() && !isIptv) grid.post { grid.getChildAt(0)?.requestFocus() }
                } else if (all.isEmpty() || (isIptv && Iptv.lists(this@LiveTvActivity).isEmpty())) {
                    if (isIptv) {
                        // v2.61 — playlists remove ho gayi to stale channels bhi hatao (warna purani
                        // list dikh_te rahegi aur lagta hai remove fail hua)
                        if (Iptv.lists(this@LiveTvActivity).isEmpty() && iptvMaster.isNotEmpty()) {
                            iptvMaster = emptyList()
                            all = emptyList()
                            afterData()
                        }
                        guideBox.visibility = View.GONE   // playlist nahi / fetch fail — instructions dikhao
                        iptvEmpty()
                    } else {
                        empty.text = "Channel list nahi aayi — internet check karke dobara try karo"
                        btnRetry.visibility = View.VISIBLE
                        emptyBox.visibility = View.VISIBLE
                        btnRetry.requestFocus()
                    }
                }
            }
        }
    }

    private fun afterData() {
        buildServerRow()
        buildChips()
        if (cur == Channels.IPTV_SERVER && guide != null) guide!!.setData(iptvMaster)   // v2.60 guide refresh
        applyFilter()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun buildServerRow() {
        serverRow.removeAllViews()
        if (cur == Channels.IPTV_SERVER) {
            // v2.59 — TiviMate-style playlist switcher: "All" + har playlist + "+ ADD" chip
            val lbl = TextView(this)
            lbl.text = "Playlists:"
            lbl.textSize = 12f
            lbl.setTypeface(lbl.typeface, Typeface.BOLD)
            Fonts.apply(lbl)
            lbl.setTextColor(0x88FFFFFF.toInt())
            lbl.setPadding(0, dp(6), dp(8), dp(6))
            lbl.gravity = Gravity.CENTER_VERTICAL
            serverRow.addView(lbl)
            val curTag = App.inst.prefs.iptvTag
            val entries = listOf("All" to "") + Iptv.lists(this).map { it.name to it.name }
            for ((nm, tag) in entries) {
                val chip = TextView(this)
                chip.text = if (tag == curTag) "● $nm" else nm
                chip.textSize = 12f
                chip.setTypeface(chip.typeface, Typeface.BOLD)
                Fonts.apply(chip)
                chip.setBackgroundResource(R.drawable.chip_bg)
                chip.setPadding(dp(14), dp(6), dp(16), dp(6))
                chip.gravity = Gravity.CENTER_VERTICAL
                chip.isFocusable = true; chip.isClickable = true
                chip.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { marginEnd = dp(10) }
                Focus.grow(chip, 1.06f)
                chip.setOnClickListener { selectPls(tag) }
                chip.setTextColor(if (tag == curTag) 0xFF00D2FF.toInt() else 0xFFFFFFFF.toInt())
                serverRow.addView(chip)
            }
            val add = TextView(this)
            add.text = "+ ADD"
            add.textSize = 12f
            add.setTypeface(add.typeface, Typeface.BOLD)
            Fonts.apply(add)
            add.setBackgroundResource(R.drawable.chip_bg)
            add.setPadding(dp(14), dp(6), dp(16), dp(6))
            add.gravity = Gravity.CENTER_VERTICAL
            add.isFocusable = true; add.isClickable = true
            add.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { marginEnd = dp(10) }
            Focus.grow(add, 1.06f)
            add.setOnClickListener { addDialog() }
            add.setTextColor(0xFFFFD54A.toInt())
            serverRow.addView(add)
            return
        }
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
        // v2.60 — IPTV: guide apna sidebar/search filter khud chalata hai (grid ops skip)
        if (cur == Channels.IPTV_SERVER) {
            guide?.search(search.text.toString())
            sub.text = "${guide?.currentList()?.size ?: 0} channels · IPTV (TiviMate guide)"
            return
        }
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

    // ---------------- v2.59 — IPTV TiviMate-style playlists ----------------

    /** Selected playlist ("" = All) ke channels — chips row ka filter. */
    private fun iptvFilter(): List<Channel> {
        val t = App.inst.prefs.iptvTag
        if (t.isEmpty() || iptvMaster.isEmpty()) return iptvMaster
        val f = iptvMaster.filter { it.tag == t }
        return if (f.isEmpty()) iptvMaster else f
    }

    private fun selectPls(tag: String) {
        App.inst.prefs.iptvTag = tag
        all = iptvFilter()
        afterData()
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
            val reply = Iptv.handle(this@LiveTvActivity, cmd)
            runOnUiThread {
                android.widget.Toast.makeText(this@LiveTvActivity, reply, android.widget.Toast.LENGTH_LONG).show()
                reload()
            }
        }
    }

    private fun open(list: List<Channel>, index: Int) {
        LivePlayActivity.queue = list
        // section bhi bhejo — player ka retry isi section ke servers me dhoondhta hai
        startActivity(Intent(this, LivePlayActivity::class.java).putExtra("index", index).putExtra("server", cur))
    }

    /** v2.60 — guide me row click → TiviMate player (guide ki filtered list ke saath). */
    private fun playFromGuide(ch: Channel) {
        val list = guide?.currentList() ?: return
        val i = list.indexOfFirst { it.url == ch.url && it.name == ch.name }
        if (i >= 0) open(list, i)
    }

    /** v2.60 — guide ka Search row: TV-keyboard dialog → guide filter. */
    private fun guideSearchDialog() {
        val et = EditText(this)
        et.hint = "Channel ka naam…"
        et.setSingleLine(true)
        android.app.AlertDialog.Builder(this)
            .setTitle("Channel dhundo")
            .setView(et)
            .setPositiveButton("Search") { _, _ -> guide?.search(et.text.toString()) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onPause() {
        super.onPause()
        guide?.pause()   // preview player release (TiviGuide)
    }

    override fun onResume() {
        super.onResume()
        guide?.resume()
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
        // v2.59 — IPTV: group + EPG "ab chal raha" (title + next); TV channels: sirf group
        h.cat.text = Iptv.cardCat(ch)
        h.fav.visibility = if (favs().contains(ch.name.lowercase().trim())) View.VISIBLE else View.GONE
        h.itemView.setOnClickListener { _ -> click(items, i) }
        h.itemView.setOnLongClickListener { toggle(ch); true }
    }
}
