package ufg.amb0.cora_cora_android.ui.calendar

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ufg.amb0.cora_cora_android.R
import java.text.NumberFormat
import java.util.Locale

class CalendarEventAdapter : RecyclerView.Adapter<CalendarEventAdapter.ViewHolder>() {

    private var events: List<CalendarEvent> = emptyList()
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)

    fun submitEvents(list: List<CalendarEvent>) {
        events = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_calendar_event, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(events[position])
    }

    override fun getItemCount(): Int = events.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val icon: ImageView = itemView.findViewById(R.id.event_icon)
        private val title: TextView = itemView.findViewById(R.id.event_title)
        private val subtitle: TextView = itemView.findViewById(R.id.event_subtitle)
        private val amount: TextView = itemView.findViewById(R.id.event_amount)

        fun bind(event: CalendarEvent) {
            val ctx = itemView.context
            title.text = event.title
            if (event.subtitle.isNullOrBlank()) {
                subtitle.visibility = View.GONE
            } else {
                subtitle.visibility = View.VISIBLE
                subtitle.text = event.subtitle
            }

            val prefix = when {
                event.type == CalendarEventType.CARD_PAYMENT -> ""
                event.isExpense -> "-"
                else -> "+"
            }
            amount.text = "$prefix${currencyFormat.format(event.amount)}"

            val iconRes = when (event.type) {
                CalendarEventType.CARD_PAYMENT -> R.drawable.ic_credit_card
                CalendarEventType.SCHEDULED_MOVEMENT -> R.drawable.ic_pie_chart
            }
            icon.setImageResource(iconRes)

            val typeLabel = when (event.type) {
                CalendarEventType.CARD_PAYMENT -> ctx.getString(R.string.calendar_card_payment)
                CalendarEventType.SCHEDULED_MOVEMENT -> ctx.getString(R.string.calendar_scheduled_movement)
            }
            subtitle.visibility = View.VISIBLE
            subtitle.text = event.subtitle?.takeIf { it.isNotBlank() } ?: typeLabel
        }
    }
}
