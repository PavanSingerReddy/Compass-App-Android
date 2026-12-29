package com.diksoochi.compass

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.diksoochi.compass.data.SettingsRepository
import com.diksoochi.compass.sensor.AndroidCompassSource
import com.diksoochi.compass.sensor.CompassSource

private val Context.settingsDataStore by preferencesDataStore(
    name = "settings",
    corruptionHandler = SettingsRepository.replaceDamagedFile,
)

class DiksoochiApp : Application() {
    val compassSource: CompassSource by lazy { AndroidCompassSource(this) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(settingsDataStore) }
}
