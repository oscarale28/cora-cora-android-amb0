package ufg.amb0.cora_cora_android.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ufg.amb0.cora_cora_android.R

class HomeRewardAdapter : RecyclerView.Adapter<HomeRewardAdapter.ViewHolder>() {

    private val items = mutableListOf<RewardItem>()

    fun submitItems(newItems: List<RewardItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val container: LinearLayout = view.findViewById(R.id.reward_card_container)
        val icon: ImageView = view.findViewById(R.id.reward_icon)
        val label: TextView = view.findViewById(R.id.reward_label)
        val value: TextView = view.findViewById(R.id.reward_value)
        val subtitle: TextView = view.findViewById(R.id.reward_subtitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_home_reward, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context

        holder.container.setBackgroundResource(
            if (item.isDark) R.drawable.bg_reward_card_dark else R.drawable.bg_reward_card_light
        )
        holder.icon.setImageResource(item.iconRes)
        holder.label.text = item.label
        holder.value.text = item.value
        holder.subtitle.text = item.subtitle

        val valueColor = if (item.isDark) R.color.white else R.color.text_primary
        val subtitleColor = if (item.isDark) R.color.slate_400 else R.color.text_secondary
        holder.value.setTextColor(ContextCompat.getColor(context, valueColor))
        holder.subtitle.setTextColor(ContextCompat.getColor(context, subtitleColor))
    }

    override fun getItemCount(): Int = items.size
}
