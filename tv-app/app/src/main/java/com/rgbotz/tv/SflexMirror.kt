package com.rgbotz.tv

import android.content.Context
import com.rctv.iptv.DrmType
import com.rctv.iptv.IptvRepository
import com.rctv.iptv.ManifestType
import com.rctv.iptv.M3uParser

/**
 * v2.67 — SFLEX MIRROR: Live TV playback ka naya fallback.
 *
 * KYUN ZAROORI: PlusTV/InPlex/JioTV+ (Drive APK) teeno ka stream engine Cloudflare
 * workers hai (eliteapiyash / inplexapi / geolive — ?id=<jio_id> → fresh mpd+cookie+key).
 * 2026-12-28 se worker ka INTERNAL Jio call fail ho raha hai ("URL Extraction Failed"
 * HTTP 500) — Jio ne Cloudflare/datacenter IPs ko jiotv APIs se block kar diya. Isliye
 * Live TV ke SARE channels ek saath dead ho gaye (user: "sare server sab acche se chal
 * re the ab ni chal rahe").
 *
 * FIX: sflex.live redirector (TiviMate isi ko use karta hai — user ke device par PROVEN):
 *   http://sflex.live/Sflex-Jio/<panel_id>/manifest.mpd|m3u8  → 302 fresh __hdnea__ token
 *   http://sflex.live/keylicense/<panel_id>                   → ClearKey keys JSON
 * Panel id-space (300000-style) Jio API id-space (1132-style) se ALAG hai — isliye
 * mirror NAME-MATCH se hota hai. Playlist parse IPTV module (com.rctv.iptv) ke
 * repository se REUSE: 1001 channels, 6-ghante WorkManager auto-sync, file cache —
 * yahan koi doosra fetch/parser code nahi.
 *
 * Output LivePlayActivity ke existing ClearKey-URL protocol par chalta hai:
 *   license = keylicense URL + licenseHeaders["X-ClearKey-Url"]="1"
 *   → play() keys JSON fetch karke InlineClearKey DRM lagata hai (TiviMate-style).
 */
object SflexMirror {

    /**
     * Live TV channel ke naam ka sflex mirror entry. null = sflex par nahi mila
     * (ya playlist fetch fail — tab purana worker chain chalta rahega).
     * BLOCKING fetch kar sakta hai — background dispatcher par hi bulao (App.inst.io).
     */
    fun find(context: Context, name: String): Channel? {
        val repo = IptvRepository.get(context)
        var chans = repo.cachedChannels()
        if (chans.isEmpty()) {
            try { repo.refreshNow() } catch (_: Throwable) { }
            chans = repo.cachedChannels()
        }
        if (chans.isEmpty()) return null
        val norm = M3uParser.normalize(name)
        if (norm.isEmpty()) return null
        val ic = chans.firstOrNull { M3uParser.normalize(it.name) == norm } ?: return null
        val s = ic.streams.firstOrNull() ?: return null
        if (!s.url.startsWith("http")) return null

        var license = s.licenseUrl ?: ""
        val licHeaders = HashMap<String, String>()
        when (s.drmType) {
            DrmType.CLEARKEY -> if (license.startsWith("http")) {
                // LivePlayActivity ka ClearKey-URL path — keys play se pehle fetch hoti hain
                licHeaders["X-ClearKey-Url"] = "1"
            } else license = ""
            DrmType.WIDEVINE -> licHeaders.putAll(s.licenseHeaders)
            DrmType.NONE -> license = ""
        }

        val mime = when (s.manifestResolved) {
            ManifestType.DASH -> "mpd"
            ManifestType.HLS -> "hls"
            else -> when {
                s.url.substringBefore('?').endsWith(".mpd") -> "mpd"
                s.url.substringBefore('?').endsWith(".m3u8") -> "hls"
                else -> ""
            }
        }
        // id="" (sflex panel ids Jio ids nahi hain — freshRetry/crossServer id-match use
        // karta hai, isliye jhooti id dena risky), tag="sflex" (UI badge ke liye).
        return Channel("", ic.name, ic.logo, ic.group, s.url, "",
            HashMap<String, String>(), license, licHeaders, mime, "sflex")
    }
}
