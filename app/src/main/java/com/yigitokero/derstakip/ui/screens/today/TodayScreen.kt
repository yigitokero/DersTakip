package com.yigitokero.derstakip.ui.screens.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yigitokero.derstakip.data.local.entity.DailyPlanEntity
import com.yigitokero.derstakip.data.local.entity.TaskEntity
import com.yigitokero.derstakip.domain.model.EnergyLevel
import com.yigitokero.derstakip.ui.appViewModelFactory
import com.yigitokero.derstakip.ui.components.AppCard
import com.yigitokero.derstakip.ui.components.ChoiceChip
import com.yigitokero.derstakip.ui.components.EmptyState
import com.yigitokero.derstakip.ui.components.MetaChip
import com.yigitokero.derstakip.ui.components.OptionRow
import com.yigitokero.derstakip.ui.components.ScreenHeader
import com.yigitokero.derstakip.ui.components.SectionHeader
import com.yigitokero.derstakip.ui.components.TaskListItem
import com.yigitokero.derstakip.util.dueText
import com.yigitokero.derstakip.util.durationText
import com.yigitokero.derstakip.util.fullDateText
import com.yigitokero.derstakip.util.greetingText
import com.yigitokero.derstakip.util.isOverdue
import java.time.LocalDate

@Composable
fun TodayScreen(
    onSettings: () -> Unit,
    onAddTask: () -> Unit,
    onEditTask: (Long) -> Unit,
    viewModel: TodayViewModel = viewModel(
        factory = appViewModelFactory {
            TodayViewModel(it.taskRepository, it.planRepository, it.suggestionEngine)
        }
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val today = LocalDate.now()
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshDate()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    var editingPlan by rememberSaveable { mutableStateOf(false) }
    val showPlanForm = state.plan == null || editingPlan

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ScreenHeader(
                title = "Bugün",
                subtitle = "${today.fullDateText()} · ${greetingText()}",
                onSettings = onSettings,
            )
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
        }

        if (!state.loading && showPlanForm) {
            item {
                PlanFormCard(
                    initialMinutes = state.plan?.availableMinutes,
                    initialEnergy = state.plan?.energy,
                    isEditing = state.plan != null,
                    onStart = { minutes, energy ->
                        viewModel.startPlan(minutes, energy)
                        editingPlan = false
                    },
                )
            }
        }

        if (!state.loading && state.plan != null && !editingPlan) {
            item {
                PlanSummaryRow(
                    plan = state.plan!!,
                    onEdit = { editingPlan = true },
                )
            }
            when {
                state.suggestion != null -> {
                    item {
                        SuggestionCard(
                            task = state.suggestion!!,
                            reason = state.suggestionReason,
                            today = today,
                            onComplete = viewModel::completeSuggestion,
                            onChange = viewModel::changeSuggestion,
                        )
                    }
                }

                state.completedSuggestion != null -> {
                    item {
                        CompletedTaskCard(
                            task = state.completedSuggestion!!,
                            canSuggestAnother = state.pendingCount > 0,
                            onAnother = viewModel::changeSuggestion,
                        )
                    }
                }

                else -> {
                    item {
                        EmptyState(
                            icon = Icons.Outlined.Info,
                            title = "Uygun görev bulunamadı",
                            message = if (state.pendingCount == 0) {
                                "Şu an açık görevin yok. Yeni bir görev ekleyerek güne başlayabilirsin."
                            } else {
                                "Seçtiğin süre ve enerjiye uyan açık görev yok. Planı düzenleyebilir veya yeni bir görev ekleyebilirsin."
                            },
                            actionLabel = if (state.pendingCount > 0) "Yeniden öner" else "Görev ekle",
                            onAction = if (state.pendingCount > 0) viewModel::retrySuggestion else onAddTask,
                        )
                    }
                }
            }
        }

        if (!state.loading && state.completedToday.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Bugün tamamlananlar",
                    trailing = "${state.completedToday.size} görev · " +
                        "${state.completedToday.sumOf { it.estimatedMinutes }.durationText()}",
                )
            }
            items(state.completedToday, key = { "completed-${it.id}" }) { task ->
                TaskListItem(
                    task = task,
                    today = today,
                    onToggle = { viewModel.toggleTask(task) },
                    onClick = { onEditTask(task.id) },
                )
            }
        }

        if (!state.loading && state.plan != null) {
            item {
                DailySummaryCard(
                    completedCount = state.completedToday.size,
                    completedMinutes = state.completedToday.sumOf { it.estimatedMinutes },
                    pendingCount = state.pendingCount,
                )
            }
        }

        if (!state.loading) {
            item {
                SectionHeader(title = "Yarın için")
            }
            if (state.upcoming.isEmpty()) {
                item {
                    AppCard {
                        Text(
                            text = "Yarın için acil bir görev görünmüyor.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                items(state.upcoming, key = { "upcoming-${it.id}" }) { task ->
                    TaskListItem(
                        task = task,
                        today = today,
                        onToggle = { viewModel.toggleTask(task) },
                        onClick = { onEditTask(task.id) },
                        showCheck = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanFormCard(
    initialMinutes: Int?,
    initialEnergy: EnergyLevel?,
    isEditing: Boolean,
    onStart: (Int, EnergyLevel) -> Unit,
) {
    val timeOptions = remember(initialMinutes) {
        (listOf(15, 30, 60, 90, 180) + listOfNotNull(initialMinutes)).distinct().sorted()
    }
    var minutes by remember(initialMinutes) { mutableIntStateOf(initialMinutes ?: 30) }
    var energyIndex by remember(initialEnergy) {
        mutableIntStateOf((initialEnergy ?: EnergyLevel.MEDIUM).ordinal)
    }

    AppCard {
        Text(
            text = if (isEditing) "Planı düzenle" else "Güne başla",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "İki kısa soruya cevap ver, bugün için tek bir görev önerelim.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(18.dp))
        Text(
            text = "Boş zamanın ne kadar?",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            timeOptions.forEach { option ->
                ChoiceChip(
                    text = option.durationText(),
                    selected = minutes == option,
                    onClick = { minutes = option },
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = "Enerjin nasıl?",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(8.dp))
        OptionRow(
            options = EnergyLevel.entries.map { it.label },
            selectedIndex = energyIndex,
            onSelect = { energyIndex = it },
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = { onStart(minutes, EnergyLevel.entries[energyIndex]) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
        ) {
            Text(if (isEditing) "Planı güncelle" else "Görev öner")
        }
    }
}

@Composable
private fun PlanSummaryRow(plan: DailyPlanEntity, onEdit: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        MetaChip(text = plan.availableMinutes.durationText())
        MetaChip(text = "${plan.energy.label} enerji")
        Spacer(Modifier.weight(1f))
        TextButton(onClick = onEdit) {
            Text("Düzenle")
        }
    }
}

@Composable
private fun SuggestionCard(
    task: TaskEntity,
    reason: String,
    today: LocalDate,
    onComplete: () -> Unit,
    onChange: () -> Unit,
) {
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "BUGÜNÜN GÖREVİ",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.weight(1f))
            MetaChip(text = "Öneri", color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = task.subject.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = task.title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (task.description.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = task.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MetaChip(text = task.estimatedMinutes.durationText())
            MetaChip(
                text = task.dueDate.dueText(today),
                color = if (task.dueDate.isOverdue(today)) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            MetaChip(text = task.difficulty.label)
        }
        if (reason.isNotBlank()) {
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Outlined.Lightbulb,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier
                        .padding(top = 1.dp)
                        .size(16.dp),
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onComplete,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text("Tamamladım")
            }
            OutlinedButton(
                onClick = onChange,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("Değiştir")
            }
        }
    }
}

@Composable
private fun CompletedTaskCard(
    task: TaskEntity,
    canSuggestAnother: Boolean,
    onAnother: () -> Unit,
) {
    AppCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Bugünün görevi tamamlandı",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                )
            }
        }
        if (canSuggestAnother) {
            Spacer(Modifier.height(10.dp))
            TextButton(onClick = onAnother) {
                Text("Başka bir görev öner")
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun DailySummaryCard(
    completedCount: Int,
    completedMinutes: Int,
    pendingCount: Int,
) {
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Günün özeti",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SummaryColumn(
                value = "$completedCount",
                label = "tamamlanan",
                modifier = Modifier.weight(1f),
            )
            SummaryColumn(
                value = completedMinutes.durationText(),
                label = "çalışma",
                modifier = Modifier.weight(1f),
            )
            SummaryColumn(
                value = "$pendingCount",
                label = "açık görev",
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SummaryColumn(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
