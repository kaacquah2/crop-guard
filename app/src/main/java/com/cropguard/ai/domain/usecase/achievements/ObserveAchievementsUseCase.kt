package com.cropguard.ai.domain.usecase.achievements

import com.cropguard.ai.domain.model.Achievement
import com.cropguard.ai.domain.repository.AchievementRepository
import kotlinx.coroutines.flow.Flow

class ObserveAchievementsUseCase(
    private val achievementRepository: AchievementRepository
) {
    operator fun invoke(): Flow<List<Achievement>> {
        return achievementRepository.getAllAchievements()
    }
}
