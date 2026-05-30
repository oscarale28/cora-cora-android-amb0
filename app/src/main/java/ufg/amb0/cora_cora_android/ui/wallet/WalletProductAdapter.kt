package ufg.amb0.cora_cora_android.ui.wallet

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ufg.amb0.cora_cora_android.R

class WalletProductAdapter(
    private val onProductClick: (WalletProductItem) -> Unit
) : RecyclerView.Adapter<WalletProductAdapter.ViewHolder>() {

    private val items = mutableListOf<WalletProductItem>()

    fun submitItems(newItems: List<WalletProductItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_wallet_product, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position], onProductClick)
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val container: LinearLayout = itemView as LinearLayout
        private val icon: ImageView = itemView.findViewById(R.id.wallet_product_icon)
        private val type: TextView = itemView.findViewById(R.id.wallet_product_type)
        private val name: TextView = itemView.findViewById(R.id.wallet_product_name)
        private val amount: TextView = itemView.findViewById(R.id.wallet_product_amount)

        fun bind(item: WalletProductItem, onClick: (WalletProductItem) -> Unit) {
            val context = itemView.context
            container.setBackgroundResource(
                if (item.isDark) R.drawable.bg_reward_card_dark else R.drawable.bg_reward_card_light
            )
            icon.setImageResource(item.iconRes)

            val typeColor = if (item.isDark) R.color.slate_400 else R.color.text_secondary
            val nameColor = if (item.isDark) R.color.white else R.color.text_primary
            val amountColor = nameColor

            type.setTextColor(ContextCompat.getColor(context, typeColor))
            name.setTextColor(ContextCompat.getColor(context, nameColor))
            amount.setTextColor(ContextCompat.getColor(context, amountColor))

            type.text = item.subtitle
            name.text = item.label
            amount.text = item.value

            itemView.setOnClickListener { onClick(item) }
        }
    }
}
