package com.diksoochi.compass.data

enum class ThemeMode { LIGHT, DARK, SYSTEM }

data class AppSettings(
    val language: AppLanguage = Edition.defaultLanguage,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
)
