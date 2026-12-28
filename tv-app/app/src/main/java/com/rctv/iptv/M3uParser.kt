package com.rctv.iptv

import java.util.regex.Pattern

/**
 * M3U parser jo DONO panel formats parse karta hai:
 *
 *  - ZioTvPlus: #KODIPROP:inputstream.adaptive.license_type=clearkey + license_key=http://sflex.live/keylicense/<id>
 *  - VZY:       #EXTVLCOPT:http-user-agent=Chrome-UA + license_type=com.widevine.alpha
 *               + license_key=http://.../widevine.php?id=<id>|Content-Type=application/octet-stream
 *
 * Kodi license_key ka pipe-format: "URL|Header1=v1|Header2=v2" —
 * split regex HD-STREAM reference app jaisa hi hai (sirf key=value par todna).
 */
object M3uParser {

    private val ATTR_NAMES = listOf("tvg-id", "tvg-name", "tvg-logo", "group-title", "tvg-language")

    private fun attrRegex(name: String) = Pattern.compile("""$name="([^"]*)"""")

    // "URL|k=v|k2=v2" -> URL + headers  (sirf tab jahan key= shuru hota hai)
    private val PIPE_SPLIT = Pattern.compile("""\|(?=[a-zA-Z0-9_-]+=)""")
    private val KODIPROP = Pattern.compile("""#KODIPROP:([^=]+)=(.*)""")
    private val VLCOPT = Pattern.compile("""#EXTVLCOPT:([^=]+)=(.*)""")

    fun parse(m3uText: String, serverTag: String): List<IptvChannel> {
        val out = ArrayList<IptvChannel>()
        var pendingName = ""
        var pendingId = ""
        var pendingLogo = ""
        var pendingGroup = ""
        var pendingUa: String? = null
        var pendingReferrer: String? = null
        var pendingManifest = ManifestType.AUTO
        var pendingDrm = DrmType.NONE
        var pendingLicenseUrl: String? = null
        var pendingLicenseHeaders: Map<String, String> = emptyMap()

        fun resetPending() {
            pendingName = ""; pendingId = ""; pendingLogo = ""; pendingGroup = ""
            pendingUa = null; pendingReferrer = null
            pendingManifest = ManifestType.AUTO
            pendingDrm = DrmType.NONE
            pendingLicenseUrl = null
            pendingLicenseHeaders = emptyMap()
        }

        fun flush(url: String) {
            val cleanUrl = url.trim()
            if (cleanUrl.isEmpty() || !cleanUrl.startsWith("http")) return
            if (pendingName.isEmpty()) pendingName = cleanUrl.substringAfterLast('/').substringBefore('?')
            if (pendingGroup.isEmpty()) pendingGroup = "Other"
            val spec = StreamSpec(
                url = cleanUrl,
                manifestType = pendingManifest,
                drmType = pendingDrm,
                licenseUrl = pendingLicenseUrl,
                licenseHeaders = pendingLicenseHeaders,
                // 403 FIX: default UA yahan SET NAHI karte — null rehne do, player
                // PLAYBACK_UAS rotation (TiviMate UA pehle) lagayega. Pehle Chrome UA
                // hard-default tha jisse Jio CDN (Akamai) 403 de raha tha.
                userAgent = pendingUa,
                referrer = pendingReferrer,
                serverTag = serverTag
            )
            // merge: same naam ka channel pehle se hai to stream chain me add karo (auto-switch!)
            val norm = normalize(pendingName)
            val existing = out.indexOfFirst { normalize(it.name) == norm }
            if (existing >= 0) {
                val old = out[existing]
                out[existing] = old.copy(streams = old.streams + spec)
            } else {
                out.add(
                    IptvChannel(
                        name = pendingName, tvgId = pendingId,
                        logo = pendingLogo, group = pendingGroup,
                        streams = listOf(spec)
                    )
                )
            }
            resetPending()
        }

        m3uText.lineSequence().forEach { raw ->
            val line = raw.trim()
            when {
                line.startsWith("#EXTINF") -> {
                    val nameIdx = line.lastIndexOf(',')
                    if (nameIdx >= 0) pendingName = line.substring(nameIdx + 1).trim()
                    for (a in ATTR_NAMES) {
                        val m = attrRegex(a).matcher(line)
                        if (m.find()) {
                            when (a) {
                                "tvg-id" -> pendingId = m.group(1) ?: ""
                                "tvg-logo" -> pendingLogo = m.group(1) ?: ""
                                "group-title" -> pendingGroup = (m.group(1) ?: "").trim()
                                "tvg-name" -> if (pendingName.isEmpty()) pendingName = m.group(1) ?: ""
                            }
                        }
                    }
                }
                line.startsWith("#KODIPROP:") -> {
                    val m = KODIPROP.matcher(line)
                    if (m.find()) {
                        val key = (m.group(1) ?: "").trim()
                        val value = (m.group(2) ?: "").trim()
                        when (key) {
                            "inputstream.adaptive.manifest_type" ->
                                pendingManifest = when (value.lowercase()) {
                                    "mpd", "dash" -> ManifestType.DASH
                                    "hls", "m3u8" -> ManifestType.HLS
                                    else -> ManifestType.AUTO
                                }
                            "inputstream.adaptive.license_type" ->
                                pendingDrm = when {
                                    value.contains("clearkey", true) -> DrmType.CLEARKEY
                                    value.contains("widevine", true) -> DrmType.WIDEVINE
                                    else -> pendingDrm
                                }
                            "inputstream.adaptive.license_key", "inputstream.adaptive.license_url" ->
                                parseLicenseKey(value)?.let { (u, h) ->
                                    pendingLicenseUrl = u
                                    pendingLicenseHeaders = h
                                }
                        }
                    }
                }
                line.startsWith("#EXTVLCOPT:") -> {
                    val m = VLCOPT.matcher(line)
                    if (m.find()) {
                        when ((m.group(1) ?: "").trim().lowercase()) {
                            "http-user-agent" -> pendingUa = m.group(2)?.trim()
                            "http-referrer", "http-referer" -> pendingReferrer = m.group(2)?.trim()
                        }
                    }
                }
                line.startsWith("#EXTGRP:") ->
                    if (pendingGroup.isEmpty()) pendingGroup = line.removePrefix("#EXTGRP:").trim()
                line.startsWith("#") || line.isEmpty() -> { /* ignore */ }
                else -> flush(line)
            }
        }
        return out
    }

    /** "URL|k=v|..." -> (URL, headers) — aur "URL&license_type=..." variant bhi handle */
    private fun parseLicenseKey(value: String): Pair<String, Map<String, String>>? {
        if (value.isBlank()) return null
        val parts = PIPE_SPLIT.split(value)
        val url = parts[0].trim()
        val headers = LinkedHashMap<String, String>()
        for (i in 1 until parts.size) {
            val p = parts[i]
            val eq = p.indexOf('=')
            if (eq > 0) headers[p.substring(0, eq).trim()] = p.substring(eq + 1).trim()
        }
        return url to headers
    }

    fun normalize(name: String): String =
        name.lowercase().replace(Regex("[^a-z0-9\\u0900-\\u097F]"), "")
}
