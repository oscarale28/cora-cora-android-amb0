package ufg.amb0.cora_cora_android.ui.calendar

import java.time.LocalDate

enum class CalendarEventType {
    SCHEDULED_MOVEMENT,
    CARD_PAYMENT
}

data class CalendarEvent(
    val date: LocalDate,
    val title: String,
    val subtitle: String?,
    val amount: Double,
    val type: CalendarEventType,
    val isExpense: Boolean
)

data class CalendarMonthData(
    val eventsByDate: Map<LocalDate, List<CalendarEvent>>
)
