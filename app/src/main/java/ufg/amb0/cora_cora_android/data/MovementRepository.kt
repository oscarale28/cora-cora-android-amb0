package ufg.amb0.cora_cora_android.data

import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import ufg.amb0.cora_cora_android.config.SupabaseClient
import ufg.amb0.cora_cora_android.data.dto.CategoriaMovimientoDto
import ufg.amb0.cora_cora_android.data.dto.ProductoFinancieroDto

class MovementRepository {

    private val postgrest get() = SupabaseClient.postgrest

    suspend fun getCategories(): List<CategoriaMovimientoDto> {
        return postgrest["Categoria_Movimiento"]
            .select {
                filter { eq("estado", true) }
                order("nombre_categoria_movimiento", Order.ASCENDING)
            }
            .decodeList<CategoriaMovimientoDto>()
    }

    suspend fun getUserProducts(): List<ProductoFinancieroDto> {
        val userId = SupabaseClient.auth.currentUserOrNull()?.id
            ?: return emptyList()
        return postgrest["Producto_Financiero"]
            .select {
                filter {
                    eq("id_usuario", userId)
                    eq("estado", true)
                }
                order("nombre_producto", Order.ASCENDING)
            }
            .decodeList<ProductoFinancieroDto>()
    }

    suspend fun createMovement(
        tipo: String,
        categoriaId: String,
        productoId: String,
        monto: Double,
        fechaIso: String,
        descripcion: String?,
        isScheduled: Boolean = false,
        recurrenceInterval: RecurrenceInterval = RecurrenceInterval.NONE,
        recurrenceEndDate: String? = null
    ) {
        val userId = SupabaseClient.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Usuario no autenticado")

        val producto = postgrest["Producto_Financiero"]
            .select(Columns.list("id_producto")) {
                filter {
                    eq("id_producto", productoId)
                    eq("id_usuario", userId)
                }
            }
            .decodeList<ProductIdRow>()
            .firstOrNull()
            ?: throw IllegalStateException("Producto no válido")

        val interval = if (isScheduled) recurrenceInterval else RecurrenceInterval.NONE

        if (tipo.equals("EGRESO", ignoreCase = true)) {
            ProductBalanceLimits.requireExpenseAllowed(
                productoId = producto.idProducto,
                monto = monto,
                isScheduled = isScheduled
            )
        }

        postgrest["Movimiento_Financiero"].insert(
            buildJsonObject {
                put("id_categoria_movimiento", categoriaId)
                put("id_producto_financiero", producto.idProducto)
                put("monto_movimiento", monto)
                put("descripcion_movimiento", descripcion)
                put("fecha_movimiento", fechaIso)
                put("tipo_movimiento", tipo)
                put("is_scheduled", isScheduled)
                put("recurrence_interval", interval.name)
                recurrenceEndDate?.let { put("recurrence_end_date", it) }
            }
        )
    }

    @Serializable
    private data class ProductIdRow(
        @SerialName("id_producto") val idProducto: String
    )
}
