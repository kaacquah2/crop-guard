package com.cropguard.ai.data.remote.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.cropguard.ai.domain.repository.FeedbackRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class UploadFeedbackWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val feedbackRepository: FeedbackRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val pendingFeedback = feedbackRepository.getPendingFeedback()
        if (pendingFeedback.isEmpty()) return Result.success()

        var allSuccess = true
        for (feedback in pendingFeedback) {
            try {
                // Simulate Firebase upload
                // val storageRef = FirebaseStorage.getInstance().reference.child("feedback/${feedback.userId}/${feedback.timestamp}.jpg")
                // storageRef.putFile(Uri.fromFile(File(feedback.imagePath))).await()
                
                // val firestore = FirebaseFirestore.getInstance()
                // firestore.collection("feedback").add(feedback.toFirestoreMap()).await()
                
                Log.i("UploadFeedbackWorker", "Uploaded feedback for detection ${feedback.detectionId}")
                feedbackRepository.markAsUploaded(feedback)
            } catch (e: Exception) {
                Log.e("UploadFeedbackWorker", "Failed to upload feedback ${feedback.id}: ${e.message}")
                allSuccess = false
            }
        }

        return if (allSuccess) Result.success() else Result.retry()
    }

    companion object {
        fun enqueue(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.UNMETERED) // WiFi only
                .build()

            val request = OneTimeWorkRequestBuilder<UploadFeedbackWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, WorkRequest.MIN_BACKOFF_MILLIS, java.util.concurrent.TimeUnit.MILLISECONDS)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                "upload_feedback",
                ExistingWorkPolicy.APPEND_OR_REPLACE,
                request
            )
        }
    }
}
