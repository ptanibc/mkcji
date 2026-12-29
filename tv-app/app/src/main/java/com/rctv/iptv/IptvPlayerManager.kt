package com.rctv.iptv

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.common.TrackSelectionParameters
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.dash.DashMediaSource
import androidx.media3.exoplayer.drm.DefaultDrmSessionManager
import androidx.media3.exoplayer.drm.FrameworkMediaDrm
import androidx.media3.exoplayer.drm.HttpMediaDrmCallback
import androidx.media3.exoplayer.drm.LocalMediaDrmCallback
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.PlayerView
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * IPTV PLAYER — blank screen ka poora fix.
 *
 * Purane RC TV me jo problem thi (screenshot me captured):
 *   "Crypto key not available: ERROR_DRM_NO_LICENSE"
 *   -> ExoPlayer bina keys ke ClearKey DASH stream start karta tha -> hamesha blank screen.
 *
 * Yahan kya different hai:
 *  1. Play se PEHLE ClearKey keys fetch (ClearKeyResolver) -> LocalMediaDrmCallback me inject.
 *  2. Widevine channels ke liye HttpMediaDrmCallback with license URL + Kodi headers.
 *  3. Per-channel User-Agent (#EXTVLCOPT:http-user-agent) — VZY ko Chrome UA chahiye.
 *  4. Cross-protocol redirects ON (sflex.live -> jio CDN 302 redirect).
 *  4b. 403 FIX (2026-12-28): Jio CDN (Akamai) non-whitelisted User-Agent par HTTP 403 deta hai —
 *      TiviMate isi playlist ko apne "TiviMate/6.0.0" UA se chala deta hai. Isliye play ke waqt
 *      PLAYBACK_UAS rotation: TiviMate UA pehle, phir okhttp/VLC/Chrome — same server par UA
 *      bhi rotate hota hai, phir agla server (failover chain).
 *  5. Har attempt par Buffering UI event — kabhi blank black screen nahi dikhega,
 *     ya loader dikhega ya video chalegi, aur error par clear message + auto-switch.
 *  6. Ek server fail -> SAME channel ke next server par auto switch (failover chain).
 *  7. BEHIND_LIVE_WINDOW live window error -> auto seekToDefaultPosition (TiviMate jaisa).
 */
@UnstableApi
class IptvPlayerManager(
    private val context: Context,
    private val callback: Callback
) {

    interface Callback {
        fun onBuffering(show: Boolean)
        fun onPlaying(spec: StreamSpec, serverIndex: Int, serverCount: Int)
        fun onAttempt(
            spec: StreamSpec, serverIndex: Int, serverCount: Int,
            uaIndex: Int, uaCount: Int, autoSwitchedFromError: String?
        )
        fun onAllServersFailed(message: String)
    }

    /** Ek play attempt = (server stream, User-Agent). 403 fix: same server par UA bhi
     *  rotate hota hai (TiviMate -> okhttp -> VLC -> Chrome), phir agla server. */
    private data class Attempt(
        val spec: StreamSpec,
        val ua: String,
        val serverIndex: Int,
        val serverCount: Int,
        val uaIndex: Int,
        val uaCount: Int
    )

    private val mainHandler = Handler(Looper.getMainLooper())
    private val executor: ExecutorService = Executors.newSingleThreadExecutor()

    private var player: ExoPlayer? = null
    private var playerView: PlayerView? = null
    private var currentChannel: IptvChannel? = null
    private var attemptIndex = 0
    private var attemptPlan: List<Attempt> = emptyList()
    private var keyForceRetryDone = false
    private var released = false

    /** PlayerView attach karo (buffering/error overlays isi par dikhengi). */
    fun attach(view: PlayerView) {
        playerView = view
        if (player != null) view.player = player
        view.setControllerAutoShow(true)
        view.useController = true
    }

    /** Channel play — main thread se call karo. */
    fun play(channel: IptvChannel) {
        if (released) return
        currentChannel = channel
        attemptIndex = 0
        keyForceRetryDone = false
        attemptPlan = buildAttemptPlan(channel)
        ensurePlayer()
        attempt(0, null)
    }

    /** Har stream ko PLAYBACK_UAS ke saath combine karo — TiviMate UA sabse pehle (403 fix).
     *  Playlist ne per-channel UA diya (#EXTVLCOPT, jaise VZY) to SIRF wahi UA (rotation nahi). */
    private fun buildAttemptPlan(channel: IptvChannel): List<Attempt> {
        val plan = ArrayList<Attempt>()
        val total = channel.streams.size
        outer@ for ((s, spec) in channel.streams.withIndex()) {
            val uas = spec.userAgent?.let { listOf(it) } ?: IptvSourceList.PLAYBACK_UAS
            for ((u, ua) in uas.withIndex()) {
                plan.add(Attempt(spec, ua, s, total, u, uas.size))
                if (plan.size >= MAX_ATTEMPTS) break@outer
            }
        }
        return plan
    }

    fun retry() {
        currentChannel?.let { play(it) }
    }

    private fun ensurePlayer() {
        if (player != null) return
        val renderersFactory = DefaultRenderersFactory(context)
            .setEnableDecoderFallback(true)
            .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_OFF)
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                /* minBufferMs = */ 15000,
                /* maxBufferMs = */ 60000,
                /* bufferForPlaybackMs = */ 2500,
                /* bufferForPlaybackAfterRebufferMs = */ 5000
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()
        player = ExoPlayer.Builder(context, renderersFactory)
            .setLoadControl(loadControl)
            .build()
            .apply {
                addListener(playerListener)
                playerView?.player = this
            }
    }

    /** attempt(index) — background thread par DRM keys resolve karta hai, phir main thread par prepare. */
    private fun attempt(index: Int, previousError: String?) {
        val plan = attemptPlan
        if (index >= plan.size) {
            mainHandler.post {
                callback.onAllServersFailed(
                    "Sabhi servers + User-Agents try kiye (${plan.size} attempts) — channel abhi available nahi hai.\n" +
                        "Thodi der baad 'Dobara try karo' dabao.\nLast error: $previousError"
                )
            }
            return
        }
        val a = plan[index]
        mainHandler.post { callback.onBuffering(true) }
        mainHandler.post {
            callback.onAttempt(a.spec, a.serverIndex, a.serverCount, a.uaIndex, a.uaCount, previousError)
        }
        executor.execute {
            try {
                val httpFactory = DefaultHttpDataSource.Factory()
                    .setAllowCrossProtocolRedirects(true)          // 302: sflex -> jio CDN (http -> https)
                    .setConnectTimeoutMs(12_000)
                    .setReadTimeoutMs(20_000)
                    .setUserAgent(a.ua)                            // 403 FIX: TiviMate UA pehle
                    .setDefaultRequestProperties(buildMap {
                        a.spec.referrer?.let { put("Referer", it) }
                    })

                val drmManager = buildDrmManager(a.spec, httpFactory, a.ua)
                mainHandler.post { prepareOnMainThread(a.spec, httpFactory, drmManager) }
            } catch (e: Exception) {
                mainHandler.post {
                    if (!released) {
                        android.util.Log.e(TAG, "attempt setup fail ${a.spec.url}", e)
                        // DRM setup fail hua to next attempt (UA/server rotation)
                        scheduleNextAttempt(index, "setup: ${e.message}")
                    }
                }
            }
        }
    }

    private fun buildDrmManager(
        spec: StreamSpec,
        httpFactory: DefaultHttpDataSource.Factory,
        ua: String
    ): DefaultDrmSessionManager? = when (spec.drmType) {
        DrmType.NONE -> null
        DrmType.CLEARKEY -> {
            val licUrl = spec.licenseUrl
            if (licUrl == null) {
                android.util.Log.w(TAG, "ClearKey channel par license_url missing: ${spec.url}")
                null
            } else {
                // FIX: keys pehle fetch karke LocalMediaDrmCallback me inject —
                // bilkul wahi jo TiviMate karta hai. Ye na ho to ERROR_DRM_NO_LICENSE = blank screen.
                val keyJson = ClearKeyResolver.fetchKeyJson(
                    licUrl,
                    ua,
                    forceRefresh = keyForceRetryDone
                )
                val builder = DefaultDrmSessionManager.Builder()
                    .setUuidAndExoMediaDrmProvider(C.CLEARKEY_UUID, FrameworkMediaDrm.DEFAULT_PROVIDER)
                    .setMultiSession(true)
                    .setPlayClearSamplesWithoutKeys(true)
                if (keyJson != null) {
                    builder.build(LocalMediaDrmCallback(keyJson))
                } else {
                    // fallback: license endpoint ko callback ke through hi hit karo
                    builder.build(HttpMediaDrmCallback(licUrl, /* forceDefaultLicenseUrl = */ true, httpFactory))
                }
            }
        }
        DrmType.WIDEVINE -> {
            val licUrl = spec.licenseUrl
            val callback = if (licUrl != null) {
                HttpMediaDrmCallback(licUrl, /* forceDefaultLicenseUrl = */ true, httpFactory)
            } else {
                HttpMediaDrmCallback(null, false, httpFactory)
            }
            spec.licenseHeaders.forEach { (k, v) ->
                // UA factory se aata hai; baaki headers (Content-Type etc.) property se
                if (!k.equals("User-Agent", ignoreCase = true)) callback.setKeyRequestProperty(k, v)
            }
            DefaultDrmSessionManager.Builder()
                .setUuidAndExoMediaDrmProvider(C.WIDEVINE_UUID, FrameworkMediaDrm.DEFAULT_PROVIDER)
                .setMultiSession(true)
                .build(callback)
        }
    }

    /** MAIN THREAD — source build + prepare. PlayerView already attached hai. */
    private fun prepareOnMainThread(
        spec: StreamSpec,
        httpFactory: DefaultHttpDataSource.Factory,
        drmManager: DefaultDrmSessionManager?
    ) {
        if (released || player == null) return
        val mediaItem = MediaItem.Builder().setUri(spec.url).build()
        val factory: MediaSource.Factory = when (spec.manifestResolved) {
            ManifestType.DASH -> DashMediaSource.Factory(httpFactory)
            ManifestType.HLS -> HlsMediaSource.Factory(httpFactory)
            ManifestType.AUTO -> DefaultMediaSourceFactory(httpFactory)
        }
        val dm = drmManager
        if (dm != null) factory.setDrmSessionManagerProvider { dm }
        val source = factory.createMediaSource(mediaItem)
        player?.apply {
            stop()
            clearMediaItems()
            setMediaSource(source, /* positionResetMs = */ C.TIME_UNSET)
            playWhenReady = true
            prepare()
        }
    }

    private fun scheduleNextAttempt(failedIndex: Int, errorText: String) {
        val total = attemptPlan.size
        val next = failedIndex + 1
        if (next >= total) {
            callback.onBuffering(false)
            callback.onAllServersFailed(
                "Channel in ${total} attempts (server × User-Agent) par nahi chala.\nLast error: $errorText"
            )
        } else {
            // 600ms backoff — rapid fire attempts se panel ko save rakho
            mainHandler.postDelayed({ attempt(next, errorText) }, 600)
        }
    }

    private val playerListener = object : Player.Listener {

        override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
                Player.STATE_BUFFERING -> callback.onBuffering(true)
                Player.STATE_READY -> callback.onBuffering(false)
                else -> {}
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (isPlaying) {
                val a = attemptPlan.getOrNull(attemptIndex) ?: return
                callback.onPlaying(a.spec, a.serverIndex, a.serverCount)
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            android.util.Log.e(TAG, "player error: ${error.errorCodeName} (${error.errorCode})", error)
            val channel = currentChannel ?: return

            // 1) Live window peeche chala gaya — same server par seek karke dobara laga do
            if (error.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) {
                player?.seekToDefaultPosition()
                player?.prepare()
                return
            }

            // 2) ClearKey license error + abhi tak keys refresh try nahi ki —
            //    ek baar keys force-refresh karke SAME server dobara try (panel keys rotate karti hai)
            val spec = channel.streams.getOrNull(attemptIndex)
            val isDrmError = error.errorCode in DRM_ERROR_RANGE
            if (isDrmError && spec?.drmType == DrmType.CLEARKEY && !keyForceRetryDone) {
                keyForceRetryDone = true
                ClearKeyResolver.clearCache()
                mainHandler.postDelayed({ attempt(attemptIndex, "keys refresh: ${error.errorCodeName}") }, 500)
                return
            }

            // 3) Cleartext HTTP block hua (manifest me usesCleartextTraffic missing) —
            //    clear message dikha do, failover ki bhi zaroorat nahi (har server par same hoga)
            if (error.errorCode == PlaybackException.ERROR_CODE_IO_CLEARTEXT_NOT_PERMITTED) {
                callback.onBuffering(false)
                callback.onAllServersFailed(
                    "App manifest me 'usesCleartextTraffic=true' missing hai — " +
                        "IPTV servers plain http:// par hain. README_FIX.md dekho (Step 2)."
                )
                return
            }

            // 4) HTTP status hint (403/401 = CDN ne UA/token reject kiya — UA rotation agla
            //    UA try karega; 451 = region block) — user ko ASLI wajah dikhe
            val httpCode = (error.cause as? HttpDataSource.InvalidResponseCodeException)?.responseCode ?: -1
            val httpHint = when (httpCode) {
                401, 403 -> "HTTP $httpCode — server/CDN ne request reject kiya (UA/token)"
                451 -> "HTTP 451 — ye channel sirf India me chalta hai (region blocked)"
                else -> ""
            }

            // 5) Auto failover — next attempt (UA rotation -> next server)
            scheduleNextAttempt(attemptIndex, httpHint.ifEmpty { error.errorCodeName })
        }

        override fun onTimelineChanged(timeline: Timeline, reason: Int) {}
        override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) {}
        override fun onTrackSelectionParametersChanged(trackSelectionParameters: TrackSelectionParameters) {}
    }

    fun release() {
        released = true
        mainHandler.post {
            player?.removeListener(playerListener)
            player?.release()
            player = null
            playerView?.player = null
        }
        executor.shutdown()
    }

    companion object {
        private const val TAG = "IptvPlayer"
        // PlaybackException DRM codes: 4001..4009
        private val DRM_ERROR_RANGE = 4001..4009
        /** Total attempts cap (streams × UAs) — extreme case me bhi UI atka nahi. */
        private const val MAX_ATTEMPTS = 12
    }
}
