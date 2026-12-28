package com.rctv.iptv

/**
 * Built-in IPTV sources — YEHI APKI APP KE SERVERS HAIN.
 *
 * Manual "playlist add" option module me HAI HI NAHI (#37 ke mutabiq) —
 * IPTV sirf in servers se channels lega. Agar 3rd server ka URL mile
 * to bas neeche list me ek entry add kar dena — baaki code khud handle karega.
 */
object IptvSourceList {

    val CHROME_UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

    // Playlist download ke UA candidates — VLC sabse pehle (repo v2.63 diagnosis: sflex
    // "Mi TV"-style UA ko 302→google block karta hai; VLC UA pe playlists verified),
    // phir okhttp/5.5.1 (TiviMate ka ASLI UA — dex se nikala) aur baaki:
    private val DEFAULT_UAS = listOf(
        "VLC/3.0.21",
        "okhttp/5.5.1",
        "okhttp/4.12.0",
        CHROME_UA,
        "TiviMate/6.0.0"
    )

    /** Jio ka official app UA — Jio CDN ke liye repo v2.53 se known-good (PlusTV/InPlex/
     *  JioTV+ apps isi se chalte hain). */
    const val JIO_UA = "plaYtv/7.0.8 (Linux;Android 10) ExoPlayerLib/2.11.7"

    /** TiviMate ke APK dex me sirf "okhttp/5.5.1" milta hai — TiviMate apna koi custom
     *  UA string NAHI rakhta, OkHttp ka default UA bhejta hai. Yani CDN whitelist me
     *  "TiviMate/6.0.0" nahi, "okhttp/5.5.1" whitelisted hai (user ke device par aaj bhi
     *  proven). */
    const val TIVIMATE_REAL_UA = "okhttp/5.5.1"

    /** PLAY ke waqt ka UA rotation (403 fix v2.67):
     *  1. okhttp/5.5.1   — TiviMate jo aaj user ke device par inhi streams ko chala raha hai
     *  2. plaYtv/7.0.8   — Jio official app UA (PlusTV/InPlex/JioTV+ 3 apps isi se chalte)
     *  3. okhttp/4.12.0  — OkHttp family fallback
     *  4. VLC/3.0.21     — repo v2.63 se verified sflex UA
     *  5. Chrome         — panel whitelist
     *  Player 401/403 khaya to SAME server par agla UA, phir agla server (IptvPlayerManager). */
    val PLAYBACK_UAS = listOf(
        TIVIMATE_REAL_UA,
        JIO_UA,
        "okhttp/4.12.0",
        "VLC/3.0.21",
        CHROME_UA,
        "TiviMate/6.0.0"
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
