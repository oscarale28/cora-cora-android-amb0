package ufg.amb0.cora_cora_android.ui.calendar

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ufg.amb0.cora_cora_android.R

class CalendarDayAdapter(
    private val onDayClick: (CalendarDayCell) -> Unit
) : RecyclerView.Adapter<CalendarDayAdapter.ViewHolder>() {

    private var cells: List<CalendarDayCell> = emptyList()

    fun submitCells(newCells: List<CalendarDayCell>) {
        cells = newCells
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_calendar_day, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(cells[position])
    }

    override fun getItemCount(): Int = cells.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val dayNumber: TextView = itemView.findViewById(R.id.day_number)
        private val eventDot: View = itemView.findViewById(R.id.day_event_dot)

        fun bind(cell: CalendarDayCell) {
            val ctx = itemView.context
            if (cell.date == null) {
                dayNumber.text = ""
                dayNumber.background = null
                eventDot.visibility = View.GONE
                itemView.setOnClickListener(null)
                itemView.isClickable = false
                return
            }

            dayNumber.text = cell.date.dayOfMonth.toString()
            eventDot.visibility = if (cell.hasEvents) View.VISIBLE else View.GONE

            when {
                cell.isSelected -> {
                    dayNumber.setBackgroundResource(R.drawable.bg_calendar_day_selected)
                    dayNumber.setTextColor(ContextCompat.getColor(ctx, R.color.white))
                    dayNumber.setTypeface(dayNumber.typeface, Typeface.BOLD)
                }
                cell.isToday -> {
                    dayNumber.background = null
                    dayNumber.setTextColor(ContextCompat.getColor(ctx, R.color.primary))
                    dayNumber.setTypeface(dayNumber.typeface, Typeface.BOLD)
                }
                else -> {
                    dayNumber.background = null
                    dayNumber.setTextColor(ContextCompat.getColor(ctx, R.color.text_main))
                    dayNumber.setTypeface(dayNumber.typeface, Typeface.NORMAL)
                }
            }

            itemView.setOnClickListener { onDayClick(cell) }
        }
    }
}
