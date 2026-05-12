package com.cropguard.ai.domain.usecase.feedback

import com.cropguard.ai.data.local.entity.FeedbackEntity
import com.cropguard.ai.domain.model.DetectionResult
import com.cropguard.ai.domain.repository.FeedbackRepository
import javax.inject.Inject

class SubmitFeedbackUseCase @Inject constructor(
    private val repository: FeedbackRepository,
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: android.content.Context
) {
    suspend operator fun invoke(result: DetectionResult, correctedLabel: String) {
        val feedback = FeedbackEntity(
            detectionId = result.id,
            imagePath = result.imagePath,
            originalLabel = result.diseaseLabel,
            correctedLabel = correctedLabel,
            userId = result.userId
        )
        repository.saveFeedback(feedback)
        com.cropguard.ai.data.remote.worker.UploadFeedbackWorker.enqueue(context)
    }
}
