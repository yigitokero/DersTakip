package com.yigitokero.derstakip.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.yigitokero.derstakip.data.local.AppDatabase
import com.yigitokero.derstakip.data.local.entity.DailyPlanEntity
import com.yigitokero.derstakip.data.local.entity.TaskEntity
import com.yigitokero.derstakip.domain.model.Difficulty
import com.yigitokero.derstakip.domain.model.EnergyLevel
import com.yigitokero.derstakip.domain.model.Importance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate

@Serializable
private data class BackupData(
    val version: Int = 1,
    val exportedAt: String,
    val tasks: List<TaskDto>,
    val plans: List<PlanDto>,
)

@Serializable
private data class TaskDto(
    val id: Long,
    val title: String,
    val subject: String,
    val description: String,
    val dueDate: String,
    val estimatedMinutes: Int,
    val difficulty: String,
    val importance: String,
    val isCompleted: Boolean,
    val completedAt: Long?,
    val createdAt: Long,
)

@Serializable
private data class PlanDto(
    val date: String,
    val availableMinutes: Int,
    val energy: String,
    val suggestedTaskId: Long?,
    val rejectedTaskIds: List<Long>,
)

class BackupManager(
    private val context: Context,
    private val database: AppDatabase,
) {
    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    suspend fun exportTo(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val tasks = database.taskDao().getAllOnce()
            val plans = database.dailyPlanDao().getAllOnce()
            val backup = BackupData(
                exportedAt = java.time.Instant.now().toString(),
                tasks = tasks.map { it.toDto() },
                plans = plans.map { it.toDto() },
            )
            val output = context.contentResolver.openOutputStream(uri)
                ?: error("Yedek dosyası oluşturulamadı.")
            output.use { it.write(json.encodeToString(backup).toByteArray(Charsets.UTF_8)) }
            tasks.size
        }
    }

    suspend fun importFrom(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val text = context.contentResolver.openInputStream(uri)?.use {
                it.readBytes().toString(Charsets.UTF_8)
            } ?: error("Yedek dosyası okunamadı.")
            val backup = json.decodeFromString<BackupData>(text)
            require(backup.version == 1) { "Desteklenmeyen yedek sürümü." }

            val tasks = backup.tasks.map { dto ->
                TaskEntity(
                    id = dto.id,
                    title = dto.title,
                    subject = dto.subject,
                    description = dto.description,
                    dueDate = LocalDate.parse(dto.dueDate),
                    estimatedMinutes = dto.estimatedMinutes,
                    difficulty = runCatching { Difficulty.valueOf(dto.difficulty) }
                        .getOrDefault(Difficulty.MEDIUM),
                    importance = runCatching { Importance.valueOf(dto.importance) }
                        .getOrDefault(Importance.MEDIUM),
                    isCompleted = dto.isCompleted,
                    completedAt = dto.completedAt,
                    createdAt = dto.createdAt,
                )
            }
            val plans = backup.plans.map { dto ->
                DailyPlanEntity(
                    date = LocalDate.parse(dto.date),
                    availableMinutes = dto.availableMinutes,
                    energy = runCatching { EnergyLevel.valueOf(dto.energy) }
                        .getOrDefault(EnergyLevel.MEDIUM),
                    suggestedTaskId = dto.suggestedTaskId,
                    rejectedTaskIds = dto.rejectedTaskIds,
                )
            }

            database.withTransaction {
                database.dailyPlanDao().deleteAll()
                database.taskDao().deleteAll()
                database.taskDao().insertAll(tasks)
                database.dailyPlanDao().insertAll(plans)
            }
            tasks.size
        }
    }

    private fun TaskEntity.toDto() = TaskDto(
        id = id,
        title = title,
        subject = subject,
        description = description,
        dueDate = dueDate.toString(),
        estimatedMinutes = estimatedMinutes,
        difficulty = difficulty.name,
        importance = importance.name,
        isCompleted = isCompleted,
        completedAt = completedAt,
        createdAt = createdAt,
    )

    private fun DailyPlanEntity.toDto() = PlanDto(
        date = date.toString(),
        availableMinutes = availableMinutes,
        energy = energy.name,
        suggestedTaskId = suggestedTaskId,
        rejectedTaskIds = rejectedTaskIds,
    )
}
