package com.cropguard.ai.domain.usecase.achievements

import com.cropguard.ai.domain.repository.AchievementRepository

class CheckAndUnlockAchievementUseCase(
    private val achievementRepository: AchievementRepository
) {
    suspend operator fun invoke(totalScans: Int, healthyScans: Int, diseasedScans: Int, uniqueCrops: Int) {
        achievementRepository.checkAndUnlock(totalScans, healthyScans, diseasedScans, uniqueCrops)
    }
}
