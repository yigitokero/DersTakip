package com.yigitokero.derstakip

import android.content.Context
import com.yigitokero.derstakip.backup.BackupManager
import com.yigitokero.derstakip.data.local.AppDatabase
import com.yigitokero.derstakip.data.preferences.SettingsRepository
import com.yigitokero.derstakip.data.repository.DailyPlanRepository
import com.yigitokero.derstakip.data.repository.TaskRepository
import com.yigitokero.derstakip.domain.SuggestionEngine

class AppContainer(context: Context) {
    val appContext: Context = context.applicationContext
    val database: AppDatabase = AppDatabase.get(context)
    val settingsRepository = SettingsRepository(context)

    val suggestionEngine = SuggestionEngine()
    val taskRepository = TaskRepository(database.taskDao())
    val planRepository = DailyPlanRepository(
        planDao = database.dailyPlanDao(),
        taskDao = database.taskDao(),
        suggestionEngine = suggestionEngine,
    )
    val backupManager = BackupManager(context, database)
}
