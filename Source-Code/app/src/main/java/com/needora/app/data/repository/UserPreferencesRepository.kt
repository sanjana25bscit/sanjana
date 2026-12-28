package com.needora.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.needoraDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "needora_preferences"
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_THEME_OVERRIDE = booleanPreferencesKey("dark_theme_override")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val darkThemeOverride: Flow<Boolean?> = context.needoraDataStore.data.map { prefs ->
        prefs[Keys.DARK_THEME_OVERRIDE]
    }

    val onboardingCompleted: Flow<Boolean> = context.needoraDataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_COMPLETED] ?: false
    }

    suspend fun setDarkThemeOverride(enabled: Boolean?) {
        context.needoraDataStore.edit { prefs ->
            if (enabled == null) {
                prefs.remove(Keys.DARK_THEME_OVERRIDE)
            } else {
                prefs[Keys.DARK_THEME_OVERRIDE] = enabled
            }
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.needoraDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = completed
        }
    }
}
