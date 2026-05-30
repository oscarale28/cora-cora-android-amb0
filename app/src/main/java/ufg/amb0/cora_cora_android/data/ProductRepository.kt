package ufg.amb0.cora_cora_android.data

import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import ufg.amb0.cora_cora_android.config.SupabaseClient
import ufg.amb0.cora_cora_android.data.product.ProductDraft
import ufg.amb0.cora_cora_android.data.product.ProductType

class ProductRepository {

    private val postgrest get() = SupabaseClient.postgrest

    suspend fun saveProduct(draft: ProductDraft) {
        when (draft.type) {
            ProductType.SAVINGS -> createCuenta(
                nombre = draft.name,
                tipoCuenta = draft.accountType ?: "AHORROS",
                saldoInicial = draft.startingBalance,
                descripcion = draft.description
            )
            ProductType.CREDIT_CARD, ProductType.DEBIT_CARD -> createTarjeta(
                nombre = draft.name,
                descripcion = draft.description,
                fechaCorte = draft.closingDate ?: todayIsoDate(),
                fechaPago = draft.paymentDueDate ?: todayIsoDatePlusDays(30),
                limiteCredito = draft.creditLimit ?: 0.0,
                saldoActual = draft.currentBalance ?: 0.0
            )
        }
    }

    private suspend fun createCuenta(
        nombre: String,
        tipoCuenta: String,
        saldoInicial: Double,
        descripcion: String?
    ) {
        val userId = SupabaseClient.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Usuario no autenticado")

        val producto = postgrest["Producto_Financiero"].insert(
            buildJsonObject {
                put("id_usuario", userId)
                put("nombre_producto", nombre)
                put("descripcion", descripcion)
                put("estado", true)
            }
        ) {
            select()
        }.decodeSingle<ProductInsertResponse>()

        postgrest["Cuenta"].insert(
            buildJsonObject {
                put("tipo_cuenta", tipoCuenta)
                put("saldo", saldoInicial)
                put("id_producto_financiero", producto.idProducto)
            }
        )
    }

    private suspend fun createTarjeta(
        nombre: String,
        descripcion: String?,
        fechaCorte: String,
        fechaPago: String,
        limiteCredito: Double,
        saldoActual: Double
    ) {
        val userId = SupabaseClient.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Usuario no autenticado")

        val producto = postgrest["Producto_Financiero"].insert(
            buildJsonObject {
                put("id_usuario", userId)
                put("nombre_producto", nombre)
                put("descripcion", descripcion)
                put("estado", true)
            }
        ) {
            select()
        }.decodeSingle<ProductInsertResponse>()

        postgrest["Tarjeta"].insert(
            buildJsonObject {
                put("fecha_corte", fechaCorte.take(10))
                put("fecha_pago", fechaPago.take(10))
                put("limite_credito", limiteCredito)
                put("saldo_actual", saldoActual)
                put("id_producto_financiero", producto.idProducto)
            }
        )
    }

    @kotlinx.serialization.Serializable
    private data class ProductInsertResponse(
        @kotlinx.serialization.SerialName("id_producto") val idProducto: String
    )

    private fun todayIsoDate(): String {
        return java.time.LocalDate.now().toString()
    }

    private fun todayIsoDatePlusDays(days: Long): String {
        return java.time.LocalDate.now().plusDays(days).toString()
    }
}
