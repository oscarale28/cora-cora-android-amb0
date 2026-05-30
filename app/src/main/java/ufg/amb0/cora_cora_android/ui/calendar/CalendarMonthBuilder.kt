package ufg.amb0.cora_cora_android.ui.calendar

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

data class CalendarDayCell(
    val date: LocalDate?,
    val hasEvents: Boolean,
    val isSelected: Boolean,
    val isToday: Boolean
)

object CalendarMonthBuilder {

    fun buildCells(
        month: YearMonth,
        eventsByDate: Map<LocalDate, List<CalendarEvent>>,
        selectedDate: LocalDate
    ): List<CalendarDayCell> {
        val today = LocalDate.now()
        val firstDay = month.atDay(1)
        val offset = daysFromWeekStart(firstDay.dayOfWeek)
        val daysInMonth = month.lengthOfMonth()
        val cells = mutableListOf<CalendarDayCell>()

        repeat(offset) {
            cells.add(CalendarDayCell(date = null, hasEvents = false, isSelected = false, isToday = false))
        }

        for (day in 1..daysInMonth) {
            val date = month.atDay(day)
            cells.add(
                CalendarDayCell(
                    date = date,
                    hasEvents = eventsByDate.containsKey(date),
                    isSelected = date == selectedDate,
                    isToday = date == today
                )
            )
        }

        while (cells.size % 7 != 0) {
            cells.add(CalendarDayCell(date = null, hasEvents = false, isSelected = false, isToday = false))
        }

        return cells
    }

    private fun daysFromWeekStart(day: DayOfWeek): Int = (day.value + 6) % 7
}
