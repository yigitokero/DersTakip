package com.yigitokero.derstakip.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.yigitokero.derstakip.domain.model.Difficulty
import com.yigitokero.derstakip.domain.model.EnergyLevel
import com.yigitokero.derstakip.domain.model.Importance
import java.time.LocalDate

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val subject: String,
    val description: String = "",
    val dueDate: LocalDate,
    val estimatedMinutes: Int,
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val importance: Importance = Importance.MEDIUM,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "daily_plans")
data class DailyPlanEntity(
    @PrimaryKey
    val date: LocalDate,
    val availableMinutes: Int,
    val energy: EnergyLevel,
    val suggestedTaskId: Long? = null,
    val rejectedTaskIds: List<Long> = emptyList(),
)
