package com.yigitokero.derstakip.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yigitokero.derstakip.ui.appViewModelFactory
import com.yigitokero.derstakip.ui.components.AppCard
import com.yigitokero.derstakip.ui.components.EmptyState
import com.yigitokero.derstakip.ui.components.ScreenHeader
import com.yigitokero.derstakip.ui.components.SectionHeader
import com.yigitokero.derstakip.util.durationText

@Composable
fun StatsScreen(
    onSettings: () -> Unit,
    viewModel: StatsViewModel = viewModel(
        factory = appViewModelFactory { StatsViewModel(it.taskRepository) }
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ScreenHeader(
                title = "İstatistik",
                subtitle = "${state.openTasks} açık · ${state.completedTasks} tamamlanan",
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
        } else if (state.totalTasks == 0) {
            item {
                Spacer(Modifier.height(8.dp))
                EmptyState(
                    icon = Icons.Outlined.BarChart,
                    title = "Henüz istatistik yok",
                    message = "Görev ekleyip tamamladıkça ilerlemen burada görünecek.",
                )
            }
        } else {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(
                        value = "${state.completedTasks}",
                        label = "Tamamlanan",
                        detail = "%${state.completionRate} oran",
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        value = "${state.weekCompleted}",
                        label = "Bu hafta",
                        detail = "görev",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(
                        value = state.focusMinutes.durationText(),
                        label = "Odak süresi",
                        detail = "tahmini",
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        value = if (state.streak == 0) "—" else "${state.streak} gün",
                        label = "Seri",
                        detail = if (state.streak == 0) "henüz başlamadı" else "devam ediyor",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            item {
                SectionHeader(
                    title = "Son 7 gün",
                    trailing = "Bugün ${state.todayCompleted} görev",
                )
            }
            item {
                WeeklyChart(days = state.days)
            }
            if (state.subjects.isNotEmpty()) {
                item {
                    SectionHeader(title = "Dersler")
                }
                item {
                    AppCard {
                        state.subjects.forEachIndexed { index, subject ->
                            if (index > 0) {
                                Spacer(Modifier.height(16.dp))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = subject.subject,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "${subject.completed}/${subject.total}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(subject.fraction.coerceIn(0f, 1f))
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(MaterialTheme.colorScheme.primary),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    value: String,
    label: String,
    detail: String,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = detail,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun WeeklyChart(days: List<DayBar>) {
    val maxCount = days.maxOfOrNull { it.count }?.coerceAtLeast(1) ?: 1
    AppCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            days.forEach { day ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Text(
                        text = if (day.count > 0) "${day.count}" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height((day.count.toFloat() / maxCount * 82).coerceAtLeast(4f).dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(
                                if (day.count > 0) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                            ),
                    )
                    Spacer(Modifier.height(7.dp))
                    Text(
                        text = day.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
