package com.rctv.iptv

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * IPTV REPOSITORY — playlist load fail hone ka fix + 6 ghante auto sync.
 *
 * Purani problem (#36/#37): "Playlist load ni kar para iptv" + "Channel list nahi aayi"
 * Kyunki:
 *   a) http:// cleartext traffic manifest me block tha (Android 9+),
 *   b) panel UA whitelist — sirf specific User-Agent par playlist.php 200 deta hai,
 *   c) ek hi server par retry — doosre server ka fallback nahi tha.
 *
 * Ab:
 *   - Sabhi built-in sources parallel fetch hoti hain (UA candidates order me try),
 *   - merge -> same channel ke multiple server streams ek failover chain me,
 *   - last good list filesDir me cache — net slow ho to bhi turant list dikhegi,
 *   - 6 ghante baad background auto-refresh (IptvSyncWorker, WorkManager).
 */
class IptvRepository private constructor(private val context: Context) {

    data class CacheData(val fetchedAtMs: Long, val channels: List<IptvChannel>)

    private val gson = Gson()
    private val cacheFile: File get() = File(context.filesDir, CACHE_NAME)
    @Volatile var cache: CacheData? = null
        private set
    private val refreshing = AtomicBoolean(false)
    private val listeners = mutableListOf<(List<IptvChannel>) -> Unit>()

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    init {
        loadCacheFromDisk()
    }

    companion object {
        private const val TAG = "IptvRepo"
        private const val CACHE_NAME = "iptv_channels_cache.json"
        const val SYNC_INTERVAL_HOURS = 6L

        @Volatile private var instance: IptvRepository? = null
        fun get(context: Context): IptvRepository =
            instance ?: synchronized(this) {
                instance ?: IptvRepository(context.applicationContext).also { instance = it }
            }
    }

    // ---------------- cache ----------------

    private fun loadCacheFromDisk() {
        try {
            if (!cacheFile.exists()) return
            val data = gson.fromJson(cacheFile.readText(), CacheData::class.java)
            if (data != null && data.channels.isNotEmpty()) cache = data
        } catch (e: Exception) {
            Log.w(TAG, "cache read fail", e)
        }
    }

    private fun saveCacheToDisk(data: CacheData) {
        try {
            cacheFile.writeText(gson.toJson(data))
        } catch (e: Exception) {
            Log.w(TAG, "cache write fail", e)
        }
    }

    val isStale: Boolean
        get() {
            val c = cache ?: return true
            return System.currentTimeMillis() - c.fetchedAtMs > SYNC_INTERVAL_HOURS * 3600_000
        }

    // ---------------- listeners ----------------

    fun addChannelsListener(l: (List<IptvChannel>) -> Unit) { listeners.add(l) }
    fun removeChannelsListener(l: (List<IptvChannel>) -> Unit) { listeners.remove(l) }
    private fun notifyListeners() {
        cache?.channels?.let { list -> listeners.forEach { it(list) } }
    }

    // ---------------- fetch ----------------

    /** Ek source ki playlist download — UA candidates order me, pehla successful jeetega. */
    private fun fetchSourcePlaylist(source: IptvSource): String? {
        val urls = listOf(source.url) + source.fallbackUrls
        for (url in urls) {
            for (ua in source.uaCandidates) {
                try {
                    val req = Request.Builder()
                        .url(url)
                        .header("User-Agent", ua)
                        .get()
                        .build()
                    client.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) return@use
                        val body = resp.body?.string() ?: return@use
                        if (body.contains("#EXTINF")) return body
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "fetch fail ${source.tag} url=$url UA=${ua.take(24)}…: ${e.message}")
                }
            }
        }
        return null
    }

    /**
     * Refresh — background thread par call karo (Worker / Executor).
     * Returns: naya channel count ya -1 (sab fetch fail, cache rahega).
     */
    fun refreshNow(): Int {
        if (!refreshing.compareAndSet(false, true)) return cache?.channels?.size ?: 0
        try {
            // parallel fetch: sabhi sources ek saath, phir merge
            val results = java.util.Collections.synchronizedList(ArrayList<Pair<String, List<IptvChannel>>>())
            val threads = IptvSourceList.SOURCES.map { src ->
                Thread {
                    val text = fetchSourcePlaylist(src)
                    if (text != null) {
                        val chans = M3uParser.parse(text, src.tag)
                        results.add(src.tag to chans)
                        Log.i(TAG, "${src.tag}: ${chans.size} channels parsed")
                    } else {
                        Log.e(TAG, "${src.tag}: playlist download FAIL (sab UA try kiye)")
                    }
                }
            }
            threads.forEach { it.start() }
            threads.forEach { it.join(45_000) }

            if (results.isEmpty()) return -1

            val merged = mergeChannels(results)
            if (merged.isEmpty()) return -1
            cache = CacheData(System.currentTimeMillis(), merged)
            saveCacheToDisk(cache!!)
            mainNotify()
            return merged.size
        } finally {
            refreshing.set(false)
        }
    }

    /** Same channel multiple servers par -> ek channel, ordered streams (failover chain). */
    private fun mergeChannels(results: List<Pair<String, List<IptvChannel>>>): List<IptvChannel> {
        val map = LinkedHashMap<String, IptvChannel>()
        for ((_, chans) in results) {
            for (ch in chans) {
                val key = M3uParser.normalize(ch.name)
                if (key.isEmpty()) continue
                val existing = map[key]
                if (existing == null) {
                    map[key] = ch
                } else {
                    map[key] = existing.copy(streams = existing.streams + ch.streams)
                }
            }
        }
        return map.values.sortedBy { it.group + it.name }
    }

    private fun mainNotify() {
        android.os.Handler(android.os.Looper.getMainLooper()).post { notifyListeners() }
    }

    /** UI ke liye instant list (cache ya empty). */
    fun cachedChannels(): List<IptvChannel> = cache?.channels ?: emptyList()
}
