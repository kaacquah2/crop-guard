package com.cropguard.ai.domain.usecase.scan

import com.cropguard.ai.data.local.preferences.SessionPreferencesDataSource
import com.cropguard.ai.domain.model.DetectionResult
import com.cropguard.ai.domain.repository.DetectionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject

/**
 * Use case to observe the most recent scan results.
 * This encapsulates the logic for retrieving scans based on the current user session.
 */
class GetRecentScansUseCase @Inject constructor(
    private val repository: DetectionRepository,
    private val sessionPrefs: SessionPreferencesDataSource
) {
    /**
     * Returns a flow of the most recent detection results for the current user.
     */
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<List<DetectionResult>> {
        return combine(
            sessionPrefs.currentUserId,
            sessionPrefs.fallbackUserId
        ) { current, fallback ->
            current.orEmpty().ifBlank { "current_user" } to fallback.orEmpty().ifBlank { "anonymous" }
        }.flatMapLatest { (current, fallback) ->
            repository.getRecent(current, fallback)
        }
    }
}
