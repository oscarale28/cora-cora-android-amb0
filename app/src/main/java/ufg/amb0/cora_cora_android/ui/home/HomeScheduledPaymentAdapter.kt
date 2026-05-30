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

class HomeScheduledPaymentAdapter : RecyclerView.Adapter<HomeScheduledPaymentAdapter.ViewHolder>() {

    private val items = mutableListOf<ScheduledPaymentItem>()

    fun submitItems(newItems: List<ScheduledPaymentItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val iconContainer: FrameLayout = view.findViewById(R.id.scheduled_icon_container)
        val icon: ImageView = view.findViewById(R.id.scheduled_icon)
        val date: TextView = view.findViewById(R.id.scheduled_date)
        val title: TextView = view.findViewById(R.id.scheduled_title)
        val subtitle: TextView = view.findViewById(R.id.scheduled_subtitle)
        val amount: TextView = view.findViewById(R.id.scheduled_amount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_home_scheduled_payment, parent, false)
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
        holder.date.text = item.date
        holder.title.text = item.title
        holder.subtitle.text = item.subtitle
        holder.amount.text = item.amount
    }

    override fun getItemCount(): Int = items.size
}
