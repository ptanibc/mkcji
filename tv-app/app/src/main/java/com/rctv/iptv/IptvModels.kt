package com.rctv.iptv

/**
 * IPTV module ke data models.
 *
 * Har channel ke paas [streams] hoti hai — ordered failover chain.
 * Same channel agar multiple servers par milta hai (ZioTvPlus / VZY / future 3rd server),
 * to player ek fail hua to auto next server par switch kar deta hai (IptvPlayerManager).
 */

enum class ManifestType { DASH, HLS, AUTO }

enum class DrmType { NONE, CLEARKEY, WIDEVINE }

/** Ek server ka ek stream entry (ek channel ek server par = 1 StreamSpec). */
data class StreamSpec(
    val url: String,
    val manifestType: ManifestType = ManifestType.AUTO,
    val drmType: DrmType = DrmType.NONE,
    /** ClearKey: keys JSON endpoint (sflex.live/keylicense/<id>) ya Widevine: license server URL */
    val licenseUrl: String? = null,
    /** Kodi license_key pipe-format se parse kiye gaye headers, e.g. Content-Type=application/octet-stream */
    val licenseHeaders: Map<String, String> = emptyMap(),
    /** #EXTVLCOPT:http-user-agent se aaya per-channel UA (VZY ko Chrome UA chahiye) */
    val userAgent: String? = null,
    val referrer: String? = null,
    /** kis server se aaya — "ZioTvPlus" / "VZY" / custom */
    val serverTag: String
) {
    val manifestResolved: ManifestType
        get() = when (manifestType) {
            ManifestType.AUTO -> when {
                url.substringBefore('?', "").endsWith(".mpd") -> ManifestType.DASH
                url.substringBefore('?', "").endsWith(".m3u8") -> ManifestType.HLS
                else -> ManifestType.AUTO
            }
            else -> manifestType
        }

    /** Channel-id jo ClearKey license endpoint resolve karne me kaam aayega. */
    val clearKeyChannelHint: String?
        get() = drmType.takeIf { it == DrmType.CLEARKEY }?.let {
            licenseUrl?.substringAfterLast('/')?.substringBefore('?')
        }
}

/** Ek channel — multiple servers ke streams ke saath. */
data class IptvChannel(
    val name: String,
    val tvgId: String,
    val logo: String,
    val group: String,
    /** Ordered failover chain: index 0 = preferred server */
    val streams: List<StreamSpec>
) {
    val primaryServer: String get() = streams.firstOrNull()?.serverTag ?: "-"
    val serverCount: Int get() = streams.size
}

/** Built-in playlist source (user apni playlist add NAHI kar sakta — #37 ke mutabiq). */
data class IptvSource(
    val tag: String,
    val url: String,
    /** Panel kabhi kabhi UA whitelist karta hai — ye order me try karenge */
    val uaCandidates: List<String>,
    /** Agar primary URL 404 de (panel URL-casing flaky) to ye order me try honge */
    val fallbackUrls: List<String> = emptyList()
)
