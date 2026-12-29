package com.diksoochi.compass.data

enum class AppLanguage(val tag: String) {
    TELUGU("te-IN"),
    ENGLISH("en-IN"),
}

enum class ThemeMode { LIGHT, DARK, SYSTEM }

data class AppSettings(
    val language: AppLanguage = AppLanguage.TELUGU,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
)
