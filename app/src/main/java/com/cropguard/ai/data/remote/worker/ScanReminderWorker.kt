package com.cropguard.ai.data.remote.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.cropguard.ai.domain.usecase.stats.StreakManager
import com.cropguard.ai.util.NotificationHelper
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

@HiltWorker
class ScanReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val streakManager: StreakManager
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        if (streakManager.getDaysSinceLastScan() >= 7) {
            NotificationHelper.showScanReminder(
                applicationContext,
                "Check your crops",
                "You haven't scanned in a week. Early disease detection saves crops — check your plants today."
            )
        }
        return Result.success()
    }

    companion object {
        fun enqueue(context: Context) {
            val request = PeriodicWorkRequestBuilder<ScanReminderWorker>(1, TimeUnit.DAYS)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.NOT_REQUIRED).build())
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "scan_reminder",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
