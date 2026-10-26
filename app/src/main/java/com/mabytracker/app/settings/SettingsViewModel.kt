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
    val appVersion: String = "v1.0.0"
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
