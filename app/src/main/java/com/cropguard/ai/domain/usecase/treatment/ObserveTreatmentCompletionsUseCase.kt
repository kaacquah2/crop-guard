package com.cropguard.ai.domain.usecase.treatment

import com.cropguard.ai.domain.repository.TreatmentCompletionRepository
import kotlinx.coroutines.flow.Flow

class ObserveTreatmentCompletionsUseCase(
    private val treatmentCompletionRepository: TreatmentCompletionRepository
) {
    operator fun invoke(userId: String): Flow<Set<Long>> {
        return treatmentCompletionRepository.observeCompletedScanIds(userId)
    }
}
