package ufg.amb0.cora_cora_android.data

import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import ufg.amb0.cora_cora_android.config.SupabaseClient
import ufg.amb0.cora_cora_android.data.dto.CreditoDto
import ufg.amb0.cora_cora_android.data.dto.CuentaDto
import ufg.amb0.cora_cora_android.data.dto.MovimientoFinancieroDto
import ufg.amb0.cora_cora_android.data.dto.ProductDetailData
import ufg.amb0.cora_cora_android.data.dto.ProductKind
import ufg.amb0.cora_cora_android.data.dto.ProductSummary
import ufg.amb0.cora_cora_android.data.dto.ProductoFinancieroDto
import ufg.amb0.cora_cora_android.data.dto.TarjetaDto

class WalletRepository {

    private val postgrest get() = SupabaseClient.postgrest

    suspend fun getAllProducts(userId: String): List<ProductSummary> {
        val productos = postgrest["Producto_Financiero"]
            .select {
                filter {
                    eq("id_usuario", userId)
                    eq("estado", true)
                }
                order("fecha_creacion", Order.ASCENDING)
            }
            .decodeList<ProductoFinancieroDto>()

        return mapProductsToSummaries(productos)
    }

    suspend fun getProductDetail(idProducto: String): ProductDetailData? {
        val userId = SupabaseClient.auth.currentUserOrNull()?.id ?: return null

        val producto = postgrest["Producto_Financiero"]
            .select {
                filter {
                    eq("id_producto", idProducto)
                    eq("id_usuario", userId)
                    eq("estado", true)
                }
            }
            .decodeList<ProductoFinancieroDto>()
            .firstOrNull() ?: return null

        val cuenta = postgrest["Cuenta"]
            .select {
                filter { eq("id_producto_financiero", idProducto) }
            }
            .decodeList<CuentaDto>()
            .firstOrNull()

        if (cuenta != null) {
            val metasAsignado = loadMetasAsignado(cuenta.idCuenta)
            val programado = loadProgramadoTotal(idProducto)
            return ProductDetailData(
                producto = producto,
                kind = ProductKind.CUENTA,
                typeLabel = cuenta.tipoCuenta ?: "Cuenta",
                displayAmount = cuenta.saldo ?: 0.0,
                cuenta = cuenta,
                metasAsignado = metasAsignado,
                programadoTotal = programado
            )
        }

        val tarjeta = postgrest["Tarjeta"]
            .select {
                filter { eq("id_producto_financiero", idProducto) }
            }
            .decodeList<TarjetaDto>()
            .firstOrNull()

        if (tarjeta != null) {
            return ProductDetailData(
                producto = producto,
                kind = ProductKind.TARJETA,
                typeLabel = "Tarjeta",
                displayAmount = tarjeta.saldoActual ?: 0.0,
                tarjeta = tarjeta
            )
        }

        val credito = postgrest["Credito"]
            .select {
                filter { eq("id_producto_financiero", idProducto) }
            }
            .decodeList<CreditoDto>()
            .firstOrNull()

        if (credito != null) {
            return ProductDetailData(
                producto = producto,
                kind = ProductKind.CREDITO,
                typeLabel = "Crédito",
                displayAmount = credito.montoPrestamo ?: 0.0,
                credito = credito
            )
        }

        return ProductDetailData(
            producto = producto,
            kind = ProductKind.UNKNOWN,
            typeLabel = "Producto",
            displayAmount = 0.0
        )
    }

    suspend fun getProductMovements(idProducto: String, limit: Int = 50): List<MovimientoFinancieroDto> {
        return postgrest["Movimiento_Financiero"]
            .select(Columns.raw(MOVEMENT_SELECT_COLUMNS)) {
                filter {
                    eq("id_producto_financiero", idProducto)
                    eq("is_scheduled", false)
                }
                order("fecha_movimiento", Order.DESCENDING)
                limit(limit.toLong())
            }
            .decodeList<MovimientoFinancieroDto>()
    }

    private suspend fun loadMetasAsignado(idCuenta: String?): Double {
        if (idCuenta.isNullOrBlank()) return 0.0
        val userId = SupabaseClient.auth.currentUserOrNull()?.id ?: return 0.0
        return postgrest["Meta_Ahorro"]
            .select(Columns.list("monto_actual_meta_ahorro")) {
                filter {
                    eq("id_cuenta_origen", idCuenta)
                    eq("id_usuario", userId)
                }
            }
            .decodeList<MetaMontoRow>()
            .sumOf { it.monto }
    }

    private suspend fun loadProgramadoTotal(idProducto: String): Double {
        return postgrest["Movimiento_Financiero"]
            .select(Columns.list("monto_movimiento")) {
                filter {
                    eq("id_producto_financiero", idProducto)
                    eq("is_scheduled", true)
                }
            }
            .decodeList<MovimientoMontoRow>()
            .sumOf { it.monto }
    }

    private suspend fun mapProductsToSummaries(
        productos: List<ProductoFinancieroDto>
    ): List<ProductSummary> {
        if (productos.isEmpty()) return emptyList()

        val ids = productos.map { it.idProducto }
        val cuentas = postgrest["Cuenta"]
            .select { filter { isIn("id_producto_financiero", ids) } }
            .decodeList<CuentaDto>()
        val tarjetas = postgrest["Tarjeta"]
            .select { filter { isIn("id_producto_financiero", ids) } }
            .decodeList<TarjetaDto>()
        val creditos = postgrest["Credito"]
            .select { filter { isIn("id_producto_financiero", ids) } }
            .decodeList<CreditoDto>()

        val cuentaByProduct = cuentas.associateBy { it.idProductoFinanciero }
        val tarjetaByProduct = tarjetas.associateBy { it.idProductoFinanciero }
        val creditoByProduct = creditos.associateBy { it.idProductoFinanciero }

        return productos.map { producto ->
            val id = producto.idProducto
            when {
                cuentaByProduct[id] != null -> {
                    val cuenta = cuentaByProduct[id]!!
                    ProductSummary(
                        producto = producto,
                        typeLabel = cuenta.tipoCuenta ?: "Cuenta",
                        displayAmount = cuenta.saldo ?: 0.0
                    )
                }
                tarjetaByProduct[id] != null -> {
                    val tarjeta = tarjetaByProduct[id]!!
                    ProductSummary(
                        producto = producto,
                        typeLabel = "Tarjeta",
                        displayAmount = tarjeta.saldoActual ?: 0.0
                    )
                }
                creditoByProduct[id] != null -> {
                    val credito = creditoByProduct[id]!!
                    ProductSummary(
                        producto = producto,
                        typeLabel = "Crédito",
                        displayAmount = credito.montoPrestamo ?: 0.0
                    )
                }
                else -> ProductSummary(
                    producto = producto,
                    typeLabel = "Producto",
                    displayAmount = 0.0
                )
            }
        }
    }

    @kotlinx.serialization.Serializable
    private data class MovimientoMontoRow(
        @kotlinx.serialization.SerialName("monto_movimiento") val monto: Double
    )

    @kotlinx.serialization.Serializable
    private data class MetaMontoRow(
        @kotlinx.serialization.SerialName("monto_actual_meta_ahorro") val monto: Double
    )

    companion object {
        private const val MOVEMENT_SELECT_COLUMNS = """
            id_movimiento_financiero,
            monto_movimiento,
            tipo_movimiento,
            fecha_movimiento,
            descripcion_movimiento,
            is_scheduled,
            Categoria_Movimiento(nombre_categoria_movimiento)
        """
    }
}
