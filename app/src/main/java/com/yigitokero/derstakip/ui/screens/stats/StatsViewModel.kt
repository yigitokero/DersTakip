package com.yigitokero.derstakip.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yigitokero.derstakip.data.local.entity.TaskEntity
import com.yigitokero.derstakip.data.repository.TaskRepository
import com.yigitokero.derstakip.util.toLocalDate
import com.yigitokero.derstakip.util.weekdayText
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

data class DayBar(
    val date: LocalDate,
    val label: String,
    val count: Int,
)

data class SubjectProgress(
    val subject: String,
    val total: Int,
    val completed: Int,
) {
    val fraction: Float get() = if (total == 0) 0f else completed.toFloat() / total
}

data class StatsUiState(
    val loading: Boolean = true,
    val totalTasks: Int = 0,
    val completedTasks: Int = 0,
    val openTasks: Int = 0,
    val completionRate: Int = 0,
    val focusMinutes: Int = 0,
    val weekCompleted: Int = 0,
    val todayCompleted: Int = 0,
    val streak: Int = 0,
    val days: List<DayBar> = emptyList(),
    val subjects: List<SubjectProgress> = emptyList(),
)

class StatsViewModel(taskRepository: TaskRepository) : ViewModel() {

    val uiState: StateFlow<StatsUiState> = taskRepository.tasks
        .map { tasks -> buildStats(tasks) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatsUiState(),
        )

    private fun buildStats(tasks: List<TaskEntity>): StatsUiState {
        val today = LocalDate.now()
        val completed = tasks.filter { it.isCompleted }
        val completionDays = completed
            .mapNotNull { it.completedAt?.toLocalDate() }
            .toSet()
        val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val days = (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            DayBar(
                date = date,
                label = date.weekdayText(),
                count = completed.count { it.completedAt?.toLocalDate() == date },
            )
        }
        var streakDay = if (today in completionDays) today else today.minusDays(1)
        var streak = 0
        while (streakDay in completionDays) {
            streak++
            streakDay = streakDay.minusDays(1)
        }
        val subjects = tasks
            .groupBy { it.subject.trim() }
            .filterKeys { it.isNotBlank() }
            .map { (subject, subjectTasks) ->
                SubjectProgress(
                    subject = subject,
                    total = subjectTasks.size,
                    completed = subjectTasks.count { it.isCompleted },
                )
            }
            .sortedWith(compareByDescending<SubjectProgress> { it.total }.thenBy { it.subject })
            .take(5)
        return StatsUiState(
            loading = false,
            totalTasks = tasks.size,
            completedTasks = completed.size,
            openTasks = tasks.count { !it.isCompleted },
            completionRate = if (tasks.isEmpty()) 0 else completed.size * 100 / tasks.size,
            focusMinutes = completed.sumOf { it.estimatedMinutes },
            weekCompleted = completed.count {
                val date = it.completedAt?.toLocalDate()
                date != null && !date.isBefore(weekStart) && !date.isAfter(today)
            },
            todayCompleted = completed.count { it.completedAt?.toLocalDate() == today },
            streak = streak,
            days = days,
            subjects = subjects,
        )
    }
}
