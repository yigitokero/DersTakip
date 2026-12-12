package com.yigitokero.derstakip.ui.screens.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yigitokero.derstakip.data.local.entity.DailyPlanEntity
import com.yigitokero.derstakip.data.local.entity.TaskEntity
import com.yigitokero.derstakip.data.repository.DailyPlanRepository
import com.yigitokero.derstakip.data.repository.TaskRepository
import com.yigitokero.derstakip.domain.SuggestionEngine
import com.yigitokero.derstakip.domain.model.EnergyLevel
import com.yigitokero.derstakip.util.toLocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class TodayUiState(
    val loading: Boolean = true,
    val plan: DailyPlanEntity? = null,
    val suggestion: TaskEntity? = null,
    val completedSuggestion: TaskEntity? = null,
    val suggestionReason: String = "",
    val completedToday: List<TaskEntity> = emptyList(),
    val upcoming: List<TaskEntity> = emptyList(),
    val pendingCount: Int = 0,
)

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModel(
    private val taskRepository: TaskRepository,
    private val planRepository: DailyPlanRepository,
    private val suggestionEngine: SuggestionEngine,
) : ViewModel() {

    private val currentDate = MutableStateFlow(LocalDate.now())

    val uiState: StateFlow<TodayUiState> = combine(
        taskRepository.tasks,
        currentDate.flatMapLatest { date -> planRepository.observe(date) },
        currentDate,
    ) { tasks, plan, date ->
        val planTask = plan?.suggestedTaskId?.let { id -> tasks.firstOrNull { it.id == id } }
        val pending = tasks.filter { !it.isCompleted }
        val completedToday = tasks
            .filter { it.isCompleted && it.completedAt?.toLocalDate() == date }
            .sortedByDescending { it.completedAt }
        val upcoming = pending
            .filter { !it.dueDate.isAfter(date.plusDays(1)) }
            .sortedWith(
                compareBy<TaskEntity> { it.dueDate }
                    .thenByDescending { it.importance }
                    .thenBy { it.estimatedMinutes }
            )
            .take(3)
        TodayUiState(
            loading = false,
            plan = plan,
            suggestion = planTask?.takeIf { !it.isCompleted },
            completedSuggestion = planTask?.takeIf { it.isCompleted },
            suggestionReason = planTask
                ?.takeIf { !it.isCompleted }
                ?.let { suggestionEngine.reason(it, date, plan?.energy ?: EnergyLevel.MEDIUM) }
                .orEmpty(),
            completedToday = completedToday,
            upcoming = upcoming,
            pendingCount = pending.size,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodayUiState(),
    )

    fun refreshDate() {
        val newDate = LocalDate.now()
        if (currentDate.value != newDate) {
            currentDate.value = newDate
        }
    }

    fun startPlan(minutes: Int, energy: EnergyLevel) {
        viewModelScope.launch {
            planRepository.savePlan(currentDate.value, minutes, energy)
        }
    }

    fun changeSuggestion() {
        viewModelScope.launch {
            planRepository.nextSuggestion(currentDate.value)
        }
    }

    fun retrySuggestion() {
        viewModelScope.launch {
            planRepository.nextSuggestion(currentDate.value)
        }
    }

    fun completeSuggestion() {
        val taskId = uiState.value.suggestion?.id ?: return
        viewModelScope.launch {
            planRepository.completeTask(taskId)
        }
    }

    fun toggleTask(task: TaskEntity) {
        viewModelScope.launch {
            taskRepository.setCompleted(task, !task.isCompleted)
        }
    }
}
