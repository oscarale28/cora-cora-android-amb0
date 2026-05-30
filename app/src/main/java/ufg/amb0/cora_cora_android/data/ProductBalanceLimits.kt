package ufg.amb0.cora_cora_android.data

import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ufg.amb0.cora_cora_android.config.SupabaseClient

object ProductBalanceLimits {

    /**
     * Valida que un egreso no supere el saldo de cuenta ni el crédito disponible de tarjeta.
     * Los movimientos programados no se validan contra saldo actual.
     */
    suspend fun requireExpenseAllowed(
        productoId: String,
        monto: Double,
        isScheduled: Boolean
    ) {
        if (isScheduled || monto <= 0) return

        val postgrest = SupabaseClient.postgrest

        val cuenta = postgrest["Cuenta"]
            .select(Columns.list("saldo")) {
                filter { eq("id_producto_financiero", productoId) }
            }
            .decodeList<CuentaSaldoRow>()
            .firstOrNull()

        if (cuenta != null) {
            val saldo = cuenta.saldo ?: 0.0
            if (monto > saldo) {
                throw IllegalStateException(
                    "Saldo insuficiente en la cuenta. Disponible: $${formatMoney(saldo)}"
                )
            }
            return
        }

        val tarjeta = postgrest["Tarjeta"]
            .select(Columns.list("saldo_actual", "limite_credito")) {
                filter { eq("id_producto_financiero", productoId) }
            }
            .decodeList<TarjetaLimitRow>()
            .firstOrNull() ?: return

        val used = tarjeta.saldoActual ?: 0.0
        val limit = tarjeta.limiteCredito ?: 0.0
        val available = (limit - used).coerceAtLeast(0.0)
        if (monto > available) {
            throw IllegalStateException(
                "Supera el crédito disponible. Disponible: $${formatMoney(available)}"
            )
        }
    }

    private fun formatMoney(value: Double): String = "%.2f".format(value)

    @Serializable
    private data class CuentaSaldoRow(
        @SerialName("saldo") val saldo: Double? = null
    )

    @Serializable
    private data class TarjetaLimitRow(
        @SerialName("saldo_actual") val saldoActual: Double? = null,
        @SerialName("limite_credito") val limiteCredito: Double? = null
    )
}
