package com.vikasbhardwaj.medicalcalculator.presentation.util

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.*
import kotlinx.coroutines.flow.first

object PreferenceUtils {

    private val Context.dataStore by preferencesDataStore(name = "settings")

    private val DARK_THEME_KEY = booleanPreferencesKey("dark_theme")
    private val NOTIFICATIONS_ENABLED_KEY = booleanPreferencesKey("notifications_enabled")

    // Load settings
    suspend fun isDarkTheme(context: Context): Boolean {
        val preferences = context.dataStore.data.first()
        return preferences[DARK_THEME_KEY] ?: false
    }

    suspend fun areNotificationsEnabled(context: Context): Boolean {
        val preferences = context.dataStore.data.first()
        return preferences[NOTIFICATIONS_ENABLED_KEY] ?: true
    }

    // Save settings
    suspend fun saveDarkTheme(context: Context, isDark: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DARK_THEME_KEY] = isDark
        }
    }

    suspend fun saveNotificationsEnabled(context: Context, isEnabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[NOTIFICATIONS_ENABLED_KEY] = isEnabled
        }
    }
}
