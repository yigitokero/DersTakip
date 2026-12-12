package com.yigitokero.derstakip.ui.screens.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yigitokero.derstakip.data.local.entity.TaskEntity
import com.yigitokero.derstakip.data.repository.TaskRepository
import com.yigitokero.derstakip.domain.model.TaskSort
import com.yigitokero.derstakip.domain.model.TaskStatusFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TasksFilter(
    val status: TaskStatusFilter = TaskStatusFilter.OPEN,
    val subject: String? = null,
    val sort: TaskSort = TaskSort.DUE_DATE,
)

data class TasksUiState(
    val loading: Boolean = true,
    val tasks: List<TaskEntity> = emptyList(),
    val subjects: List<String> = emptyList(),
    val filter: TasksFilter = TasksFilter(),
    val openCount: Int = 0,
    val completedCount: Int = 0,
)

class TasksViewModel(private val taskRepository: TaskRepository) : ViewModel() {

    private val filter = MutableStateFlow(TasksFilter())

    val uiState: StateFlow<TasksUiState> = combine(taskRepository.tasks, filter) { tasks, current ->
        val subjects = tasks.map { it.subject.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .sortedWith(String.CASE_INSENSITIVE_ORDER)
        val filtered = tasks
            .filter { task ->
                current.subject == null || task.subject.equals(current.subject, ignoreCase = true)
            }
            .filter { task ->
                when (current.status) {
                    TaskStatusFilter.OPEN -> !task.isCompleted
                    TaskStatusFilter.COMPLETED -> task.isCompleted
                    TaskStatusFilter.ALL -> true
                }
            }
        val sorted = if (current.status == TaskStatusFilter.COMPLETED) {
            filtered.sortedByDescending { it.completedAt ?: 0L }
        } else {
            when (current.sort) {
                TaskSort.DUE_DATE -> filtered.sortedWith(
                    compareBy<TaskEntity> { it.dueDate }
                        .thenByDescending { it.importance }
                        .thenByDescending { it.createdAt }
                )
                TaskSort.IMPORTANCE -> filtered.sortedWith(
                    compareByDescending<TaskEntity> { it.importance }
                        .thenBy { it.dueDate }
                        .thenByDescending { it.createdAt }
                )
            }
        }
        TasksUiState(
            loading = false,
            tasks = sorted,
            subjects = subjects,
            filter = current,
            openCount = tasks.count { !it.isCompleted },
            completedCount = tasks.count { it.isCompleted },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TasksUiState(),
    )

    fun setStatus(status: TaskStatusFilter) {
        filter.value = filter.value.copy(status = status)
    }

    fun toggleSubject(subject: String) {
        filter.value = filter.value.copy(
            subject = if (filter.value.subject == subject) null else subject,
        )
    }

    fun clearSubject() {
        filter.value = filter.value.copy(subject = null)
    }

    fun setSort(sort: TaskSort) {
        filter.value = filter.value.copy(sort = sort)
    }

    fun toggleCompleted(task: TaskEntity) {
        viewModelScope.launch {
            taskRepository.setCompleted(task, !task.isCompleted)
        }
    }
}
