package com.diksoochi.compass.data

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/** Stores the user's choices on the phone. Nothing leaves the device. */
class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    val settings: Flow<AppSettings> = dataStore.data
        // A failing disk must not stop the compass from opening; use the defaults instead.
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { preferences ->
            val defaults = AppSettings()
            AppSettings(
                language = preferences[LANGUAGE].toEnum(defaults.language),
                themeMode = preferences[THEME].toEnum(defaults.themeMode),
                hapticsEnabled = preferences[HAPTICS] ?: defaults.hapticsEnabled,
                soundEnabled = preferences[SOUND] ?: defaults.soundEnabled,
            )
        }

    suspend fun setLanguage(language: AppLanguage) = write(LANGUAGE, language.name)

    suspend fun setThemeMode(mode: ThemeMode) = write(THEME, mode.name)

    suspend fun setHapticsEnabled(enabled: Boolean) = write(HAPTICS, enabled)

    suspend fun setSoundEnabled(enabled: Boolean) = write(SOUND, enabled)

    private suspend fun <T> write(key: Preferences.Key<T>, value: T) {
        try {
            dataStore.edit { it[key] = value }
        } catch (_: IOException) {
            // Storage is full or failing. The setting stays as it was, which the screen shows.
        }
    }

    private inline fun <reified T : Enum<T>> String?.toEnum(default: T): T =
        enumValues<T>().firstOrNull { it.name == this } ?: default

    companion object {
        /**
         * Starts again with the defaults when the file is damaged. The store has to be created with this:
         * otherwise the app opens, but no setting can ever be saved again.
         */
        val replaceDamagedFile = ReplaceFileCorruptionHandler { emptyPreferences() }

        private val LANGUAGE = stringPreferencesKey("language")
        private val THEME = stringPreferencesKey("theme")
        private val HAPTICS = booleanPreferencesKey("haptics")
        private val SOUND = booleanPreferencesKey("sound")
    }
}
