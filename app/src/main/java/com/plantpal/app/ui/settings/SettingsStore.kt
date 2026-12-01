package com.plantpal.app.ui.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "plantpal_settings")

/**
 * SettingsStore: Manages app user preferences with Jetpack DataStore Preferences.
 */
class SettingsStore(private val context: Context) {

    companion object {
        val KEY_REMINDERS_ENABLED = booleanPreferencesKey("key_reminders_enabled")
        val KEY_CONFIDENCE_THRESHOLD = floatPreferencesKey("key_confidence_threshold")
        val KEY_TEMP_UNIT = stringPreferencesKey("key_temp_unit")
        val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("key_onboarding_completed")
    }

    val remindersEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_REMINDERS_ENABLED] ?: true
    }

    val confidenceThreshold: Flow<Float> = context.dataStore.data.map { prefs ->
        prefs[KEY_CONFIDENCE_THRESHOLD] ?: 0.60f
    }

    val tempUnit: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_TEMP_UNIT] ?: "°C"
    }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_ONBOARDING_COMPLETED] ?: false
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_REMINDERS_ENABLED] = enabled
        }
    }

    suspend fun setConfidenceThreshold(threshold: Float) {
        context.dataStore.edit { prefs ->
            prefs[KEY_CONFIDENCE_THRESHOLD] = threshold
        }
    }

    suspend fun setTempUnit(unit: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TEMP_UNIT] = unit
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_COMPLETED] = completed
        }
    }
}
