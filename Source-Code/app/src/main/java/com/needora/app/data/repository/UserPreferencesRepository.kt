package com.needora.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class AuthMode {
    SIGNED_OUT,
    GUEST,
    DEMO_USER
}

data class SessionInfo(
    val mode: AuthMode = AuthMode.SIGNED_OUT,
    val displayName: String = "Guest",
    val email: String = ""
)

private val Context.needoraDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "needora_preferences"
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_THEME_OVERRIDE = booleanPreferencesKey("dark_theme_override")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val AUTH_MODE = stringPreferencesKey("auth_mode")
        val SESSION_DISPLAY_NAME = stringPreferencesKey("session_display_name")
        val SESSION_EMAIL = stringPreferencesKey("session_email")
    }

    val darkThemeOverride: Flow<Boolean?> = context.needoraDataStore.data.map { prefs ->
        prefs[Keys.DARK_THEME_OVERRIDE]
    }

    val onboardingCompleted: Flow<Boolean> = context.needoraDataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_COMPLETED] ?: false
    }

    // Stores non-sensitive UI preview session state only — never stores passwords.
    val sessionInfo: Flow<SessionInfo> = context.needoraDataStore.data.map { prefs ->
        val rawMode = prefs[Keys.AUTH_MODE]
        val mode = runCatching { AuthMode.valueOf(rawMode ?: AuthMode.SIGNED_OUT.name) }
            .getOrDefault(AuthMode.SIGNED_OUT)
        SessionInfo(
            mode = mode,
            displayName = prefs[Keys.SESSION_DISPLAY_NAME] ?: "Guest",
            email = prefs[Keys.SESSION_EMAIL] ?: ""
        )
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

    suspend fun setDemoSession(displayName: String, email: String) {
        context.needoraDataStore.edit { prefs ->
            prefs[Keys.AUTH_MODE] = AuthMode.DEMO_USER.name
            prefs[Keys.SESSION_DISPLAY_NAME] = displayName.ifBlank { "Member" }
            prefs[Keys.SESSION_EMAIL] = email
        }
    }

    suspend fun setGuestSession() {
        context.needoraDataStore.edit { prefs ->
            prefs[Keys.AUTH_MODE] = AuthMode.GUEST.name
            prefs[Keys.SESSION_DISPLAY_NAME] = "Guest"
            prefs.remove(Keys.SESSION_EMAIL)
        }
    }

    suspend fun signOut() {
        context.needoraDataStore.edit { prefs ->
            prefs[Keys.AUTH_MODE] = AuthMode.SIGNED_OUT.name
            prefs.remove(Keys.SESSION_DISPLAY_NAME)
            prefs.remove(Keys.SESSION_EMAIL)
        }
    }
}
