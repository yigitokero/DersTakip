package com.yigitokero.derstakip.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.yigitokero.derstakip.DersTakipApplication
import com.yigitokero.derstakip.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? DersTakipApplication ?: return Result.success()
        return try {
            val settings = app.container.settingsRepository.settings.first()
            if (!settings.notificationsEnabled) return Result.success()

            val pending = app.container.taskRepository.getPendingOnce()
            if (pending.isEmpty()) return Result.success()

            val today = LocalDate.now()
            val dueToday = pending.filter { !it.dueDate.isAfter(today) }
            val nearest = pending.minWithOrNull(
                compareBy<TaskEntity> { it.dueDate }
                    .thenBy { -it.importance.ordinal }
                    .thenBy { it.estimatedMinutes }
            ) ?: return Result.success()

            val title: String
            val message: String
            if (dueToday.isNotEmpty()) {
                val first = dueToday.first()
                title = "Bugün son gün: ${first.title}"
                message = if (dueToday.size == 1) {
                    "${first.subject} dersindeki görevin son günü. Kısa bir çalışma yeterli olabilir."
                } else {
                    "Bugün son günü olan ${dueToday.size} görev var. İlk sırada: ${first.title} (${first.subject})."
                }
            } else {
                val days = ChronoUnit.DAYS.between(today, nearest.dueDate).coerceAtLeast(1)
                title = "Bugünkü görevini planla"
                message = "${pending.size} açık görevin var. En yakın: ${nearest.title} · " +
                    if (days == 1L) "yarın son gün." else "$days gün sonra."
            }
            NotificationHelper.post(applicationContext, title, message)
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
