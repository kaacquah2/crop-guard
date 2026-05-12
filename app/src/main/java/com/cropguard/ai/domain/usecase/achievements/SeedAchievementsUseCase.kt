package com.cropguard.ai.domain.usecase.achievements

import com.cropguard.ai.domain.repository.AchievementRepository

class SeedAchievementsUseCase(
    private val achievementRepository: AchievementRepository
) {
    suspend operator fun invoke() {
        achievementRepository.seedIfEmpty()
    }
}
