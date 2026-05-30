package ufg.amb0.cora_cora_android.ui.movement

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ufg.amb0.cora_cora_android.R
import ufg.amb0.cora_cora_android.data.dto.CategoriaMovimientoDto

class ExpenseCategoryAdapter(
    private val onSelected: (Int) -> Unit
) : RecyclerView.Adapter<ExpenseCategoryAdapter.ViewHolder>() {

    private var items: List<CategoriaMovimientoDto> = emptyList()
    private var selectedIndex = 0

    fun submitList(categories: List<CategoriaMovimientoDto>) {
        items = categories
        selectedIndex = 0
        notifyDataSetChanged()
    }

    fun selectedCategory(): CategoriaMovimientoDto? = items.getOrNull(selectedIndex)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_expense_category, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position], position == selectedIndex)
    }

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val iconBox: FrameLayout = itemView.findViewById(R.id.category_icon_box)
        private val initial: TextView = itemView.findViewById(R.id.category_initial)
        private val label: TextView = itemView.findViewById(R.id.category_name)

        fun bind(category: CategoriaMovimientoDto, selected: Boolean) {
            val displayName = category.nombre ?: "?"
            label.text = displayName
            initial.text = displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
            val ctx = itemView.context
            if (selected) {
                iconBox.setBackgroundResource(R.drawable.bg_category_selected)
                initial.setTextColor(ContextCompat.getColor(ctx, R.color.white))
                label.setTextColor(ContextCompat.getColor(ctx, R.color.text_main))
            } else {
                iconBox.setBackgroundResource(R.drawable.bg_category_unselected)
                initial.setTextColor(ContextCompat.getColor(ctx, R.color.slate_600))
                label.setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary))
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
