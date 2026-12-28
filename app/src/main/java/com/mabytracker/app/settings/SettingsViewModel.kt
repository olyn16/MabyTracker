package com.mabytracker.app.settings

import android.app.Application
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import com.mabytracker.app.MabyDatabase
import com.mabytracker.app.auth.UserSessionManager
import com.mabytracker.app.notifications.MabyNotificationWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

data class SettingsUiState(
    val medicationReminders: Boolean = true,
    val careAlerts: Boolean = true,
    val appVersion: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val userPassword: String = "",
    val isLoadingUser: Boolean = true
)

class SettingsViewModel(
    application: Application,
    private val database: MabyDatabase,
    private val sharedPreferences: SharedPreferences,
    private val sessionManager: UserSessionManager
) : AndroidViewModel(application) {

    private val currentUserId: String
        get() = sessionManager.currentUserId

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            medicationReminders = sharedPreferences.getBoolean("medication_reminders", true),
            careAlerts = sharedPreferences.getBoolean("care_alerts", true),
            appVersion = resolveAppVersion(application)
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        observeActiveUser()
    }

    private fun resolveAppVersion(application: Application): String {
        return try {
            val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                application.packageManager.getPackageInfo(
                    application.packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                application.packageManager.getPackageInfo(application.packageName, 0)
            }
            val version = packageInfo.versionName?.takeIf { it.isNotBlank() } ?: "1.0"
            if (version.startsWith("v", ignoreCase = true)) version else "v$version"
        } catch (_: Exception) {
            "v1.0"
        }
    }

    private fun observeActiveUser() {
        viewModelScope.launch {
            sessionManager.activeUserId.collect { userId ->
                if (userId.isBlank()) {
                    _uiState.value = _uiState.value.copy(
                        userName = "",
                        userEmail = "",
                        userPassword = "",
                        isLoadingUser = false
                    )
                } else {
                    loadUserCredentialsFor(userId)
                }
            }
        }
    }

    fun loadUserCredentials() {
        val userId = currentUserId
        if (userId.isBlank()) {
            _uiState.value = _uiState.value.copy(
                userName = "",
                userEmail = "",
                userPassword = "",
                isLoadingUser = false
            )
            return
        }
        viewModelScope.launch {
            loadUserCredentialsFor(userId)
        }
    }

    private suspend fun loadUserCredentialsFor(userId: String) {
        val user = database.userDao().getUserById(userId)
        if (user != null) {
            _uiState.value = _uiState.value.copy(
                userName = user.fullName,
                userEmail = user.email,
                userPassword = user.passwordHash,
                isLoadingUser = false
            )
        } else {
            _uiState.value = _uiState.value.copy(
                userName = "",
                userEmail = "",
                userPassword = "",
                isLoadingUser = false
            )
        }
    }

    fun updateCredentials(
        newName: String,
        newEmail: String,
        newPassword: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val userId = currentUserId
        if (userId.isBlank()) {
            onResult(false, "No active user session.")
            return
        }
        viewModelScope.launch {
            val trimmedName = newName.trim()
            val trimmedEmail = newEmail.trim()
            val trimmedPassword = newPassword.trim()

            if (trimmedName.isBlank()) {
                onResult(false, "Name cannot be empty.")
                return@launch
            }
            if (trimmedEmail.isBlank() || !trimmedEmail.contains("@") || !trimmedEmail.contains(".")) {
                onResult(false, "Please enter a valid email address.")
                return@launch
            }
            if (trimmedPassword.isNotBlank()) {
                val hasLetter = trimmedPassword.any { it.isLetter() }
                val hasNumber = trimmedPassword.any { it.isDigit() }
                if (trimmedPassword.length < 8 || !hasLetter || !hasNumber) {
                    onResult(false, "Password must be at least 8 chars, with 1 letter and 1 number.")
                    return@launch
                }
            }

            val existingUser = database.userDao().getUserByEmail(trimmedEmail)
            if (existingUser != null && existingUser.userId != userId) {
                onResult(false, "Email is already registered by another account.")
                return@launch
            }

            val currentUser = database.userDao().getUserById(userId)
            val passwordToSave = if (trimmedPassword.isNotBlank()) trimmedPassword else (currentUser?.passwordHash ?: "")
            val updatedUser = currentUser?.copy(
                fullName = trimmedName,
                email = trimmedEmail,
                passwordHash = passwordToSave
            ) ?: com.mabytracker.app.auth.UserEntity(
                userId = userId,
                fullName = trimmedName,
                email = trimmedEmail,
                passwordHash = passwordToSave,
                phoneNumber = null,
                dateOfBirth = null,
                pregnancyStartDate = null,
                babyProfile = null
            )

            database.userDao().insertUser(updatedUser)
            if (sessionManager.isRememberMeEnabled &&
                (sessionManager.rememberedEmail.equals(currentUser?.email ?: "", ignoreCase = true) ||
                    sessionManager.rememberedEmail.equals(updatedUser.email, ignoreCase = true))
            ) {
                sessionManager.saveRememberedCredentials(updatedUser.email, updatedUser.passwordHash)
            }
            _uiState.value = _uiState.value.copy(
                userName = updatedUser.fullName,
                userEmail = updatedUser.email,
                userPassword = updatedUser.passwordHash
            )
            onResult(true, null)
        }
    }

    fun setMedicationReminders(enabled: Boolean) {
        sharedPreferences.edit().putBoolean("medication_reminders", enabled).apply()
        _uiState.value = _uiState.value.copy(medicationReminders = enabled)

        val workManager = WorkManager.getInstance(getApplication())
        if (enabled) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .build()
            val request = PeriodicWorkRequestBuilder<MabyNotificationWorker>(
                6, TimeUnit.HOURS
            )
                .setInputData(workDataOf("notification_type" to "medication"))
                .setConstraints(constraints)
                .build()
            workManager.enqueueUniquePeriodicWork(
                "medication_reminder_work",
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        } else {
            workManager.cancelUniqueWork("medication_reminder_work")
        }
    }

    fun setCareAlerts(enabled: Boolean) {
        sharedPreferences.edit().putBoolean("care_alerts", enabled).apply()
        _uiState.value = _uiState.value.copy(careAlerts = enabled)

        val workManager = WorkManager.getInstance(getApplication())
        if (enabled) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .build()
            val request = PeriodicWorkRequestBuilder<MabyNotificationWorker>(
                6, TimeUnit.HOURS
            )
                .setInputData(workDataOf("notification_type" to "care"))
                .setConstraints(constraints)
                .build()
            workManager.enqueueUniquePeriodicWork(
                "care_alert_work",
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        } else {
            workManager.cancelUniqueWork("care_alert_work")
        }
    }

    fun logout() {
        sessionManager.clearSession()
    }

    fun deleteAccount(onSuccess: () -> Unit) {
        val userId = currentUserId
        viewModelScope.launch {
            if (userId.isNotBlank()) {
                database.appointmentDao().deleteAllAppointmentsForMother(userId)
                database.consultationDao().deleteAllNotesForMother(userId)
                database.maternalHealthDao().deleteAllKickRecordsForMother(userId)
                database.maternalHealthDao().deleteAllWellnessRecordsForMother(userId)
                database.medicationContractionDao().deleteAllContractionsForMother(userId)
                database.medicationContractionDao().deleteAllMedicationsForMother(userId)
                database.newbornCareDao().deleteAllCareRecordsForMother(userId)
                database.infantDevelopmentDao().deleteAllGrowthRecordsForMother(userId)
                database.infantDevelopmentDao().deleteAllVaccinationRecordsForMother(userId)
                database.reportDao().deleteAllReportsForMother(userId)
                database.babyDao().deleteAllBabiesForMother(userId)
                database.userDao().deleteUser(userId)
            }

            WorkManager.getInstance(getApplication()).cancelAllWork()
            sessionManager.clearRememberedCredentials()
            sessionManager.clearSession()

            sharedPreferences.edit()
                .remove("medication_reminders")
                .remove("care_alerts")
                .apply()

            onSuccess()
        }
    }
}
