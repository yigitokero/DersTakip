package com.yigitokero.derstakip.ui.screens.tasks

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yigitokero.derstakip.domain.model.TaskSort
import com.yigitokero.derstakip.domain.model.TaskStatusFilter
import com.yigitokero.derstakip.ui.appViewModelFactory
import com.yigitokero.derstakip.ui.components.ChoiceChip
import com.yigitokero.derstakip.ui.components.EmptyState
import com.yigitokero.derstakip.ui.components.OptionRow
import com.yigitokero.derstakip.ui.components.ScreenHeader
import com.yigitokero.derstakip.ui.components.TaskListItem
import java.time.LocalDate

@Composable
fun TasksScreen(
    onSettings: () -> Unit,
    onAddTask: () -> Unit,
    onEditTask: (Long) -> Unit,
    viewModel: TasksViewModel = viewModel(
        factory = appViewModelFactory { TasksViewModel(it.taskRepository) }
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val today = remember { LocalDate.now() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ScreenHeader(
                title = "Görevler",
                subtitle = "${state.openCount} açık · ${state.completedCount} tamamlanan",
                onSettings = onSettings,
            ) {
                IconButton(onClick = onAddTask) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Görev ekle",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        item {
            OptionRow(
                options = TaskStatusFilter.entries.map { it.label },
                selectedIndex = state.filter.status.ordinal,
                onSelect = { viewModel.setStatus(TaskStatusFilter.entries[it]) },
            )
        }

        if (state.subjects.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ChoiceChip(
                        text = "Tüm dersler",
                        selected = state.filter.subject == null,
                        onClick = viewModel::clearSubject,
                    )
                    state.subjects.forEach { subject ->
                        ChoiceChip(
                            text = subject,
                            selected = state.filter.subject == subject,
                            onClick = { viewModel.toggleSubject(subject) },
                        )
                    }
                }
            }
        }

        if (state.filter.status != TaskStatusFilter.COMPLETED) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Sırala",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.size(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TaskSort.entries.forEach { sort ->
                            ChoiceChip(
                                text = sort.label,
                                selected = state.filter.sort == sort,
                                onClick = { viewModel.setSort(sort) },
                            )
                        }
                    }
                }
            }
        }

        if (state.loading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(26.dp),
                        strokeWidth = 2.5.dp,
                    )
                }
            }
        } else if (state.tasks.isEmpty()) {
            item {
                EmptyState(
                    icon = when (state.filter.status) {
                        TaskStatusFilter.COMPLETED -> Icons.Outlined.CheckCircle
                        else -> Icons.Outlined.Info
                    },
                    title = when (state.filter.status) {
                        TaskStatusFilter.OPEN -> "Açık görev yok"
                        TaskStatusFilter.COMPLETED -> "Henüz tamamlanan görev yok"
                        TaskStatusFilter.ALL -> "Henüz görev yok"
                    },
                    message = when (state.filter.status) {
                        TaskStatusFilter.COMPLETED -> "Tamamladığın görevler burada görünecek."
                        else -> "İlk görevini ekle; günlük önerilerde senin için öne çıksın."
                    },
                    actionLabel = if (state.filter.status == TaskStatusFilter.COMPLETED) null else "Görev ekle",
                    onAction = if (state.filter.status == TaskStatusFilter.COMPLETED) null else onAddTask,
                )
            }
        } else {
            items(state.tasks, key = { it.id }) { task ->
                TaskListItem(
                    task = task,
                    today = today,
                    onToggle = { viewModel.toggleCompleted(task) },
                    onClick = { onEditTask(task.id) },
                )
            }
        }
    }
}
