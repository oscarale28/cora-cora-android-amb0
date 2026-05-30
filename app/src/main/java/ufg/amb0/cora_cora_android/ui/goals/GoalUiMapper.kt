package ufg.amb0.cora_cora_android.ui.goals

import ufg.amb0.cora_cora_android.data.dto.MetaAhorroDto
import ufg.amb0.cora_cora_android.ui.home.HomeMapper
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

object GoalUiMapper {

    fun progressPercent(goal: MetaAhorroDto): Int = HomeMapper.goalProgressPercent(goal)

    fun isOnTrack(goal: MetaAhorroDto): Boolean {
        val start = parseDate(goal.fechaInicioMeta) ?: return progressPercent(goal) >= 50
        val end = parseDate(goal.fechaFinMeta) ?: return true
        val today = LocalDate.now()
        if (today.isAfter(end)) return progressPercent(goal) >= 100
        val totalDays = ChronoUnit.DAYS.between(start, end).coerceAtLeast(1)
        val elapsedDays = ChronoUnit.DAYS.between(start, today).coerceAtLeast(0)
        val timeRatio = (elapsedDays.toDouble() / totalDays).coerceIn(0.0, 1.0)
        val moneyRatio = if (goal.montoObjetivo > 0) {
            (goal.montoActual / goal.montoObjetivo).coerceIn(0.0, 1.0)
        } else 0.0
        return moneyRatio >= timeRatio - 0.05
    }

    private fun parseDate(iso: String?): LocalDate? {
        if (iso.isNullOrBlank()) return null
        return try {
            LocalDate.parse(iso.take(10), DateTimeFormatter.ISO_LOCAL_DATE)
        } catch (_: Exception) {
            null
        }
    }
}
