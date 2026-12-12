package com.yigitokero.derstakip.data.repository

import com.yigitokero.derstakip.data.local.dao.DailyPlanDao
import com.yigitokero.derstakip.data.local.dao.TaskDao
import com.yigitokero.derstakip.data.local.entity.DailyPlanEntity
import com.yigitokero.derstakip.domain.SuggestionEngine
import com.yigitokero.derstakip.domain.model.EnergyLevel
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class DailyPlanRepository(
    private val planDao: DailyPlanDao,
    private val taskDao: TaskDao,
    private val suggestionEngine: SuggestionEngine,
) {
    fun observe(date: LocalDate): Flow<DailyPlanEntity?> = planDao.observe(date)

    suspend fun get(date: LocalDate): DailyPlanEntity? = planDao.get(date)

    suspend fun savePlan(date: LocalDate, availableMinutes: Int, energy: EnergyLevel) {
        val existing = planDao.get(date)
        val tasks = taskDao.getAllOnce()
        val rejected = existing?.rejectedTaskIds.orEmpty().toMutableSet()
        existing?.suggestedTaskId?.let(rejected::add)
        val suggestion = suggestionEngine.suggest(
            today = date,
            availableMinutes = availableMinutes,
            energy = energy,
            tasks = tasks,
            rejectedIds = rejected,
        )
        planDao.upsert(
            DailyPlanEntity(
                date = date,
                availableMinutes = availableMinutes,
                energy = energy,
                suggestedTaskId = suggestion?.id,
                rejectedTaskIds = rejected.toList(),
            )
        )
    }

    suspend fun nextSuggestion(date: LocalDate) {
        val plan = planDao.get(date) ?: return
        val tasks = taskDao.getAllOnce()
        val rejected = plan.rejectedTaskIds.toMutableSet()
        plan.suggestedTaskId?.let(rejected::add)
        val suggestion = suggestionEngine.suggest(
            today = date,
            availableMinutes = plan.availableMinutes,
            energy = plan.energy,
            tasks = tasks,
            rejectedIds = rejected,
        )
        planDao.upsert(
            plan.copy(
                suggestedTaskId = suggestion?.id,
                rejectedTaskIds = rejected.toList(),
            )
        )
    }

    suspend fun completeTask(taskId: Long) {
        taskDao.setCompleted(taskId, true, System.currentTimeMillis())
    }

    suspend fun getAllPlansOnce(): List<DailyPlanEntity> = planDao.getAllOnce()

    suspend fun replaceAll(plans: List<DailyPlanEntity>) {
        planDao.deleteAll()
        planDao.insertAll(plans)
    }
}
