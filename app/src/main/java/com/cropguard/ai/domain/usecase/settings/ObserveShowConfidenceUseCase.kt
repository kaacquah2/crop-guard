package com.cropguard.ai.domain.usecase.settings

import com.cropguard.ai.data.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow

class ObserveShowConfidenceUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    operator fun invoke(): Flow<Boolean> = preferencesRepository.showConfidence
}
