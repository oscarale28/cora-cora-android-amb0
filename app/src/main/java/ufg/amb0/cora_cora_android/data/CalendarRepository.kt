package ufg.amb0.cora_cora_android.data

import io.github.jan.supabase.postgrest.query.Columns
import ufg.amb0.cora_cora_android.config.SupabaseClient
import ufg.amb0.cora_cora_android.data.dto.ScheduledMovementCalendarDto
import ufg.amb0.cora_cora_android.data.dto.TarjetaCalendarDto
import ufg.amb0.cora_cora_android.ui.calendar.CalendarEvent
import ufg.amb0.cora_cora_android.ui.calendar.CalendarEventType
import ufg.amb0.cora_cora_android.ui.calendar.CalendarMonthData
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

class CalendarRepository {

    private val postgrest get() = SupabaseClient.postgrest

    suspend fun loadMonth(month: YearMonth): CalendarMonthData {
        if (SupabaseClient.auth.currentUserOrNull()?.id == null) {
            return CalendarMonthData(emptyMap())
        }

        val events = mutableMapOf<LocalDate, MutableList<CalendarEvent>>()
        loadScheduledMovements(month, events)
        loadCardPayments(month, events)
        return CalendarMonthData(events)
    }

    private suspend fun loadScheduledMovements(
        month: YearMonth,
        events: MutableMap<LocalDate, MutableList<CalendarEvent>>
    ) {
        val scheduled = postgrest["Movimiento_Financiero"]
            .select(Columns.raw(SCHEDULED_SELECT)) {
                filter { eq("is_scheduled", true) }
            }
            .decodeList<ScheduledMovementCalendarDto>()

        for (movement in scheduled) {
            val interval = RecurrenceInterval.fromDb(movement.recurrenceInterval)
            val endDate = movement.recurrenceEndDate?.take(10)?.let { parseDate(it) }
            val dates = ScheduledOccurrenceExpander.expandInMonth(
                anchorIso = movement.fecha,
                interval = interval,
                endDate = endDate,
                month = month
            )
            val title = movement.descripcion?.takeIf { it.isNotBlank() }
                ?: movement.categoria?.nombre
                ?: "Movimiento"
            val isExpense = movement.tipo.equals("EGRESO", ignoreCase = true)
            for (date in dates) {
                events.getOrPut(date) { mutableListOf() }.add(
                    CalendarEvent(
                        date = date,
                        title = title,
                        subtitle = movement.categoria?.nombre,
                        amount = movement.monto,
                        type = CalendarEventType.SCHEDULED_MOVEMENT,
                        isExpense = isExpense
                    )
                )
            }
        }
    }

    private suspend fun loadCardPayments(
        month: YearMonth,
        events: MutableMap<LocalDate, MutableList<CalendarEvent>>
    ) {
        val tarjetas = postgrest["Tarjeta"]
            .select(Columns.raw(CARD_SELECT)) {
                filter { eq("Producto_Financiero.estado", true) }
            }
            .decodeList<TarjetaCalendarDto>()

        for (card in tarjetas) {
            val paymentIso = card.fechaPago ?: continue
            val anchor = parseDate(paymentIso.take(10)) ?: continue
            val paymentDate = ScheduledOccurrenceExpander.cardPaymentDateInMonth(anchor, month)
            val productName = card.producto?.nombreProducto ?: "Tarjeta"
            events.getOrPut(paymentDate) { mutableListOf() }.add(
                CalendarEvent(
                    date = paymentDate,
                    title = productName,
                    subtitle = null,
                    amount = card.saldoActual ?: 0.0,
                    type = CalendarEventType.CARD_PAYMENT,
                    isExpense = true
                )
            )
        }
    }

    private fun parseDate(isoDate: String): LocalDate? = try {
        LocalDate.parse(isoDate, DateTimeFormatter.ISO_LOCAL_DATE)
    } catch (_: Exception) {
        null
    }

    companion object {
        private const val SCHEDULED_SELECT = """
            monto_movimiento,
            tipo_movimiento,
            fecha_movimiento,
            descripcion_movimiento,
            recurrence_interval,
            recurrence_end_date,
            Categoria_Movimiento(nombre_categoria_movimiento)
        """

        private const val CARD_SELECT = """
            fecha_pago,
            saldo_actual,
            Producto_Financiero!inner(nombre_producto, estado)
        """
    }
}
