package ufg.amb0.cora_cora_android.data

import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import ufg.amb0.cora_cora_android.config.SupabaseClient
import ufg.amb0.cora_cora_android.data.dto.CuentaForGoalDto
import ufg.amb0.cora_cora_android.data.dto.MetaAhorroDto

class GoalRepository {

    private val postgrest get() = SupabaseClient.postgrest

    suspend fun getUserGoals(): List<MetaAhorroDto> {
        val userId = SupabaseClient.auth.currentUserOrNull()?.id ?: return emptyList()
        return postgrest["Meta_Ahorro"]
            .select {
                filter { eq("id_usuario", userId) }
            }
            .decodeList<MetaAhorroDto>()
            .sortedByDescending { goal ->
                if (goal.montoObjetivo > 0) goal.montoActual / goal.montoObjetivo else 0.0
            }
    }

    suspend fun getUserCuentasForGoals(): List<CuentaForGoalDto> {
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

    suspend fun createGoal(
        nombre: String,
        montoObjetivo: Double,
        montoActual: Double,
        fechaInicioIso: String,
        fechaFinIso: String,
        idCuentaOrigen: String
    ) {
        val userId = SupabaseClient.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Usuario no autenticado")

        // RLS en Cuenta ya limita al dueño; no filtrar por Producto_Financiero (evita embed parcial en JSON).
        val cuenta = postgrest["Cuenta"]
            .select(Columns.list("saldo")) {
                filter { eq("id_cuenta", idCuentaOrigen) }
            }
            .decodeList<CuentaSaldoRow>()
            .firstOrNull()
            ?: throw IllegalStateException("Cuenta no válida")

        val saldo = cuenta.saldo ?: 0.0
        if (montoActual > saldo) {
            throw IllegalStateException(
                "El monto ahorrado no puede superar el saldo de la cuenta ($${"%.2f".format(saldo)})"
            )
        }

        postgrest["Meta_Ahorro"].insert(
            buildJsonObject {
                put("nombre_meta_ahorro", nombre)
                put("monto_objetivo_meta_ahorro", montoObjetivo)
                put("monto_actual_meta_ahorro", montoActual)
                put("fecha_inicio_meta", fechaInicioIso)
                put("fecha_fin_meta", fechaFinIso)
                put("id_cuenta_origen", idCuentaOrigen)
                put("id_usuario", userId)
            }
        )
    }

    suspend fun getGoalById(idMetaAhorro: String): MetaAhorroDto? {
        val userId = SupabaseClient.auth.currentUserOrNull()?.id ?: return null
        return postgrest["Meta_Ahorro"]
            .select {
                filter {
                    eq("id_meta_ahorro", idMetaAhorro)
                    eq("id_usuario", userId)
                }
            }
            .decodeList<MetaAhorroDto>()
            .firstOrNull()
    }

    suspend fun contributeToGoal(idMetaAhorro: String, additionalAmount: Double) {
        val userId = SupabaseClient.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Usuario no autenticado")

        if (additionalAmount <= 0) {
            throw IllegalStateException("Ingresá un monto mayor a cero")
        }

        val meta = getGoalById(idMetaAhorro)
            ?: throw IllegalStateException("Meta no encontrada")

        val idCuenta = meta.idCuentaOrigen
            ?: throw IllegalStateException("La meta no tiene cuenta vinculada")

        val newActual = meta.montoActual + additionalAmount
        if (newActual > meta.montoObjetivo) {
            throw IllegalStateException(
                "El ahorro total no puede superar la meta ($${"%.2f".format(meta.montoObjetivo)})"
            )
        }

        val cuenta = postgrest["Cuenta"]
            .select(Columns.list("saldo")) {
                filter { eq("id_cuenta", idCuenta) }
            }
            .decodeList<CuentaSaldoRow>()
            .firstOrNull()
            ?: throw IllegalStateException("Cuenta no válida")

        val saldo = cuenta.saldo ?: 0.0
        if (newActual > saldo) {
            throw IllegalStateException(
                "El ahorro total no puede superar el saldo de la cuenta ($${"%.2f".format(saldo)})"
            )
        }

        postgrest["Meta_Ahorro"].update(
            buildJsonObject { put("monto_actual_meta_ahorro", newActual) }
        ) {
            filter {
                eq("id_meta_ahorro", idMetaAhorro)
                eq("id_usuario", userId)
            }
        }
    }

    @Serializable
    private data class CuentaSaldoRow(
        @SerialName("saldo") val saldo: Double? = null
    )

    companion object {
        private const val CUENTA_SELECT = """
            id_cuenta,
            saldo,
            tipo_cuenta,
            Producto_Financiero!inner(nombre_producto, id_usuario, estado)
        """
    }
}
