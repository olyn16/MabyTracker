package com.mabytracker.app.auth

import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Holds the currently logged-in user's ID reactively so all ViewModels
 * automatically switch to the active account's Room records without needing
 * an app restart.
 */
class UserSessionManager(private val sharedPreferences: SharedPreferences) {

    private val _activeUserId = MutableStateFlow(resolveInitialUserId())
    val activeUserId: StateFlow<String> = _activeUserId.asStateFlow()

    val currentUserId: String
        get() = _activeUserId.value

    val isLoggedIn: Boolean
        get() = sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false) && _activeUserId.value.isNotBlank()

    private fun resolveInitialUserId(): String {
        val loggedIn = sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false)
        if (!loggedIn) return ""
        val savedId = sharedPreferences.getString(KEY_CURRENT_USER_ID, null)
        if (!savedId.isNullOrBlank()) return savedId
        // Backwards compatibility for an existing single-account session saved before multi-account support
        sharedPreferences.edit().putString(KEY_CURRENT_USER_ID, LEGACY_USER_ID).apply()
        return LEGACY_USER_ID
    }

    fun setActiveUser(userId: String) {
        sharedPreferences.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_CURRENT_USER_ID, userId)
            .apply()
        _activeUserId.value = userId
    }

    fun clearSession() {
        sharedPreferences.edit()
            .putBoolean(KEY_IS_LOGGED_IN, false)
            .remove(KEY_CURRENT_USER_ID)
            .apply()
        _activeUserId.value = ""
    }

    val isRememberMeEnabled: Boolean
        get() = sharedPreferences.getBoolean(KEY_REMEMBER_ME, false)

    val rememberedEmail: String
        get() = if (isRememberMeEnabled) sharedPreferences.getString(KEY_REMEMBERED_EMAIL, "") ?: "" else ""

    val rememberedPassword: String
        get() = if (isRememberMeEnabled) sharedPreferences.getString(KEY_REMEMBERED_PASSWORD, "") ?: "" else ""

    fun saveRememberedCredentials(email: String, password: String) {
        sharedPreferences.edit()
            .putBoolean(KEY_REMEMBER_ME, true)
            .putString(KEY_REMEMBERED_EMAIL, email)
            .putString(KEY_REMEMBERED_PASSWORD, password)
            .apply()
    }

    fun clearRememberedCredentials() {
        sharedPreferences.edit()
            .putBoolean(KEY_REMEMBER_ME, false)
            .remove(KEY_REMEMBERED_EMAIL)
            .remove(KEY_REMEMBERED_PASSWORD)
            .apply()
    }

    companion object {
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_CURRENT_USER_ID = "current_user_id"
        private const val KEY_REMEMBER_ME = "remember_me"
        private const val KEY_REMEMBERED_EMAIL = "remembered_email"
        private const val KEY_REMEMBERED_PASSWORD = "remembered_password"
        const val LEGACY_USER_ID = "user_123"
    }
}
