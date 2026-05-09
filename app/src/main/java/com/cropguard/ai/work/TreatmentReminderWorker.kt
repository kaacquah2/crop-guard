package com.cropguard.ai.work

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.cropguard.ai.R
import com.cropguard.ai.presentation.MainActivity
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * WorkManager worker that fires a local push notification reminding the
 * farmer to re-scan their crop and track treatment progress.
 */
@HiltWorker
class TreatmentReminderWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {

    companion object {
        const val CHANNEL_ID = "treatment_reminders"
        const val KEY_DISEASE_NAME = "disease_name"
        const val KEY_DETECTION_ID = "detection_id"
        const val KEY_DAY = "reminder_day"
    }

    override suspend fun doWork(): Result {
        val diseaseName = inputData.getString(KEY_DISEASE_NAME) ?: "your crop"
        val day = inputData.getInt(KEY_DAY, 1)

        createNotificationChannel()

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val title = when (day) {
            1 -> context.getString(R.string.notification_reminder_title_day1)
            3 -> context.getString(R.string.notification_reminder_title_day3)
            else -> context.getString(R.string.notification_reminder_title_day7)
        }
        val body = when (day) {
            1 -> context.getString(R.string.notification_reminder_body_day1, diseaseName)
            3 -> context.getString(R.string.notification_reminder_body_day3, diseaseName)
            else -> context.getString(R.string.notification_reminder_body_day7, diseaseName)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(System.currentTimeMillis().toInt(), notification)

        return Result.success()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_reminders),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_channel_reminders_desc)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }
}
