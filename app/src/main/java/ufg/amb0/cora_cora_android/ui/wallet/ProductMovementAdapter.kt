package ufg.amb0.cora_cora_android.ui.wallet

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ufg.amb0.cora_cora_android.R
import ufg.amb0.cora_cora_android.ui.home.ActivityItem

class ProductMovementAdapter : RecyclerView.Adapter<ProductMovementAdapter.ViewHolder>() {

    private val items = mutableListOf<ActivityItem>()

    fun submitItems(newItems: List<ActivityItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_home_activity, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val iconContainer: FrameLayout = itemView.findViewById(R.id.activity_icon_container)
        private val icon: ImageView = itemView.findViewById(R.id.activity_icon)
        private val title: TextView = itemView.findViewById(R.id.activity_title)
        private val category: TextView = itemView.findViewById(R.id.activity_category)
        private val amount: TextView = itemView.findViewById(R.id.activity_amount)

        fun bind(item: ActivityItem) {
            val context = itemView.context
            icon.setImageResource(item.iconRes)
            iconContainer.setBackgroundResource(item.iconBackgroundColorRes)
            icon.setColorFilter(ContextCompat.getColor(context, item.iconTintColorRes))
            title.text = item.title
            category.text = item.category
            amount.text = item.amount
        }
    }
}
