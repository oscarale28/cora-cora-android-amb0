package ufg.amb0.cora_cora_android.ui.wallet

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ufg.amb0.cora_cora_android.R

class ProductInfoAdapter : RecyclerView.Adapter<ProductInfoAdapter.ViewHolder>() {

    private val items = mutableListOf<ProductInfoItem>()

    fun submitItems(newItems: List<ProductInfoItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product_info, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.text_info_title)
        private val value: TextView = itemView.findViewById(R.id.text_info_value)

        fun bind(item: ProductInfoItem) {
            title.text = item.title
            value.text = item.value
        }
    }
}
