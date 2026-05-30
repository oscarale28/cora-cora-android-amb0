package ufg.amb0.cora_cora_android.data

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
object ScheduledOccurrenceExpander {

    private val isoParser = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    private val isoDateParser = DateTimeFormatter.ISO_LOCAL_DATE

    fun expandInMonth(
        anchorIso: String,
        interval: RecurrenceInterval,
        endDate: LocalDate?,
        month: YearMonth,
        maxOccurrences: Int = 64
    ): List<LocalDate> {
        if (interval == RecurrenceInterval.NONE) {
            val single = parseAnchorDate(anchorIso)
            return if (single != null && YearMonth.from(single) == month) listOf(single) else emptyList()
        }

        val anchor = parseAnchorDate(anchorIso) ?: return emptyList()
        val rangeStart = month.atDay(1)
        val rangeEnd = month.atEndOfMonth()
        val hardEnd = endDate ?: rangeEnd.plusMonths(24)

        val results = mutableListOf<LocalDate>()
        var cursor = anchor
        var safety = 0

        while (cursor.isBefore(rangeStart) && safety < maxOccurrences) {
            cursor = advance(cursor, interval)
            safety++
        }

        safety = 0
        while (!cursor.isAfter(rangeEnd) && !cursor.isAfter(hardEnd) && safety < maxOccurrences) {
            if (!cursor.isBefore(rangeStart)) {
                results.add(cursor)
            }
            cursor = advance(cursor, interval)
            safety++
        }

        return results
    }

    fun cardPaymentDateInMonth(paymentAnchor: LocalDate, month: YearMonth): LocalDate {
        val day = paymentAnchor.dayOfMonth.coerceAtMost(month.lengthOfMonth())
        return month.atDay(day)
    }

    private fun parseAnchorDate(iso: String): LocalDate? = try {
        LocalDateTime.parse(iso, isoParser).toLocalDate()
    } catch (_: Exception) {
        try {
            LocalDate.parse(iso.take(10), isoDateParser)
        } catch (_: Exception) {
            null
        }
    }

    private fun advance(date: LocalDate, interval: RecurrenceInterval): LocalDate = when (interval) {
        RecurrenceInterval.WEEKLY -> date.plusWeeks(1)
        RecurrenceInterval.BIWEEKLY -> date.plusWeeks(2)
        RecurrenceInterval.MONTHLY -> date.plusMonths(1)
        RecurrenceInterval.YEARLY -> date.plusYears(1)
        RecurrenceInterval.NONE -> date
    }
}
