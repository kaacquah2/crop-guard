package com.cropguard.ai.domain.usecase.settings

import com.cropguard.ai.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveHighQualityScansUseCase(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): Flow<Boolean> = settingsRepository.observeHighQualityScans()
}
