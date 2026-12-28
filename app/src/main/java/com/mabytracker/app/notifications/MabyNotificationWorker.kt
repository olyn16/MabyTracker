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
                val medId = inputData.getString("medication_id")
                val medName = inputData.getString("medication_name")
                val medDosage = inputData.getString("medication_dosage")
                val medTime = inputData.getString("medication_time")
                val notificationId = inputData.getInt("notification_id", 1001)

                val title = if (!medName.isNullOrBlank()) {
                    "Medication Reminder: $medName"
                } else {
                    "Medication Reminder"
                }
                val message = if (!medName.isNullOrBlank()) {
                    val dosePart = if (!medDosage.isNullOrBlank()) " ($medDosage)" else ""
                    val timePart = if (!medTime.isNullOrBlank()) " — scheduled for $medTime" else ""
                    "Time to take $medName$dosePart$timePart."
                } else {
                    "Time to take your scheduled maternal supplements."
                }

                NotificationHelper.showMedicationReminder(
                    applicationContext,
                    title,
                    message,
                    notificationId,
                    medId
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
