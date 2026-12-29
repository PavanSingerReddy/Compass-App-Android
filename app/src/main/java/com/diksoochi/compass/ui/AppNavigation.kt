package com.diksoochi.compass.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.diksoochi.compass.data.AppSettings
import com.diksoochi.compass.ui.about.AboutScreen
import com.diksoochi.compass.ui.calibration.CalibrationScreen
import com.diksoochi.compass.ui.compass.CompassScreen
import com.diksoochi.compass.ui.compass.CompassViewModel
import com.diksoochi.compass.ui.howto.HowToScreen
import com.diksoochi.compass.ui.settings.SettingsScreen
import com.diksoochi.compass.ui.settings.SettingsViewModel

private object Routes {
    const val COMPASS = "compass"
    const val CALIBRATION = "calibration"
    const val HOW_TO = "how-to"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
}

private const val TRANSITION_MILLIS = 260

@Composable
fun AppNavigation(
    compassViewModel: CompassViewModel,
    settingsViewModel: SettingsViewModel,
    settings: AppSettings,
) {
    val navController = rememberNavController()
    val back: () -> Unit = { navController.popFromVisibleScreen() }

    NavHost(
        navController = navController,
        startDestination = Routes.COMPASS,
        modifier = Modifier.background(MaterialTheme.colorScheme.background),
        enterTransition = {
            fadeIn(tween(TRANSITION_MILLIS)) + slideInVertically(tween(TRANSITION_MILLIS)) { it / 24 }
        },
        exitTransition = { fadeOut(tween(TRANSITION_MILLIS)) },
        popEnterTransition = { fadeIn(tween(TRANSITION_MILLIS)) },
        popExitTransition = {
            fadeOut(tween(TRANSITION_MILLIS)) + slideOutVertically(tween(TRANSITION_MILLIS)) { it / 24 }
        },
    ) {
        composable(Routes.COMPASS) {
            CompassScreen(
                viewModel = compassViewModel,
                settings = settings,
                onOpenCalibration = { navController.openOnce(Routes.CALIBRATION) },
                onOpenHowTo = { navController.openOnce(Routes.HOW_TO) },
                onOpenSettings = { navController.openOnce(Routes.SETTINGS) },
            )
        }
        composable(Routes.CALIBRATION) { CalibrationScreen(compassViewModel, back) }
        composable(Routes.HOW_TO) { HowToScreen(back) }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                settings = settings,
                onLanguageChange = settingsViewModel::setLanguage,
                onThemeChange = settingsViewModel::setThemeMode,
                onHapticsChange = settingsViewModel::setHapticsEnabled,
                onSoundChange = settingsViewModel::setSoundEnabled,
                onOpenAbout = { navController.openOnce(Routes.ABOUT) },
                onBack = back,
            )
        }
        composable(Routes.ABOUT) { AboutScreen(back) }
    }
}

/** An unsteady double tap must not open the same screen twice. */
private fun NavController.openOnce(route: String) = navigate(route) { launchSingleTop = true }

/**
 * Ignores taps while a screen is already sliding away. A double tap on "back" would otherwise pop
 * the compass as well and leave an empty window.
 */
private fun NavController.popFromVisibleScreen() {
    if (currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) popBackStack()
}
