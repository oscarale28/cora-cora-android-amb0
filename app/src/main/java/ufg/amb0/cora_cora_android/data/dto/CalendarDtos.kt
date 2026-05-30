package ufg.amb0.cora_cora_android.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ScheduledMovementCalendarDto(
    @SerialName("monto_movimiento") val monto: Double,
    @SerialName("tipo_movimiento") val tipo: String,
    @SerialName("fecha_movimiento") val fecha: String,
    @SerialName("descripcion_movimiento") val descripcion: String? = null,
    @SerialName("recurrence_interval") val recurrenceInterval: String? = null,
    @SerialName("recurrence_end_date") val recurrenceEndDate: String? = null,
    @SerialName("Categoria_Movimiento") val categoria: CategoriaMovimientoDto? = null
)

@Serializable
data class TarjetaCalendarDto(
    @SerialName("fecha_pago") val fechaPago: String? = null,
    @SerialName("saldo_actual") val saldoActual: Double? = null,
    @SerialName("Producto_Financiero") val producto: ProductoNombreDto? = null
)

@Serializable
data class ProductoNombreDto(
    @SerialName("nombre_producto") val nombreProducto: String? = null
)
