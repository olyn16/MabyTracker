package com.mabytracker.app.notifications

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

class MabyNotificationWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : Worker(appContext, workerParams) {

    override fun doWork(): Result {
        val type = inputData.getString("notification_type") ?: "medication"
        val prefs = applicationContext.getSharedPreferences("maby_prefs", Context.MODE_PRIVATE)

        if (type == "medication") {
            val enabled = prefs.getBoolean("medication_reminders", true)
            if (enabled) {
                NotificationHelper.showMedicationReminder(
                    applicationContext,
                    "Medication Reminder",
                    "Time to take your scheduled maternal supplements."
                )
            }
        } else if (type == "care") {
            val enabled = prefs.getBoolean("care_alerts", true)
            if (enabled) {
                NotificationHelper.showCareAlert(
                    applicationContext,
                    "Care Alert",
                    "Time to check your infant feeding and sleep schedule."
                )
            }
        }

        return Result.success()
    }
}
