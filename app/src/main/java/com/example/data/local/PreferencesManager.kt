package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.yogaDataStore: DataStore<Preferences> by preferencesDataStore(name = "yogalife_prefs")

data class LocalAppPreferences(
    val darkMode: Boolean = false,
    val languageCode: String = "en",
    val soundEnabled: Boolean = true,
    val hydrationCups: Int = 0,
    val hydrationDateKey: String = ""
)

class PreferencesManager(private val context: Context) {
    private val darkModeKey = booleanPreferencesKey("dark_mode")
    private val languageKey = stringPreferencesKey("language_code")
    private val soundKey = booleanPreferencesKey("sound_enabled")
    private val hydrationCupsKey = intPreferencesKey("hydration_cups")
    private val hydrationDateKey = stringPreferencesKey("hydration_date")

    val preferencesFlow: Flow<LocalAppPreferences> = context.yogaDataStore.data.map { prefs ->
        val today = todayKey()
        val storedDate = prefs[hydrationDateKey] ?: today
        val cups = if (storedDate == today) prefs[hydrationCupsKey] ?: 0 else 0
        LocalAppPreferences(
            darkMode = prefs[darkModeKey] ?: false,
            languageCode = prefs[languageKey] ?: "en",
            soundEnabled = prefs[soundKey] ?: true,
            hydrationCups = cups,
            hydrationDateKey = today
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.yogaDataStore.edit { it[darkModeKey] = enabled }
    }

    suspend fun setLanguageCode(code: String) {
        context.yogaDataStore.edit { it[languageKey] = code }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.yogaDataStore.edit { it[soundKey] = enabled }
    }

    suspend fun updateHydrationCups(cups: Int) {
        val clamped = cups.coerceIn(0, 16)
        context.yogaDataStore.edit {
            it[hydrationCupsKey] = clamped
            it[hydrationDateKey] = todayKey()
        }
    }

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
