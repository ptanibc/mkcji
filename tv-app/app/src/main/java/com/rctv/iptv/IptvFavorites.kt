package com.rctv.iptv

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Favorites + Recent — TiviMate jaisi feeling ke liye.
 * SharedPreferences me JSON store (zakham-free, no DB dependency).
 */
object IptvFavorites {

    private val gson = Gson()

    private fun prefs(context: Context) =
        context.getSharedPreferences("rctv_iptv", Context.MODE_PRIVATE)

    // ---------- favorites (channel names store karte hain) ----------

    fun getFavorites(context: Context): List<String> =
        runCatching {
            gson.fromJson<List<String>>(
                prefs(context).getString("favorites", "[]"),
                object : TypeToken<List<String>>() {}.type
            ) ?: emptyList()
        }.getOrDefault(emptyList())

    fun isFavorite(context: Context, channelName: String): Boolean =
        getFavorites(context).any { M3uParser.normalize(it) == M3uParser.normalize(channelName) }

    fun toggleFavorite(context: Context, channelName: String): Boolean {
        val list = getFavorites(context).toMutableList()
        val norm = M3uParser.normalize(channelName)
        val wasFav = list.any { M3uParser.normalize(it) == norm }
        if (wasFav) list.removeAll { M3uParser.normalize(it) == norm } else list.add(channelName)
        prefs(context).edit().putString("favorites", gson.toJson(list)).apply()
        return !wasFav
    }

    // ---------- recent (last 20 played) ----------

    fun addRecent(context: Context, channelName: String) {
        val list = getRecent(context).toMutableList()
        val norm = M3uParser.normalize(channelName)
        list.removeAll { M3uParser.normalize(it) == norm }
        list.add(0, channelName)
        while (list.size > 20) list.removeAt(list.size - 1)
        prefs(context).edit().putString("recent", gson.toJson(list)).apply()
    }

    fun getRecent(context: Context): List<String> =
        runCatching {
            gson.fromJson<List<String>>(
                prefs(context).getString("recent", "[]"),
                object : TypeToken<List<String>>() {}.type
            ) ?: emptyList()
        }.getOrDefault(emptyList())
}
