package com.cropguard.ai.domain.usecase.settings

import com.cropguard.ai.data.repository.PreferencesRepository

class SetShowConfidenceUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    suspend operator fun invoke(enabled: Boolean) {
        preferencesRepository.setShowConfidence(enabled)
    }
}
