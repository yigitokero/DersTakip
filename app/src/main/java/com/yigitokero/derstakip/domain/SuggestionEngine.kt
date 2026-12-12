package com.yigitokero.derstakip.domain

import com.yigitokero.derstakip.data.local.entity.TaskEntity
import com.yigitokero.derstakip.domain.model.Difficulty
import com.yigitokero.derstakip.domain.model.EnergyLevel
import com.yigitokero.derstakip.domain.model.Importance
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class SuggestionEngine {

    fun suggest(
        today: LocalDate,
        availableMinutes: Int,
        energy: EnergyLevel,
        tasks: List<TaskEntity>,
        rejectedIds: Set<Long>,
    ): TaskEntity? {
        val allowedDifficulties = when (energy) {
            EnergyLevel.LOW -> setOf(Difficulty.EASY)
            EnergyLevel.MEDIUM -> setOf(Difficulty.EASY, Difficulty.MEDIUM)
            EnergyLevel.HIGH -> Difficulty.entries.toSet()
        }
        val candidates = tasks.filter { task ->
            !task.isCompleted &&
                task.id !in rejectedIds &&
                task.estimatedMinutes in 1..availableMinutes &&
                task.difficulty in allowedDifficulties
        }
        if (candidates.isEmpty()) return null

        return candidates.maxWithOrNull(
            compareBy<TaskEntity> { score(it, today, availableMinutes, energy) }
                .thenByDescending { it.dueDate.toEpochDay() }
                .thenBy { it.importance.ordinal }
                .thenBy { -it.estimatedMinutes }
        )
    }

    fun reason(task: TaskEntity, today: LocalDate, energy: EnergyLevel): String {
        val days = ChronoUnit.DAYS.between(today, task.dueDate)
        return when {
            days < 0 -> "Son tarihi geçti, önce bunu tamamlamalısın."
            days == 0L -> "Bugün son gün. Kısa bir çalışmayla yetişebilirsin."
            days == 1L -> "Yarın son gün, bugün başlamak iyi olur."
            days <= 3L -> "Son tarih yaklaşıyor ve önceliği yüksek."
            task.importance == Importance.HIGH -> "Yüksek öncelikli bir görev."
            energy == EnergyLevel.HIGH && task.difficulty == Difficulty.HARD -> "Enerjin yüksek; zor göreve hazırsın."
            energy == EnergyLevel.LOW -> "Enerjine uygun, kolay bir başlangıç."
            else -> "Bugünkü zamanına ve önceliklerine uygun."
        }
    }

    private fun score(
        task: TaskEntity,
        today: LocalDate,
        availableMinutes: Int,
        energy: EnergyLevel,
    ): Int {
        val days = ChronoUnit.DAYS.between(today, task.dueDate)
        val urgency = when {
            days < 0 -> 110 + (-days).coerceAtMost(10).toInt() * 3
            days == 0L -> 100
            days == 1L -> 85
            days == 2L -> 72
            days <= 3L -> 62
            days <= 7L -> 42
            days <= 14L -> 20
            else -> 5
        }
        val priority = when (task.importance) {
            Importance.HIGH -> 35
            Importance.MEDIUM -> 18
            Importance.LOW -> 0
        }
        val energyFit = when (energy) {
            EnergyLevel.LOW -> if (task.difficulty == Difficulty.EASY) 20 else 0
            EnergyLevel.MEDIUM -> when (task.difficulty) {
                Difficulty.EASY -> 8
                Difficulty.MEDIUM -> 20
                Difficulty.HARD -> 0
            }
            EnergyLevel.HIGH -> when (task.difficulty) {
                Difficulty.EASY -> 2
                Difficulty.MEDIUM -> 10
                Difficulty.HARD -> 20
            }
        }
        val timeFit = (task.estimatedMinutes * 10 / availableMinutes.coerceAtLeast(1)).coerceIn(0, 10)
        return urgency + priority + energyFit + timeFit
    }
}
