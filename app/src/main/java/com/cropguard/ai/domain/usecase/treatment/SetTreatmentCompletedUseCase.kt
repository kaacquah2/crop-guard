package com.cropguard.ai.domain.usecase.treatment

import com.cropguard.ai.domain.repository.TreatmentCompletionRepository

class SetTreatmentCompletedUseCase(
    private val treatmentCompletionRepository: TreatmentCompletionRepository
) {
    suspend operator fun invoke(userId: String, scanId: Long, completed: Boolean) {
        treatmentCompletionRepository.setCompleted(userId, scanId, completed)
    }
}
