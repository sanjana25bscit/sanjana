package com.needora.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.needora.app.data.model.ActivityCategory
import com.needora.app.data.model.ActivityLibrary
import com.needora.app.data.model.MemberRole
import com.needora.app.data.model.QuizAttempt
import com.needora.app.data.model.PriorityCriteriaConfig
import com.needora.app.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class AuthMode {
    SIGNED_OUT,
    GUEST,
    LOCAL_MEMBER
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
        val PROFILE_PHONE = stringPreferencesKey("profile_phone")
        val PROFILE_NEIGHBORHOOD = stringPreferencesKey("profile_neighborhood")
        val PROFILE_BIO = stringPreferencesKey("profile_bio")
        val PROFILE_ROLE = stringPreferencesKey("profile_role")
        val WEIGHT_URGENCY = intPreferencesKey("weight_urgency")
        val WEIGHT_CRITICALITY = intPreferencesKey("weight_criticality")
        val WEIGHT_ACTIONABILITY = intPreferencesKey("weight_actionability")
        val WEIGHT_QUEUE_ATTENTION = intPreferencesKey("weight_queue_attention")
        val THRESHOLD_HIGH = intPreferencesKey("threshold_high")
        val THRESHOLD_MEDIUM = intPreferencesKey("threshold_medium")
        val QUIZ_COMPLETED = booleanPreferencesKey("quiz_completed")
        val QUIZ_CATEGORY = stringPreferencesKey("quiz_category")
        val QUIZ_ANSWERS = stringPreferencesKey("quiz_answers")
        val QUIZ_COMPLETED_AT = stringPreferencesKey("quiz_completed_at")
    }

    val darkThemeOverride: Flow<Boolean?> = context.needoraDataStore.data.map { prefs ->
        prefs[Keys.DARK_THEME_OVERRIDE]
    }

    val onboardingCompleted: Flow<Boolean> = context.needoraDataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_COMPLETED] ?: false
    }

    // Stores non-sensitive local session state only — passwords are never stored.
    val sessionInfo: Flow<SessionInfo> = context.needoraDataStore.data.map { prefs ->
        val rawMode = prefs[Keys.AUTH_MODE]
        val mode = when (rawMode) {
            "DEMO_USER", AuthMode.LOCAL_MEMBER.name -> AuthMode.LOCAL_MEMBER
            AuthMode.GUEST.name -> AuthMode.GUEST
            else -> AuthMode.SIGNED_OUT
        }
        SessionInfo(
            mode = mode,
            displayName = prefs[Keys.SESSION_DISPLAY_NAME] ?: "Guest",
            email = prefs[Keys.SESSION_EMAIL] ?: ""
        )
    }

    val userProfile: Flow<UserProfile> = context.needoraDataStore.data.map { prefs ->
        val rawRole = prefs[Keys.PROFILE_ROLE]
        val role = runCatching {
            MemberRole.valueOf(rawRole ?: MemberRole.COMMUNITY_MEMBER.name)
        }.getOrDefault(MemberRole.COMMUNITY_MEMBER)
        val rawMode = prefs[Keys.AUTH_MODE]
        val mode = when (rawMode) {
            "DEMO_USER", AuthMode.LOCAL_MEMBER.name -> AuthMode.LOCAL_MEMBER
            AuthMode.GUEST.name -> AuthMode.GUEST
            else -> AuthMode.SIGNED_OUT
        }
        val defaultName = if (mode == AuthMode.LOCAL_MEMBER) "Member" else "Needora Guest"
        UserProfile(
            displayName = prefs[Keys.SESSION_DISPLAY_NAME]?.takeIf { it.isNotBlank() } ?: defaultName,
            email = prefs[Keys.SESSION_EMAIL] ?: "",
            phone = prefs[Keys.PROFILE_PHONE] ?: "",
            neighborhood = prefs[Keys.PROFILE_NEIGHBORHOOD] ?: "",
            bio = prefs[Keys.PROFILE_BIO] ?: "",
            role = role
        )
    }

    val priorityCriteria: Flow<PriorityCriteriaConfig> = context.needoraDataStore.data.map { prefs ->
        PriorityCriteriaConfig(
            urgencyWeight = prefs[Keys.WEIGHT_URGENCY] ?: PriorityCriteriaConfig.DEFAULT.urgencyWeight,
            criticalityWeight = prefs[Keys.WEIGHT_CRITICALITY] ?: PriorityCriteriaConfig.DEFAULT.criticalityWeight,
            actionabilityWeight = prefs[Keys.WEIGHT_ACTIONABILITY] ?: PriorityCriteriaConfig.DEFAULT.actionabilityWeight,
            queueAttentionWeight = prefs[Keys.WEIGHT_QUEUE_ATTENTION] ?: PriorityCriteriaConfig.DEFAULT.queueAttentionWeight,
            highThresholdPercent = prefs[Keys.THRESHOLD_HIGH] ?: PriorityCriteriaConfig.DEFAULT.highThresholdPercent,
            mediumThresholdPercent = prefs[Keys.THRESHOLD_MEDIUM] ?: PriorityCriteriaConfig.DEFAULT.mediumThresholdPercent
        ).normalized()
    }

    val lastQuizAttempt: Flow<QuizAttempt?> = context.needoraDataStore.data.map { prefs ->
        if (prefs[Keys.QUIZ_COMPLETED] != true) {
            null
        } else {
            val category = runCatching {
                prefs[Keys.QUIZ_CATEGORY]?.let { ActivityCategory.valueOf(it) }
            }.getOrNull()
            val answers = ActivityLibrary.decodeAnswers(prefs[Keys.QUIZ_ANSWERS] ?: "")
            ActivityLibrary.buildAttempt(
                answers = answers,
                category = category,
                completedAt = prefs[Keys.QUIZ_COMPLETED_AT] ?: "",
                isFinalized = true
            )
        }
    }

    suspend fun saveQuizAttempt(attempt: QuizAttempt) {
        context.needoraDataStore.edit { prefs ->
            prefs[Keys.QUIZ_COMPLETED] = true
            if (attempt.category == null) {
                prefs.remove(Keys.QUIZ_CATEGORY)
            } else {
                prefs[Keys.QUIZ_CATEGORY] = attempt.category.name
            }
            prefs[Keys.QUIZ_ANSWERS] = ActivityLibrary.encodeAnswers(attempt.answers)
            prefs[Keys.QUIZ_COMPLETED_AT] = attempt.completedAt
        }
    }

    suspend fun clearQuizAttempt() {
        context.needoraDataStore.edit { prefs ->
            prefs.remove(Keys.QUIZ_COMPLETED)
            prefs.remove(Keys.QUIZ_CATEGORY)
            prefs.remove(Keys.QUIZ_ANSWERS)
            prefs.remove(Keys.QUIZ_COMPLETED_AT)
        }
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

    suspend fun setLocalMemberSession(displayName: String, email: String) {
        context.needoraDataStore.edit { prefs ->
            prefs[Keys.AUTH_MODE] = AuthMode.LOCAL_MEMBER.name
            prefs[Keys.SESSION_DISPLAY_NAME] = displayName.trim().ifBlank { "Member" }
            if (email.isBlank()) {
                prefs.remove(Keys.SESSION_EMAIL)
            } else {
                prefs[Keys.SESSION_EMAIL] = email.trim()
            }
        }
    }

    suspend fun setGuestSession() {
        context.needoraDataStore.edit { prefs ->
            prefs[Keys.AUTH_MODE] = AuthMode.GUEST.name
            prefs[Keys.SESSION_DISPLAY_NAME] = "Guest"
            prefs.remove(Keys.SESSION_EMAIL)
        }
    }

    suspend fun updateProfile(profile: UserProfile) {
        context.needoraDataStore.edit { prefs ->
            prefs[Keys.SESSION_DISPLAY_NAME] = profile.displayName.trim().ifBlank { "Member" }
            if (profile.email.isBlank()) {
                prefs.remove(Keys.SESSION_EMAIL)
            } else {
                prefs[Keys.SESSION_EMAIL] = profile.email.trim()
            }
            if (profile.phone.isBlank()) {
                prefs.remove(Keys.PROFILE_PHONE)
            } else {
                prefs[Keys.PROFILE_PHONE] = profile.phone.trim()
            }
            if (profile.neighborhood.isBlank()) {
                prefs.remove(Keys.PROFILE_NEIGHBORHOOD)
            } else {
                prefs[Keys.PROFILE_NEIGHBORHOOD] = profile.neighborhood.trim()
            }
            if (profile.bio.isBlank()) {
                prefs.remove(Keys.PROFILE_BIO)
            } else {
                prefs[Keys.PROFILE_BIO] = profile.bio.trim()
            }
            prefs[Keys.PROFILE_ROLE] = profile.role.name
        }
    }

    suspend fun signOut() {
        context.needoraDataStore.edit { prefs ->
            prefs[Keys.AUTH_MODE] = AuthMode.SIGNED_OUT.name
            prefs.remove(Keys.SESSION_DISPLAY_NAME)
            prefs.remove(Keys.SESSION_EMAIL)
        }
    }

    suspend fun setPriorityCriteria(config: PriorityCriteriaConfig) {
        val safe = config.normalized()
        context.needoraDataStore.edit { prefs ->
            prefs[Keys.WEIGHT_URGENCY] = safe.urgencyWeight
            prefs[Keys.WEIGHT_CRITICALITY] = safe.criticalityWeight
            prefs[Keys.WEIGHT_ACTIONABILITY] = safe.actionabilityWeight
            prefs[Keys.WEIGHT_QUEUE_ATTENTION] = safe.queueAttentionWeight
            prefs[Keys.THRESHOLD_HIGH] = safe.highThresholdPercent
            prefs[Keys.THRESHOLD_MEDIUM] = safe.mediumThresholdPercent
        }
    }
}
