package ufg.amb0.cora_cora_android.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ufg.amb0.cora_cora_android.R

class HomeActivityAdapter : RecyclerView.Adapter<HomeActivityAdapter.ViewHolder>() {

    private val items = mutableListOf<ActivityItem>()

    fun submitItems(newItems: List<ActivityItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val iconContainer: FrameLayout = view.findViewById(R.id.activity_icon_container)
        val icon: ImageView = view.findViewById(R.id.activity_icon)
        val title: TextView = view.findViewById(R.id.activity_title)
        val category: TextView = view.findViewById(R.id.activity_category)
        val amount: TextView = view.findViewById(R.id.activity_amount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_home_activity, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context

        holder.icon.setImageResource(item.iconRes)
        holder.iconContainer.setBackgroundColor(
            ContextCompat.getColor(context, item.iconBackgroundColorRes)
        )
        holder.icon.setColorFilter(ContextCompat.getColor(context, item.iconTintColorRes))
        holder.title.text = item.title
        holder.category.text = item.category
        holder.amount.text = item.amount
    }

    override fun getItemCount(): Int = items.size
}
