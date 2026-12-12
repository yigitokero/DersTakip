package com.yigitokero.derstakip

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.yigitokero.derstakip.domain.model.AppSettings
import com.yigitokero.derstakip.ui.DersTakipApp
import com.yigitokero.derstakip.ui.theme.DersTakipTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val settingsRepository = (application as DersTakipApplication).container.settingsRepository
        setContent {
            val settings by settingsRepository.settings.collectAsState(initial = AppSettings())
            DersTakipTheme(themeMode = settings.themeMode) {
                DersTakipApp()
            }
        }
    }
}
