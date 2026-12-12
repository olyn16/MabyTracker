package com.mabytracker.app.settings

import android.app.Application
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import com.mabytracker.app.MabyDatabase
import com.mabytracker.app.notifications.MabyNotificationWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

data class SettingsUiState(
    val medicationReminders: Boolean = true,
    val careAlerts: Boolean = true,
    val appVersion: String = "v1.0.0",
    val userName: String = "",
    val userEmail: String = "",
    val userPassword: String = "",
    val isLoadingUser: Boolean = true
)

class SettingsViewModel(
    application: Application,
    private val database: MabyDatabase,
    private val sharedPreferences: SharedPreferences,
    private val currentUserId: String = "user_123"
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            medicationReminders = sharedPreferences.getBoolean("medication_reminders", true),
            careAlerts = sharedPreferences.getBoolean("care_alerts", true)
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadUserCredentials()
    }

    fun loadUserCredentials() {
        viewModelScope.launch {
            val user = database.userDao().getUserById(currentUserId)
            if (user != null) {
                _uiState.value = _uiState.value.copy(
                    userName = user.fullName,
                    userEmail = user.email,
                    userPassword = user.passwordHash,
                    isLoadingUser = false
                )
            } else {
                _uiState.value = _uiState.value.copy(isLoadingUser = false)
            }
        }
    }

    fun updateCredentials(
        newName: String,
        newEmail: String,
        newPassword: String,
        onResult: (Boolean, String?) -> Unit
    ) {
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
            if (existingUser != null && existingUser.userId != currentUserId) {
                onResult(false, "Email is already registered by another account.")
                return@launch
            }

            val currentUser = database.userDao().getUserById(currentUserId)
            val passwordToSave = if (trimmedPassword.isNotBlank()) trimmedPassword else (currentUser?.passwordHash ?: "")
            val updatedUser = currentUser?.copy(
                fullName = trimmedName,
                email = trimmedEmail,
                passwordHash = passwordToSave
            ) ?: com.mabytracker.app.auth.UserEntity(
                userId = currentUserId,
                fullName = trimmedName,
                email = trimmedEmail,
                passwordHash = passwordToSave,
                phoneNumber = null,
                dateOfBirth = null,
                pregnancyStartDate = null,
                babyProfile = null
            )

            database.userDao().insertUser(updatedUser)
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
        sharedPreferences.edit().putBoolean("is_logged_in", false).apply()
    }

    fun deleteAccount(onSuccess: () -> Unit) {
        viewModelScope.launch {
            database.appointmentDao().deleteAllAppointmentsForMother(currentUserId)
            database.consultationDao().deleteAllNotesForMother(currentUserId)
            database.maternalHealthDao().deleteAllKickRecordsForMother(currentUserId)
            database.maternalHealthDao().deleteAllWellnessRecordsForMother(currentUserId)
            database.medicationContractionDao().deleteAllContractionsForMother(currentUserId)
            database.medicationContractionDao().deleteAllMedicationsForMother(currentUserId)
            database.newbornCareDao().deleteAllCareRecordsForMother(currentUserId)
            database.infantDevelopmentDao().deleteAllGrowthRecordsForMother(currentUserId)
            database.infantDevelopmentDao().deleteAllVaccinationRecordsForMother(currentUserId)
            database.reportDao().deleteAllReportsForMother(currentUserId)
            database.babyDao().deleteAllBabiesForMother(currentUserId)
            database.userDao().deleteUser(currentUserId)

            WorkManager.getInstance(getApplication()).cancelAllWork()

            sharedPreferences.edit()
                .putBoolean("is_logged_in", false)
                .remove("medication_reminders")
                .remove("care_alerts")
                .apply()

            onSuccess()
        }
    }
}
