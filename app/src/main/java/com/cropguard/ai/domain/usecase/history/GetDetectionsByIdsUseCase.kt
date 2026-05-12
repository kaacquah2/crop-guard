package com.cropguard.ai.domain.usecase.history

import com.cropguard.ai.domain.model.DetectionResult
import com.cropguard.ai.domain.repository.DetectionRepository

class GetDetectionsByIdsUseCase(
    private val detectionRepository: DetectionRepository
) {
    suspend operator fun invoke(ids: List<Int>): List<DetectionResult> {
        return ids.mapNotNull { detectionRepository.getById(it) }
    }
}
