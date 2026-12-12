package com.yigitokero.derstakip.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yigitokero.derstakip.data.local.entity.DailyPlanEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface DailyPlanDao {
    @Query("SELECT * FROM daily_plans WHERE date = :date")
    fun observe(date: LocalDate): Flow<DailyPlanEntity?>

    @Query("SELECT * FROM daily_plans WHERE date = :date")
    suspend fun get(date: LocalDate): DailyPlanEntity?

    @Query("SELECT * FROM daily_plans ORDER BY date ASC")
    suspend fun getAllOnce(): List<DailyPlanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(plan: DailyPlanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(plans: List<DailyPlanEntity>)

    @Query("DELETE FROM daily_plans")
    suspend fun deleteAll()
}
