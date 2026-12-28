package com.mabytracker.app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

object NotificationHelper {
    const val MEDICATION_CHANNEL_ID = "medication_reminders_channel"
    const val CARE_CHANNEL_ID = "care_alerts_channel"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nameMed = "Medication Reminders"
            val descMed = "Alerts for maternal supplements and medications"
            val channelMed = NotificationChannel(MEDICATION_CHANNEL_ID, nameMed, NotificationManager.IMPORTANCE_HIGH).apply {
                description = descMed
            }

            val nameCare = "Care Alerts"
            val descCare = "Infant feeding, sleep, and newborn care notifications"
            val channelCare = NotificationChannel(CARE_CHANNEL_ID, nameCare, NotificationManager.IMPORTANCE_HIGH).apply {
                description = descCare
            }

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channelMed)
            notificationManager.createNotificationChannel(channelCare)
        }
    }

    fun showMedicationReminder(
        context: Context,
        title: String,
        message: String,
        notificationId: Int = 1001,
        medicationId: String? = null
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return
            }
        }

        val builder = NotificationCompat.Builder(context, MEDICATION_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        if (!medicationId.isNullOrBlank()) {
            val takenIntent = Intent(context, NotificationActionReceiver::class.java).apply {
                action = NotificationActionReceiver.ACTION_MARK_MEDICATION_TAKEN
                putExtra(NotificationActionReceiver.EXTRA_MEDICATION_ID, medicationId)
                putExtra(NotificationActionReceiver.EXTRA_NOTIFICATION_ID, notificationId)
            }
            val takenPendingIntent = PendingIntent.getBroadcast(
                context,
                notificationId,
                takenIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(
                android.R.drawable.checkbox_on_background,
                "Mark as Taken",
                takenPendingIntent
            )
        }

        try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    fun showCareAlert(context: Context, title: String, message: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return
            }
        }

        val builder = NotificationCompat.Builder(context, CARE_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(context).notify(1002, builder.build())
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    fun scheduleMedicationReminder(
        context: Context,
        medicationId: String,
        name: String,
        dosage: String,
        timeOfDay: String
    ) {
        val initialDelayMillis = computeDelayUntilTimeMillis(timeOfDay)
        val inputData = Data.Builder()
            .putString("notification_type", "medication")
            .putString("medication_id", medicationId)
            .putString("medication_name", name)
            .putString("medication_dosage", dosage)
            .putString("medication_time", timeOfDay)
            .putInt("notification_id", medicationId.hashCode())
            .build()

        val request = PeriodicWorkRequestBuilder<MabyNotificationWorker>(
            24, TimeUnit.HOURS
        )
            .setInitialDelay(initialDelayMillis, TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .addTag("medication_reminder")
            .build()

        WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
            "med_reminder_$medicationId",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancelMedicationReminder(context: Context, medicationId: String) {
        WorkManager.getInstance(context.applicationContext)
            .cancelUniqueWork("med_reminder_$medicationId")
    }

    private fun computeDelayUntilTimeMillis(timeOfDay: String): Long {
        val parsedDate = try {
            SimpleDateFormat("hh:mm a", Locale.getDefault()).parse(timeOfDay.trim())
        } catch (_: Exception) {
            null
        } ?: try {
            SimpleDateFormat("hh:mm a", Locale.US).parse(timeOfDay.trim())
        } catch (_: Exception) {
            null
        } ?: return TimeUnit.MINUTES.toMillis(1)

        val parsedCal = Calendar.getInstance().apply { time = parsedDate }
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, parsedCal.get(Calendar.HOUR_OF_DAY))
            set(Calendar.MINUTE, parsedCal.get(Calendar.MINUTE))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (!target.after(now)) {
            target.add(Calendar.DAY_OF_YEAR, 1)
        }
        return (target.timeInMillis - now.timeInMillis).coerceAtLeast(0L)
    }
}
