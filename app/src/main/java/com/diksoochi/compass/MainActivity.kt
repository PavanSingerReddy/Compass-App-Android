package com.diksoochi.compass

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.diksoochi.compass.ui.AppNavigation
import com.diksoochi.compass.ui.compass.CompassViewModel
import com.diksoochi.compass.ui.language.ProvideAppLanguage
import com.diksoochi.compass.ui.settings.SettingsViewModel
import com.diksoochi.compass.ui.theme.DiksoochiTheme
import com.diksoochi.compass.ui.theme.isDark

class MainActivity : ComponentActivity() {

    private val app get() = application as DiksoochiApp

    private val compassViewModel: CompassViewModel by viewModels {
        viewModelFactory { initializer { CompassViewModel(app.compassSource) } }
    }
    private val settingsViewModel: SettingsViewModel by viewModels {
        viewModelFactory { initializer { SettingsViewModel(app.settingsRepository) } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        // Waiting for the stored settings avoids a flash of the wrong language or theme.
        splashScreen.setKeepOnScreenCondition { settingsViewModel.settings.value == null }
        enableEdgeToEdge()

        setContent {
            val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
            val current = settings ?: return@setContent
            val dark = current.themeMode.isDark()

            // The app's theme can differ from the phone's, so the status bar icons follow the app.
            LaunchedEffect(dark) {
                val style = if (dark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            ProvideAppLanguage(current.language) {
                DiksoochiTheme(dark) {
                    AppNavigation(compassViewModel, settingsViewModel, current)
                }
            }
        }
    }
}
