package com.rctv.iptv

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.rgbotz.tv.R
import java.util.concurrent.Executors

/**
 * IPTV HOME — TiviMate-style UI:
 *  left sidebar (Favorites / Recent / All channels / groups) + right channel list + search.
 *
 * NOTE: Manual "add playlist" option INTENTIONALLY NAHI HAI (#37) —
 * IPTV sirf built-in servers (IptvSourceList) se channels laata hai.
 */
class IptvActivity : Activity() {

    private val repo get() = IptvRepository.get(this)
    private val executor = Executors.newSingleThreadExecutor()
    private val channelsListener: (List<IptvChannel>) -> Unit = { list ->
        runOnUiThread { onChannels(list) }
    }

    private lateinit var groupAdapter: IptvGroupAdapter
    private lateinit var channelAdapter: IptvChannelAdapter
    private var allChannels: List<IptvChannel> = emptyList()
    private var selectedGroup: String = ALL

    private var statusView: TextView? = null
    private var emptyView: View? = null
    private var retryView: View? = null
    private var searchBox: EditText? = null

    companion object {
        const val ALL = "All channels"
        const val FAV = "Favorites"
        const val REC = "Recent"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_iptv)

        statusView = findViewById(R.id.iptvStatus)
        emptyView = findViewById(R.id.iptvEmpty)
        retryView = findViewById(R.id.iptvRetryBtn)
        searchBox = findViewById(R.id.iptvSearch)

        groupAdapter = IptvGroupAdapter(emptyList()) { g ->
            selectedGroup = g.name
            renderGroups(); applyFilter()
        }
        channelAdapter = IptvChannelAdapter(
            emptyList(),
            onClick = { ch -> openPlayer(ch) },
            onLongClick = { ch ->
                val nowFav = IptvFavorites.toggleFavorite(this, ch.name)
                Toast.makeText(
                    this,
                    if (nowFav) "Favorites me add: ${ch.name}" else "Favorites se hata: ${ch.name}",
                    Toast.LENGTH_SHORT
                ).show()
                if (selectedGroup == FAV) applyFilter() else channelAdapter.notifyItemRangeChanged(0, channelAdapter.itemCount)
                true
            }
        )

        findViewById<RecyclerView>(R.id.groupList).apply {
            layoutManager = LinearLayoutManager(this@IptvActivity)
            adapter = groupAdapter
        }
        findViewById<RecyclerView>(R.id.channelList).apply {
            layoutManager = LinearLayoutManager(this@IptvActivity)
            adapter = channelAdapter
        }

        retryView?.setOnClickListener { startRefresh(toast = true) }

        searchBox?.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = applyFilter()
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })

        // turant cache se render (net slow ho to bhi list pehli baar me dikhegi)
        val cached = repo.cachedChannels()
        if (cached.isNotEmpty()) {
            onChannels(cached)
            setStatus("Channels: ${cached.size}")
        } else {
            setStatus("Channels load ho rahe hain…")
        }

        // stale (6h+) hai ya list khali hai -> background refresh
        if (repo.isStale) startRefresh(toast = false)

        repo.addChannelsListener(channelsListener)
    }

    private fun startRefresh(toast: Boolean) {
        setStatus("Channels load ho rahe hain…")
        emptyView?.visibility = View.GONE
        retryView?.visibility = View.GONE
        executor.execute {
            val result = repo.refreshNow()
            runOnUiThread {
                if (result > 0) {
                    setStatus("Channels: $result  •  updated")
                } else if (result == -1 && repo.cachedChannels().isEmpty()) {
                    setStatus("Server se channel list nahi aayi")
                    emptyView?.visibility = View.VISIBLE
                    retryView?.visibility = View.VISIBLE
                    if (toast) Toast.makeText(this, "Servers se list nahi mili — dobara try karo", Toast.LENGTH_LONG).show()
                } else if (result == -1) {
                    setStatus("Channels: ${repo.cachedChannels().size}  •  cache (net down)")
                }
            }
        }
    }

    private fun onChannels(list: List<IptvChannel>) {
        allChannels = list
        emptyView?.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        retryView?.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        renderGroups()
        applyFilter()
    }

    private fun renderGroups() {
        val groups = LinkedHashMap<String, Int>()
        allChannels.forEach { groups[it.group] = (groups[it.group] ?: 0) + 1 }
        val favCount = allChannels.count { IptvFavorites.isFavorite(this, it.name) }
        val recCount = IptvFavorites.getRecent(this).size
        val items = ArrayList<IptvGroupAdapter.GroupUi>()
        items.add(IptvGroupAdapter.GroupUi(FAV, favCount, selectedGroup == FAV))
        if (recCount > 0) items.add(IptvGroupAdapter.GroupUi(REC, recCount, selectedGroup == REC))
        items.add(IptvGroupAdapter.GroupUi(ALL, allChannels.size, selectedGroup == ALL))
        groups.forEach { (g, c) ->
            items.add(IptvGroupAdapter.GroupUi(g, c, selectedGroup == g))
        }
        groupAdapter.submit(items)
    }

    private fun applyFilter() {
        val q = searchBox?.text?.toString()?.trim() ?: ""
        val base = when (selectedGroup) {
            FAV -> allChannels.filter { IptvFavorites.isFavorite(this, it.name) }
            REC -> {
                val recNames = IptvFavorites.getRecent(this).map { M3uParser.normalize(it) }.toSet()
                allChannels.filter { M3uParser.normalize(it.name) in recNames }
            }
            ALL -> allChannels
            else -> allChannels.filter { it.group == selectedGroup }
        }
        val filtered = if (q.isEmpty()) base
        else base.filter {
            it.name.contains(q, ignoreCase = true) || it.group.contains(q, ignoreCase = true)
        }
        channelAdapter.submit(filtered)
    }

    private fun setStatus(text: String) {
        statusView?.text = text
    }

    private fun openPlayer(ch: IptvChannel) {
        IptvFavorites.addRecent(this, ch.name)
        startActivity(
            Intent(this, IptvPlayerActivity::class.java)
                .putExtra("channelName", ch.name)
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        repo.removeChannelsListener(channelsListener)
        executor.shutdown()
    }
}
