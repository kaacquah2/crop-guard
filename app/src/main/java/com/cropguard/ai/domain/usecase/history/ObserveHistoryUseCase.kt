package com.cropguard.ai.domain.usecase.history

import com.cropguard.ai.data.local.preferences.SessionPreferencesDataSource
import com.cropguard.ai.domain.model.DetectionResult
import com.cropguard.ai.domain.repository.DetectionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject

class ObserveHistoryUseCase @Inject constructor(
    private val repository: DetectionRepository,
    private val sessionPrefs: SessionPreferencesDataSource
) {
    enum class Filter { ALL, DISEASED, HEALTHY }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    operator fun invoke(filter: Filter = Filter.ALL): Flow<List<DetectionResult>> {
        return combine(
            sessionPrefs.currentUserId,
            sessionPrefs.fallbackUserId
        ) { current, fallback ->
            current.orEmpty() to fallback.orEmpty()
        }.flatMapLatest { (current, fallback) ->
            when (filter) {
                Filter.DISEASED -> repository.getDiseased(current, fallback)
                Filter.HEALTHY -> repository.getHealthy(current, fallback)
                Filter.ALL -> repository.getAll(current, fallback)
            }
        }
    }
}
