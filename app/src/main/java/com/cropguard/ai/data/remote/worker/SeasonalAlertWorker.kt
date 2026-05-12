package com.cropguard.ai.data.remote.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.cropguard.ai.util.GhanaSeasonalTip
import com.cropguard.ai.util.NotificationHelper
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

@HiltWorker
class SeasonalAlertWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        if (GhanaSeasonalTip.isHighRisk()) {
            NotificationHelper.showRiskAlert(
                applicationContext,
                "Disease Risk Alert",
                GhanaSeasonalTip.getAlertMessage()
            )
        }
        return Result.success()
    }

    companion object {
        fun enqueue(context: Context) {
            val request = PeriodicWorkRequestBuilder<SeasonalAlertWorker>(7, TimeUnit.DAYS)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.NOT_REQUIRED).build())
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "seasonal_alerts",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
