package com.yigitokero.derstakip.ui.screens.taskedit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yigitokero.derstakip.data.local.entity.TaskEntity
import com.yigitokero.derstakip.data.repository.TaskRepository
import com.yigitokero.derstakip.domain.model.Difficulty
import com.yigitokero.derstakip.domain.model.Importance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class TaskEditUiState(
    val loading: Boolean = true,
    val taskId: Long = 0L,
    val title: String = "",
    val subject: String = "",
    val description: String = "",
    val dueDate: LocalDate = LocalDate.now(),
    val estimatedMinutes: Int = 30,
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val importance: Importance = Importance.MEDIUM,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val subjects: List<String> = emptyList(),
    val error: String? = null,
    val saved: Boolean = false,
) {
    val isEditing: Boolean get() = taskId > 0
}

class TaskEditViewModel(
    private val taskId: Long,
    private val taskRepository: TaskRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskEditUiState(taskId = taskId))
    val uiState: StateFlow<TaskEditUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val subjects = taskRepository.getSubjects()
            val task = if (taskId > 0) taskRepository.getTask(taskId) else null
            if (taskId > 0 && task == null) {
                _uiState.update {
                    it.copy(
                        loading = false,
                        subjects = subjects,
                        error = "Görev bulunamadı.",
                    )
                }
                return@launch
            }
            _uiState.update { current ->
                current.copy(
                    loading = false,
                    subjects = subjects,
                    title = task?.title.orEmpty(),
                    subject = task?.subject.orEmpty(),
                    description = task?.description.orEmpty(),
                    dueDate = task?.dueDate ?: LocalDate.now(),
                    estimatedMinutes = task?.estimatedMinutes ?: 30,
                    difficulty = task?.difficulty ?: Difficulty.MEDIUM,
                    importance = task?.importance ?: Importance.MEDIUM,
                    isCompleted = task?.isCompleted ?: false,
                    completedAt = task?.completedAt,
                    createdAt = task?.createdAt ?: System.currentTimeMillis(),
                )
            }
        }
    }

    fun setTitle(value: String) = _uiState.update { it.copy(title = value, error = null) }

    fun setSubject(value: String) = _uiState.update { it.copy(subject = value, error = null) }

    fun setDescription(value: String) = _uiState.update { it.copy(description = value) }

    fun setDueDate(value: LocalDate) = _uiState.update { it.copy(dueDate = value) }

    fun setEstimatedMinutes(value: Int) = _uiState.update { it.copy(estimatedMinutes = value) }

    fun setDifficulty(value: Difficulty) = _uiState.update { it.copy(difficulty = value) }

    fun setImportance(value: Importance) = _uiState.update { it.copy(importance = value) }

    fun save() {
        val current = _uiState.value
        val title = current.title.trim()
        val subject = current.subject.trim()
        when {
            title.isBlank() -> {
                _uiState.update { it.copy(error = "Görev başlığı boş olamaz.") }
                return
            }
            subject.isBlank() -> {
                _uiState.update { it.copy(error = "Ders adı boş olamaz.") }
                return
            }
            current.estimatedMinutes !in 5..600 -> {
                _uiState.update { it.copy(error = "Tahmini süre 5-600 dakika arasında olmalı.") }
                return
            }
        }
        viewModelScope.launch {
            runCatching {
                taskRepository.save(
                    TaskEntity(
                        id = current.taskId,
                        title = title,
                        subject = subject,
                        description = current.description.trim(),
                        dueDate = current.dueDate,
                        estimatedMinutes = current.estimatedMinutes,
                        difficulty = current.difficulty,
                        importance = current.importance,
                        isCompleted = current.isCompleted,
                        completedAt = current.completedAt,
                        createdAt = current.createdAt,
                    )
                )
            }.onSuccess {
                _uiState.update { it.copy(saved = true) }
            }.onFailure {
                _uiState.update { state ->
                    state.copy(error = "Görev kaydedilemedi. Tekrar deneyin.")
                }
            }
        }
    }

    fun delete() {
        if (taskId <= 0) return
        viewModelScope.launch {
            runCatching { taskRepository.delete(taskId) }
                .onSuccess { _uiState.update { it.copy(saved = true) } }
                .onFailure {
                    _uiState.update { state ->
                        state.copy(error = "Görev silinemedi. Tekrar deneyin.")
                    }
                }
        }
    }
}
