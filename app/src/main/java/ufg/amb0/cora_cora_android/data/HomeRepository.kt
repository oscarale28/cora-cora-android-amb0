package ufg.amb0.cora_cora_android.data

import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import ufg.amb0.cora_cora_android.config.SupabaseClient
import ufg.amb0.cora_cora_android.data.dto.CreditoDto
import ufg.amb0.cora_cora_android.data.dto.CuentaDto
import ufg.amb0.cora_cora_android.data.dto.CuentaSaldoDto
import ufg.amb0.cora_cora_android.data.dto.HomeData
import ufg.amb0.cora_cora_android.data.dto.MetaAhorroDto
import ufg.amb0.cora_cora_android.data.dto.MovimientoFinancieroDto
import ufg.amb0.cora_cora_android.data.dto.ProductSummary
import ufg.amb0.cora_cora_android.data.dto.ProductoFinancieroDto
import ufg.amb0.cora_cora_android.data.dto.ProductoIdDto
import ufg.amb0.cora_cora_android.data.dto.TarjetaDto
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import java.time.Instant

class HomeRepository {

    private val postgrest get() = SupabaseClient.postgrest

    suspend fun loadHomeData(userId: String): HomeData = coroutineScope {
        val balanceDeferred = async { getTotalBalance(userId) }
        val productsDeferred = async { getProductsSummary(userId, 3) }
        val goalDeferred = async { getTopGoal(userId) }
        val cardDeferred = async { getPrimaryCard(userId) }
        val scheduledDeferred = async { getScheduledPayments(userId) }
        val activityDeferred = async { getRecentActivity(userId, 5) }

        HomeData(
            totalBalance = balanceDeferred.await(),
            products = productsDeferred.await(),
            topGoal = goalDeferred.await(),
            primaryCard = cardDeferred.await(),
            scheduledPayments = scheduledDeferred.await(),
            recentActivity = activityDeferred.await()
        )
    }

    suspend fun getTotalBalance(userId: String): Double {
        val productos = postgrest["Producto_Financiero"]
            .select(Columns.list("id_producto")) {
                filter { eq("id_usuario", userId) }
            }
            .decodeList<ProductoIdDto>()

        if (productos.isEmpty()) return 0.0

        val ids = productos.map { it.idProducto }
        val cuentas = postgrest["Cuenta"]
            .select(Columns.list("saldo")) {
                filter { isIn("id_producto_financiero", ids) }
            }
            .decodeList<CuentaSaldoDto>()

        return cuentas.sumOf { it.saldo ?: 0.0 }
    }

    suspend fun getProductsSummary(userId: String, limit: Int): List<ProductSummary> {
        val productos = postgrest["Producto_Financiero"]
            .select {
                filter {
                    eq("id_usuario", userId)
                    eq("estado", true)
                }
                order("fecha_creacion", Order.ASCENDING)
                limit(limit.toLong())
            }
            .decodeList<ProductoFinancieroDto>()

        if (productos.isEmpty()) return emptyList()

        val ids = productos.map { it.idProducto }
        val cuentas = postgrest["Cuenta"]
            .select {
                filter { isIn("id_producto_financiero", ids) }
            }
            .decodeList<CuentaDto>()
        val tarjetas = postgrest["Tarjeta"]
            .select {
                filter { isIn("id_producto_financiero", ids) }
            }
            .decodeList<TarjetaDto>()
        val creditos = postgrest["Credito"]
            .select {
                filter { isIn("id_producto_financiero", ids) }
            }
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

    suspend fun getTopGoal(userId: String): MetaAhorroDto? {
        val metas = postgrest["Meta_Ahorro"]
            .select {
                filter { eq("id_usuario", userId) }
            }
            .decodeList<MetaAhorroDto>()

        return metas
            .filter { it.montoObjetivo > 0 }
            .maxByOrNull { it.montoActual / it.montoObjetivo }
    }

    suspend fun getPrimaryCard(userId: String): TarjetaDto? {
        return postgrest["Tarjeta"]
            .select(Columns.raw("*, Producto_Financiero!inner(*)")) {
                filter {
                    eq("Producto_Financiero.id_usuario", userId)
                    eq("Producto_Financiero.estado", true)
                }
                order("fecha_pago", Order.ASCENDING)
                limit(1)
            }
            .decodeList<TarjetaDto>()
            .firstOrNull()
    }

    suspend fun getScheduledPayments(userId: String, limit: Int = 10): List<MovimientoFinancieroDto> {
        val now = Instant.now().toString()
        return postgrest["Movimiento_Financiero"]
            .select(Columns.raw(MOVEMENT_SELECT_COLUMNS)) {
                filter {
                    eq("Producto_Financiero.id_usuario", userId)
                    eq("is_scheduled", true)
                    gte("fecha_movimiento", now)
                }
                order("fecha_movimiento", Order.ASCENDING)
                limit(limit.toLong())
            }
            .decodeList<MovimientoFinancieroDto>()
    }

    suspend fun getRecentActivity(userId: String, limit: Int): List<MovimientoFinancieroDto> {
        return postgrest["Movimiento_Financiero"]
            .select(Columns.raw(MOVEMENT_SELECT_COLUMNS)) {
                filter {
                    eq("Producto_Financiero.id_usuario", userId)
                    eq("is_scheduled", false)
                }
                order("fecha_movimiento", Order.DESCENDING)
                limit(limit.toLong())
            }
            .decodeList<MovimientoFinancieroDto>()
    }

    companion object {
        private const val MOVEMENT_SELECT_COLUMNS = """
            id_movimiento_financiero,
            monto_movimiento,
            tipo_movimiento,
            fecha_movimiento,
            descripcion_movimiento,
            is_scheduled,
            recurrence_interval,
            recurrence_end_date,
            Categoria_Movimiento(nombre_categoria_movimiento),
            Producto_Financiero!inner(id_usuario)
        """
    }
}
