package com.yigitokero.derstakip.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.yigitokero.derstakip.data.local.dao.DailyPlanDao
import com.yigitokero.derstakip.data.local.dao.TaskDao
import com.yigitokero.derstakip.data.local.entity.DailyPlanEntity
import com.yigitokero.derstakip.data.local.entity.TaskEntity

@Database(
    entities = [TaskEntity::class, DailyPlanEntity::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun dailyPlanDao(): DailyPlanDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ders_takip.db",
                ).build().also { instance = it }
            }
    }
}
