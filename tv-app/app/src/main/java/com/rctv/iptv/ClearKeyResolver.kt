package com.rctv.iptv

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * CLEARKEY RESOLVER — BLANK SCREEN KA ASLI FIX.
 *
 * Problem: RC TV screenshot me error tha:
 *   "Crypto key not available: ERROR_DRM_NO_LICENSE"
 * Matlab player ClearKey CDM start karta tha lekin license keys kabhi load nahi karta tha
 * (sflex.live/keylicense/<channelId> endpoint ko call hi nahi karta tha) -> video decrypt
 * nahi hoti -> blank/black screen.
 *
 * Fix: channel play se PEHLE keys JSON fetch karo aur ExoPlayer ke
 * LocalMediaDrmCallback me inject karo (official Media3 way — androidx.media3 issue #1208).
 *
 * Response format (verified live):
 * {
 *   "status": "success", "channel": "DD News", "channel_id": 300005,
 *   "keys": [ {"kty":"oct","k":"<base64url>","kid":"<base64url>"}, ... ],
 *   "type": "temporary"
 * }
 */
object ClearKeyResolver {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    // channelHint -> (fetchedAtMs, jsonBytes)
    private val cache = ConcurrentHashMap<String, Pair<Long, ByteArray>>()
    private val TTL_MS = 60L * 60 * 1000  // keys 1 ghante tak cache

    /** Blocking call — PLAYER BACKGROUND THREAD PAR HOKARE BULAYE, main thread par kabhi nahi. */
    @Synchronized
    fun fetchKeyJson(licenseUrl: String, userAgent: String, forceRefresh: Boolean = false): ByteArray? {
        val hint = licenseUrl.substringAfterLast('/').substringBefore('?')
        val cached = cache[hint]
        if (!forceRefresh && cached != null && System.currentTimeMillis() - cached.first < TTL_MS) {
            return cached.second
        }
        repeat(2) { attempt ->
            try {
                val req = Request.Builder()
                    .url(licenseUrl)
                    .header("User-Agent", userAgent)
                    .header("Accept", "*/*")
                    .get()
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use
                    val body = resp.body?.bytes() ?: return@use
                    if (body.size > 8 && String(body, 0, 64).contains("keys")) {
                        cache[hint] = System.currentTimeMillis() to body
                        return body
                    }
                }
            } catch (e: Exception) {
                android.util.Log.w("IptvClearKey", "key fetch fail (attempt $attempt) $licenseUrl", e)
            }
            // retry ke pehle thoda wait
            if (attempt == 0) try { Thread.sleep(700) } catch (_: InterruptedException) {}
        }
        // purana cache fallback (behtar than crash/blank)
        return cached?.second
    }

    fun clearCache() = cache.clear()
}
