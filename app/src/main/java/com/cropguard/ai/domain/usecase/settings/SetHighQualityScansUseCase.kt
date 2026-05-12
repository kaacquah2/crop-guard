package com.cropguard.ai.domain.usecase.settings

import com.cropguard.ai.domain.repository.SettingsRepository

class SetHighQualityScansUseCase(
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(enabled: Boolean) {
        settingsRepository.setHighQualityScans(enabled)
    }
}
