package com.cropguard.ai.domain.usecase.history

import com.cropguard.ai.domain.repository.DetectionRepository

class GetStatsSummaryUseCase(
    private val detectionRepository: DetectionRepository
) {
    suspend operator fun invoke(): Triple<Int, Int, Int> {
        return detectionRepository.getStatsSummary()
    }
}
