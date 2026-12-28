package com.mabytracker.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.mabytracker.app.MabyDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_MARK_MEDICATION_TAKEN) return
        val medicationId = intent.getStringExtra(EXTRA_MEDICATION_ID) ?: return
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 1001)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                MabyDatabase.getDatabase(context.applicationContext)
                    .medicationContractionDao()
                    .markMedicationTaken(medicationId)
                NotificationManagerCompat.from(context.applicationContext).cancel(notificationId)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_MARK_MEDICATION_TAKEN = "com.mabytracker.app.ACTION_MARK_MEDICATION_TAKEN"
        const val EXTRA_MEDICATION_ID = "extra_medication_id"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    }
}
