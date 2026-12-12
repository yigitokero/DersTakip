package com.yigitokero.derstakip

import android.app.Application
import com.yigitokero.derstakip.notifications.NotificationHelper
import com.yigitokero.derstakip.notifications.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DersTakipApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createChannel(this)
        applicationScope.launch {
            val settings = container.settingsRepository.settings.first()
            ReminderScheduler.sync(
                context = this@DersTakipApplication,
                enabled = settings.notificationsEnabled,
                hour = settings.reminderHour,
                minute = settings.reminderMinute,
            )
        }
    }
}
