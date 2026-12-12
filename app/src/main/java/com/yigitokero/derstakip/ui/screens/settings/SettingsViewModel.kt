package com.yigitokero.derstakip.ui.screens.settings

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yigitokero.derstakip.backup.BackupManager
import com.yigitokero.derstakip.data.preferences.SettingsRepository
import com.yigitokero.derstakip.domain.model.AppSettings
import com.yigitokero.derstakip.domain.model.ThemeMode
import com.yigitokero.derstakip.notifications.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@SuppressLint("StaticFieldLeak")
class SettingsViewModel(
    private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val backupManager: BackupManager,
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppSettings(),
    )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setNotificationsEnabled(enabled)
            val current = settingsRepository.settings.first()
            ReminderScheduler.sync(
                context = context,
                enabled = current.notificationsEnabled,
                hour = current.reminderHour,
                minute = current.reminderMinute,
            )
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsRepository.setReminderTime(hour, minute)
            val current = settingsRepository.settings.first()
            ReminderScheduler.sync(
                context = context,
                enabled = current.notificationsEnabled,
                hour = current.reminderHour,
                minute = current.reminderMinute,
            )
        }
    }

    fun exportBackup(uri: Uri, onResult: (Result<Int>) -> Unit) {
        viewModelScope.launch {
            onResult(backupManager.exportTo(uri))
        }
    }

    fun importBackup(uri: Uri, onResult: (Result<Int>) -> Unit) {
        viewModelScope.launch {
            onResult(backupManager.importFrom(uri))
        }
    }
}
