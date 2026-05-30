package ufg.amb0.cora_cora_android.ui.home

import ufg.amb0.cora_cora_android.R
import ufg.amb0.cora_cora_android.data.dto.HomeData
import ufg.amb0.cora_cora_android.data.dto.MetaAhorroDto
import ufg.amb0.cora_cora_android.data.dto.MovimientoFinancieroDto
import ufg.amb0.cora_cora_android.data.dto.ProductSummary
import ufg.amb0.cora_cora_android.data.dto.TarjetaDto
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object HomeMapper {

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)
    private val shortDateFormat = DateTimeFormatter.ofPattern("d MMM", Locale("es", "ES"))
    private val dueDateFormat = DateTimeFormatter.ofPattern("d MMM", Locale("es", "ES"))

    fun toRewardItems(products: List<ProductSummary>): List<RewardItem> =
        products.mapIndexed { index, summary ->
            RewardItem(
                label = summary.producto.nombreProducto,
                value = currencyFormat.format(summary.displayAmount),
                subtitle = summary.typeLabel,
                iconRes = iconForType(summary.typeLabel),
                isDark = index == 0
            )
        }

    fun toScheduledItems(movements: List<MovimientoFinancieroDto>): List<ScheduledPaymentItem> =
        movements.map { movement ->
            ScheduledPaymentItem(
                title = movement.descripcion?.takeIf { it.isNotBlank() }
                    ?: movement.categoria?.nombre
                    ?: "Pago programado",
                subtitle = movement.categoria?.nombre ?: "",
                amount = formatAmount(movement.monto, movement.tipo),
                date = formatShortDate(movement.fecha),
                iconRes = R.drawable.ic_home_filled,
                iconBackgroundColorRes = R.color.indigo_50,
                iconTintColorRes = R.color.indigo_600
            )
        }

    fun toActivityItems(movements: List<MovimientoFinancieroDto>): List<ActivityItem> =
        movements.map { movement ->
            val isIncome = movement.tipo.equals("INGRESO", ignoreCase = true)
            ActivityItem(
                title = movement.descripcion?.takeIf { it.isNotBlank() } ?: "Movimiento",
                category = movement.categoria?.nombre ?: "",
                amount = formatAmount(movement.monto, movement.tipo),
                iconRes = if (isIncome) R.drawable.ic_trending_up else R.drawable.ic_wallet,
                iconBackgroundColorRes = if (isIncome) R.color.green_50 else R.color.orange_100,
                iconTintColorRes = if (isIncome) R.color.green_600 else R.color.orange_600
            )
        }

    fun goalProgressPercent(goal: MetaAhorroDto?): Int {
        if (goal == null || goal.montoObjetivo <= 0) return 0
        val ratio = (goal.montoActual / goal.montoObjetivo).coerceIn(0.0, 1.0)
        return (ratio * 100).toInt()
    }

    fun formatDueDate(card: TarjetaDto?): String? {
        val fecha = card?.fechaPago ?: return null
        return try {
            val date = LocalDate.parse(fecha.take(10))
            "Vence ${dueDateFormat.format(date)}"
        } catch (_: Exception) {
            null
        }
    }

    private fun iconForType(typeLabel: String): Int = when {
        typeLabel.contains("Tarjeta", ignoreCase = true) -> R.drawable.ic_credit_card
        typeLabel.contains("Crédito", ignoreCase = true) ||
            typeLabel.contains("Credito", ignoreCase = true) -> R.drawable.ic_pie_chart
        else -> R.drawable.ic_savings
    }

    private fun formatAmount(amount: Double, tipo: String): String {
        val formatted = currencyFormat.format(amount)
        return when (tipo.uppercase()) {
            "INGRESO" -> "+$formatted"
            "EGRESO" -> "-$formatted"
            else -> formatted
        }
    }

    private fun formatShortDate(isoDate: String): String = try {
        val date = LocalDate.parse(isoDate.take(10))
        shortDateFormat.format(date)
    } catch (_: Exception) {
        isoDate.take(10)
    }
}
