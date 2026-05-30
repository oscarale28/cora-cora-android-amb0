package ufg.amb0.cora_cora_android.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductoFinancieroDto(
    @SerialName("id_producto") val idProducto: String,
    @SerialName("id_usuario") val idUsuario: String? = null,
    @SerialName("nombre_producto") val nombreProducto: String,
    @SerialName("descripcion") val descripcion: String? = null,
    @SerialName("estado") val estado: Boolean? = null,
    @SerialName("fecha_creacion") val fechaCreacion: String? = null
)

@Serializable
data class ProductoIdDto(
    @SerialName("id_producto") val idProducto: String
)

@Serializable
data class CuentaDto(
    @SerialName("id_cuenta") val idCuenta: String? = null,
    @SerialName("id_producto_financiero") val idProductoFinanciero: String,
    @SerialName("saldo") val saldo: Double? = null,
    @SerialName("tipo_cuenta") val tipoCuenta: String? = null
)

@Serializable
data class CuentaSaldoDto(
    @SerialName("saldo") val saldo: Double? = null
)

@Serializable
data class TarjetaDto(
    @SerialName("id_tarjeta") val idTarjeta: String? = null,
    @SerialName("id_producto_financiero") val idProductoFinanciero: String,
    @SerialName("fecha_corte") val fechaCorte: String? = null,
    @SerialName("fecha_pago") val fechaPago: String? = null,
    @SerialName("limite_credito") val limiteCredito: Double? = null,
    @SerialName("saldo_actual") val saldoActual: Double? = null,
    @SerialName("Producto_Financiero") val producto: ProductoFinancieroDto? = null
)

@Serializable
data class CreditoDto(
    @SerialName("id_credito") val idCredito: String? = null,
    @SerialName("id_producto_financiero") val idProductoFinanciero: String,
    @SerialName("monto_prestamo") val montoPrestamo: Double? = null,
    @SerialName("tasa_interes") val tasaInteres: Double? = null,
    @SerialName("plazo_meses") val plazoMeses: Int? = null,
    @SerialName("fecha_inicio") val fechaInicio: String? = null
)

enum class ProductKind {
    CUENTA,
    TARJETA,
    CREDITO,
    UNKNOWN
}

data class ProductDetailData(
    val producto: ProductoFinancieroDto,
    val kind: ProductKind,
    val typeLabel: String,
    val displayAmount: Double,
    val cuenta: CuentaDto? = null,
    val tarjeta: TarjetaDto? = null,
    val credito: CreditoDto? = null,
    val metasAsignado: Double = 0.0,
    val programadoTotal: Double = 0.0
)

@Serializable
data class MetaAhorroDto(
    @SerialName("id_meta_ahorro") val idMetaAhorro: String,
    @SerialName("nombre_meta_ahorro") val nombreMetaAhorro: String,
    @SerialName("monto_actual_meta_ahorro") val montoActual: Double,
    @SerialName("monto_objetivo_meta_ahorro") val montoObjetivo: Double,
    @SerialName("fecha_inicio_meta") val fechaInicioMeta: String? = null,
    @SerialName("fecha_fin_meta") val fechaFinMeta: String? = null,
    @SerialName("id_cuenta_origen") val idCuentaOrigen: String? = null
)

@Serializable
data class ProductoForGoalDto(
    @SerialName("nombre_producto") val nombreProducto: String? = null
)

/** Tarjeta con embed parcial de producto (solo nombre). */
@Serializable
data class TarjetaPaymentDto(
    @SerialName("id_tarjeta") val idTarjeta: String? = null,
    @SerialName("id_producto_financiero") val idProductoFinanciero: String,
    @SerialName("saldo_actual") val saldoActual: Double? = null,
    @SerialName("Producto_Financiero") val producto: ProductoForGoalDto? = null
)

@Serializable
data class CuentaForGoalDto(
    @SerialName("id_cuenta") val idCuenta: String,
    @SerialName("saldo") val saldo: Double? = null,
    @SerialName("tipo_cuenta") val tipoCuenta: String? = null,
    @SerialName("Producto_Financiero") val producto: ProductoForGoalDto? = null
)

@Serializable
data class CategoriaMovimientoDto(
    @SerialName("id_categoria_movimiento") val id: String? = null,
    @SerialName("nombre_categoria_movimiento") val nombre: String? = null
)

@Serializable
data class MovimientoFinancieroDto(
    @SerialName("id_movimiento_financiero") val id: String,
    @SerialName("monto_movimiento") val monto: Double,
    @SerialName("tipo_movimiento") val tipo: String,
    @SerialName("fecha_movimiento") val fecha: String,
    @SerialName("descripcion_movimiento") val descripcion: String? = null,
    @SerialName("is_scheduled") val isScheduled: Boolean? = null,
    @SerialName("recurrence_interval") val recurrenceInterval: String? = null,
    @SerialName("recurrence_end_date") val recurrenceEndDate: String? = null,
    @SerialName("Categoria_Movimiento") val categoria: CategoriaMovimientoDto? = null,
    @SerialName("Producto_Financiero") val producto: ProductoFinancieroNestedDto? = null
)

@Serializable
data class ProductoFinancieroNestedDto(
    @SerialName("id_usuario") val idUsuario: String? = null
)

data class ProductSummary(
    val producto: ProductoFinancieroDto,
    val typeLabel: String,
    val displayAmount: Double
)

data class HomeData(
    val totalBalance: Double,
    val products: List<ProductSummary>,
    val topGoal: MetaAhorroDto?,
    val primaryCard: TarjetaDto?,
    val scheduledPayments: List<MovimientoFinancieroDto>,
    val recentActivity: List<MovimientoFinancieroDto>
)
