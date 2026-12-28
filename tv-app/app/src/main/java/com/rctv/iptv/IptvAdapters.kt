package com.rctv.iptv

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.rgbotz.tv.R

/** Left sidebar — TiviMate jaisa group list (Favorites / Recent / All / …). */
class IptvGroupAdapter(
    private var groups: List<GroupUi>,
    private val onClick: (GroupUi) -> Unit
) : RecyclerView.Adapter<IptvGroupAdapter.VH>() {

    data class GroupUi(val name: String, val count: Int, var selected: Boolean)

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val name: TextView = v.findViewById(R.id.groupName)
        val count: TextView = v.findViewById(R.id.groupCount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_group, parent, false))

    override fun getItemCount(): Int = groups.size

    override fun onBindViewHolder(h: VH, position: Int) {
        val g = groups[position]
        h.name.text = g.name
        h.count.text = g.count.toString()
        val sel = g.selected
        h.itemView.setBackgroundColor(if (sel) Color.parseColor("#262633") else Color.TRANSPARENT)
        h.name.setTextColor(
            if (sel) Color.parseColor("#33d1ff") else Color.parseColor("#cfcfd6")
        )
        h.itemView.setOnClickListener { onClick(g) }
    }

    fun submit(list: List<GroupUi>) {
        groups = list
        notifyDataSetChanged()
    }
}

/** Channel list — logo + naam + group + server badge (TiviMate style row). */
class IptvChannelAdapter(
    private var channels: List<IptvChannel>,
    private val onClick: (IptvChannel) -> Unit,
    private val onLongClick: (IptvChannel) -> Boolean
) : RecyclerView.Adapter<IptvChannelAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val logo: ImageView = v.findViewById(R.id.channelLogo)
        val name: TextView = v.findViewById(R.id.channelName)
        val sub: TextView = v.findViewById(R.id.channelSub)
        val fav: TextView = v.findViewById(R.id.channelFav)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.iptv_item_channel, parent, false))

    override fun getItemCount(): Int = channels.size

    override fun onBindViewHolder(h: VH, position: Int) {
        val ch = channels[position]
        val ctx = h.itemView.context
        h.name.text = ch.name
        h.sub.text = if (ch.streams.size > 1)
            "${ch.group}  •  ${ch.streams.size} servers" else ch.group
        h.fav.visibility = if (IptvFavorites.isFavorite(ctx, ch.name)) View.VISIBLE else View.GONE
        Glide.with(ctx)
            .load(ch.logo.takeIf { it.startsWith("http") })
            .placeholder(R.drawable.ic_channel_placeholder)
            .error(R.drawable.ic_channel_placeholder)
            .fitCenter()
            .into(h.logo)
        h.itemView.setOnClickListener { onClick(ch) }
        h.itemView.setOnLongClickListener { onLongClick(ch) }
    }

    fun submit(list: List<IptvChannel>) {
        channels = list
        notifyDataSetChanged()
    }
}
