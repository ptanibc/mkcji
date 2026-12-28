package com.rctv.iptv

/**
 * Built-in IPTV sources — YEHI APKI APP KE SERVERS HAIN.
 *
 * Manual "playlist add" option module me HAI HI NAHI (#37 ke mutabiq) —
 * IPTV sirf in servers se channels lega. Agar 3rd server ka URL mile
 * to bas neeche list me ek entry add kar dena — baaki code khud handle karega.
 */
object IptvSourceList {

    // VZY ko Chrome desktop UA chahiye (#EXTVLCOPT me aata hai, wahi use hoga);
    // playlist.php download ke liye ye candidates order me try honge:
    private val DEFAULT_UAS = listOf(
        "TiviMate/6.0.0",
        "VLC/3.0.20 LibVLC/3.0.20",
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36",
        "okhttp/4.12.0"
    )

    val CHROME_UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

    /** TiviMate ka apna UA — user ke device par PROVEN: same playlist TiviMate me chalti hai.
     *  Jio CDN (jiotvpllive.cdn.jio.com — Akamai) non-whitelisted UA par HTTP 403 deta hai,
     *  isliye play ke waqt PEHLE ye UA jayega. */
    const val TIVIMATE_UA = "TiviMate/6.0.0"

    /** PLAY ke waqt ka UA rotation (403 fix): TiviMate UA sabse pehle, phir okhttp, VLC, Chrome.
     *  Player ek UA par 401/403 khaya to agla UA same server par try karega (IptvPlayerManager). */
    val PLAYBACK_UAS = listOf(
        TIVIMATE_UA,
        "okhttp/4.12.0",
        "VLC/3.0.20 LibVLC/3.0.20",
        CHROME_UA
    )

    val SOURCES: List<IptvSource> = listOf(
        IptvSource(
            tag = "ZioTvPlus",
            // SAHI CASING: "Sflex-Jio" (chhota f) — "SFlex-Jio" par panel 404 deta hai
            url = "http://sflex.live/Sflex-Jio/ZioTvPlus.php",
            uaCandidates = DEFAULT_UAS,
            fallbackUrls = listOf("http://sflex.live/SFlex-Jio/ZioTvPlus.php")
        ),
        IptvSource(
            tag = "VZY",
            url = "http://sflex.live/SFlex-Vzy/playlist.php",
            uaCandidates = DEFAULT_UAS,
            fallbackUrls = listOf("http://sflex.live/Sflex-Vzy/playlist.php")
        )
        // 3rd server yahan add hoga:
        // IptvSource(tag = "Server3", url = "http://...", uaCandidates = DEFAULT_UAS)
    )
}
