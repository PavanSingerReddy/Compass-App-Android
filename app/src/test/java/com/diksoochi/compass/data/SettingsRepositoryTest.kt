package com.diksoochi.compass.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class SettingsRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    /** Opens the settings file the way a newly started app does, and closes it again afterwards. */
    private fun <T> appRun(block: suspend (DataStore<Preferences>) -> T): T = runBlocking {
        val job = Job()
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) {
            File(folder.root, "settings.preferences_pb")
        }
        block(store).also { job.cancelAndJoin() }
    }

    private fun storedSettings() = appRun { SettingsRepository(it).settings.first() }

    @Test
    fun `a new installation starts in the edition's language`() {
        assertEquals(Edition.defaultLanguage, storedSettings().language)
    }

    @Test
    fun `every language survives a restart`() {
        for (language in AppLanguage.entries) {
            appRun { SettingsRepository(it).setLanguage(language) }
            assertEquals(language, storedSettings().language)
        }
    }

    @Test
    fun `changing the language leaves the other settings alone`() {
        appRun {
            val repository = SettingsRepository(it)
            repository.setThemeMode(ThemeMode.DARK)
            repository.setHapticsEnabled(false)
            repository.setSoundEnabled(true)
            repository.setLanguage(AppLanguage.ENGLISH)
        }
        assertEquals(AppSettings(AppLanguage.ENGLISH, ThemeMode.DARK, false, true), storedSettings())
    }

    @Test
    fun `a stored language this edition does not know falls back to its own`() {
        appRun { store -> store.edit { it[stringPreferencesKey("language")] = "KLINGON" } }
        assertEquals(Edition.defaultLanguage, storedSettings().language)
    }
}
