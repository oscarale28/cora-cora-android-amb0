package ufg.amb0.cora_cora_android.ui.movement

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ufg.amb0.cora_cora_android.R
import ufg.amb0.cora_cora_android.data.dto.ProductoFinancieroDto

class ExpenseProductAdapter(
    private val onSelected: (Int) -> Unit
) : RecyclerView.Adapter<ExpenseProductAdapter.ViewHolder>() {

    private var items: List<ProductoFinancieroDto> = emptyList()
    private var selectedIndex = 0

    fun submitList(products: List<ProductoFinancieroDto>) {
        items = products
        selectedIndex = 0
        notifyDataSetChanged()
    }

    fun selectedProduct(): ProductoFinancieroDto? = items.getOrNull(selectedIndex)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_expense_product, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position], position == selectedIndex)
    }

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val root: FrameLayout = itemView.findViewById(R.id.product_card_root)
        private val check: View = itemView.findViewById(R.id.product_check_container)
        private val kind: TextView = itemView.findViewById(R.id.product_card_kind)
        private val name: TextView = itemView.findViewById(R.id.product_card_name)
        private val icon: ImageView = itemView.findViewById(R.id.product_card_icon)

        fun bind(product: ProductoFinancieroDto, selected: Boolean) {
            name.text = product.nombreProducto
            kind.text = product.descripcion?.takeIf { it.isNotBlank() } ?: itemView.context.getString(R.string.field_product)
            val ctx = itemView.context
            if (selected) {
                root.setBackgroundResource(R.drawable.bg_expense_product_selected)
                check.visibility = View.VISIBLE
                name.setTextColor(ContextCompat.getColor(ctx, R.color.white))
                kind.setTextColor(ContextCompat.getColor(ctx, R.color.slate_400))
                icon.setColorFilter(ContextCompat.getColor(ctx, R.color.white))
            } else {
                root.setBackgroundResource(R.drawable.bg_expense_product_unselected)
                check.visibility = View.INVISIBLE
                name.setTextColor(ContextCompat.getColor(ctx, R.color.text_main))
                kind.setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary))
                icon.setColorFilter(ContextCompat.getColor(ctx, R.color.text_main))
            }
            itemView.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos == RecyclerView.NO_POSITION) return@setOnClickListener
                val previous = selectedIndex
                selectedIndex = pos
                notifyItemChanged(previous)
                notifyItemChanged(pos)
                onSelected(pos)
            }
        }
    }
}
