package com.plantpal.app.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.plantpal.app.MainActivity
import com.plantpal.app.R

/**
 * NotificationHelper: Manages notification channels and issues contagion alerts and daily care reminders.
 * Maps to syllabus topic: Android Notifications & Background Services.
 */
class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_CONTAGION_ALERTS = "contagion_alerts"
        const val CHANNEL_CARE_REMINDERS = "care_reminders"

        const val NOTIFICATION_ID_CONTAGION = 1001
        const val NOTIFICATION_ID_REMINDER = 1002
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // High Importance Channel for rapid disease isolation
            val contagionChannel = NotificationChannel(
                CHANNEL_CONTAGION_ALERTS,
                "Contagion Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Urgent isolation warnings for highly contagious crop pathogens"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 300, 200, 300)
            }

            // Default Importance Channel for daily care & scout reminders
            val reminderChannel = NotificationChannel(
                CHANNEL_CARE_REMINDERS,
                "Daily Care Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily morning crop health scout reminders"
            }

            notificationManager.createNotificationChannel(contagionChannel)
            notificationManager.createNotificationChannel(reminderChannel)
        }
    }

    /**
     * Fires a high-priority notification when a contagious disease is identified with confidence >= 75%.
     */
    fun showContagionAlert(diseaseName: String, crop: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_CONTAGION_ALERTS)
            .setSmallIcon(R.drawable.ic_alert)
            .setContentTitle("🚨 Isolate This Plant Now!")
            .setContentText("Detected contagious $diseaseName on your $crop. Isolate to prevent field spread.")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Urgent Contagion Warning: $diseaseName detected on $crop with high confidence. Quarantine this plant immediately, disinfect shears with 10% bleach, and keep away from healthy crops.")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_CONTAGION, notification)
        } catch (securityEx: SecurityException) {
            // Handled when notification permission is revoked
        }
    }

    /**
     * Fires standard daily care reminder.
     */
    fun showCareReminder() {
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_CARE_REMINDERS)
            .setSmallIcon(R.drawable.ic_leaf)
            .setContentTitle("🌱 Morning PlantPal Check")
            .setContentText("Inspect leaf undersides for early blight or mite stippling today.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_REMINDER, notification)
        } catch (securityEx: SecurityException) {
            // Handled when notification permission is revoked
        }
    }
}
