package ufg.amb0.cora_cora_android.data

import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import ufg.amb0.cora_cora_android.config.SupabaseClient
import ufg.amb0.cora_cora_android.data.dto.CuentaForGoalDto
import ufg.amb0.cora_cora_android.data.dto.TarjetaPaymentDto
import java.time.Instant

class CardPaymentRepository {

    private val postgrest get() = SupabaseClient.postgrest

    suspend fun getUserCuentas(): List<CuentaForGoalDto> {
        val userId = SupabaseClient.auth.currentUserOrNull()?.id ?: return emptyList()
        return postgrest["Cuenta"]
            .select(Columns.raw(CUENTA_SELECT)) {
                filter {
                    eq("Producto_Financiero.id_usuario", userId)
                    eq("Producto_Financiero.estado", true)
                }
            }
            .decodeList<CuentaForGoalDto>()
    }

    suspend fun getTarjetaForProduct(idProducto: String): TarjetaPaymentDto? {
        val userId = SupabaseClient.auth.currentUserOrNull()?.id ?: return null
        val producto = postgrest["Producto_Financiero"]
            .select(Columns.list("id_producto")) {
                filter {
                    eq("id_producto", idProducto)
                    eq("id_usuario", userId)
                    eq("estado", true)
                }
            }
            .decodeList<ProductIdRow>()
            .firstOrNull() ?: return null

        return postgrest["Tarjeta"]
            .select(Columns.raw(TARJETA_SELECT)) {
                filter { eq("id_producto_financiero", producto.idProducto) }
            }
            .decodeList<TarjetaPaymentDto>()
            .firstOrNull()
    }

    suspend fun payCardBalance(
        tarjetaProductId: String,
        cuentaOrigenId: String,
        monto: Double
    ) {
        if (SupabaseClient.auth.currentUserOrNull()?.id == null) {
            throw IllegalStateException("Usuario no autenticado")
        }

        if (monto <= 0) {
            throw IllegalStateException("Ingresá un monto mayor a cero")
        }

        val tarjeta = getTarjetaForProduct(tarjetaProductId)
            ?: throw IllegalStateException("Tarjeta no encontrada")

        val cardBalance = tarjeta.saldoActual ?: 0.0
        if (cardBalance <= 0) {
            throw IllegalStateException("La tarjeta no tiene saldo pendiente")
        }
        if (monto > cardBalance) {
            throw IllegalStateException(
                "El monto no puede superar el saldo de la tarjeta ($${"%.2f".format(cardBalance)})"
            )
        }

        val cuenta = postgrest["Cuenta"]
            .select(Columns.raw(CUENTA_PAYMENT_SELECT)) {
                filter { eq("id_cuenta", cuentaOrigenId) }
            }
            .decodeList<CuentaPaymentRow>()
            .firstOrNull()
            ?: throw IllegalStateException("Cuenta no válida")

        val cuentaSaldo = cuenta.saldo ?: 0.0
        if (monto > cuentaSaldo) {
            throw IllegalStateException(
                "Saldo insuficiente en la cuenta ($${"%.2f".format(cuentaSaldo)})"
            )
        }

        val cuentaProductId = cuenta.idProductoFinanciero
            ?: throw IllegalStateException("Cuenta sin producto vinculado")

        val tarjetaId = tarjeta.idTarjeta
            ?: throw IllegalStateException("Tarjeta sin identificador")

        val newCuentaSaldo = cuentaSaldo - monto
        val newCardBalance = (cardBalance - monto).coerceAtLeast(0.0)
        val fechaIso = Instant.now().toString()
        val cuentaNombre = cuenta.producto?.nombreProducto ?: "Cuenta"
        val tarjetaNombre = tarjeta.producto?.nombreProducto ?: "Tarjeta"

        postgrest["Cuenta"].update(buildJsonObject { put("saldo", newCuentaSaldo) }) {
            filter { eq("id_cuenta", cuentaOrigenId) }
        }

        postgrest["Tarjeta"].update(buildJsonObject { put("saldo_actual", newCardBalance) }) {
            filter { eq("id_tarjeta", tarjetaId) }
        }

        val categoriaId = resolveCategoryId()

        val egresoPayload = buildJsonObject {
            put("id_producto_financiero", cuentaProductId)
            put("monto_movimiento", monto)
            put("tipo_movimiento", "EGRESO")
            put("fecha_movimiento", fechaIso)
            put("descripcion_movimiento", "Pago de tarjeta: $tarjetaNombre")
            put("is_scheduled", false)
            put("recurrence_interval", "NONE")
            categoriaId?.let { put("id_categoria_movimiento", it) }
        }
        postgrest["Movimiento_Financiero"].insert(egresoPayload)

        val ingresoPayload = buildJsonObject {
            put("id_producto_financiero", tarjetaProductId)
            put("monto_movimiento", monto)
            put("tipo_movimiento", "INGRESO")
            put("fecha_movimiento", fechaIso)
            put("descripcion_movimiento", "Pago desde $cuentaNombre")
            put("is_scheduled", false)
            put("recurrence_interval", "NONE")
            categoriaId?.let { put("id_categoria_movimiento", it) }
        }
        postgrest["Movimiento_Financiero"].insert(ingresoPayload)
    }

    private suspend fun resolveCategoryId(): String? {
        return postgrest["Categoria_Movimiento"]
            .select(Columns.list("id_categoria_movimiento")) {
                filter { eq("estado", true) }
                limit(1)
            }
            .decodeList<CategoryIdRow>()
            .firstOrNull()
            ?.id
    }

    @Serializable
    private data class ProductIdRow(
        @SerialName("id_producto") val idProducto: String
    )

    @Serializable
    private data class CategoryIdRow(
        @SerialName("id_categoria_movimiento") val id: String
    )

    @Serializable
    private data class CuentaPaymentRow(
        @SerialName("id_cuenta") val idCuenta: String? = null,
        @SerialName("id_producto_financiero") val idProductoFinanciero: String? = null,
        @SerialName("saldo") val saldo: Double? = null,
        @SerialName("Producto_Financiero") val producto: ProductoNameRow? = null
    )

    @Serializable
    private data class ProductoNameRow(
        @SerialName("nombre_producto") val nombreProducto: String? = null
    )

    companion object {
        private const val CUENTA_SELECT = """
            id_cuenta,
            saldo,
            tipo_cuenta,
            Producto_Financiero!inner(nombre_producto, id_usuario, estado)
        """

        private const val CUENTA_PAYMENT_SELECT = """
            id_cuenta,
            id_producto_financiero,
            saldo,
            Producto_Financiero(nombre_producto)
        """

        private const val TARJETA_SELECT = """
            id_tarjeta,
            id_producto_financiero,
            saldo_actual,
            Producto_Financiero(nombre_producto)
        """
    }
}
