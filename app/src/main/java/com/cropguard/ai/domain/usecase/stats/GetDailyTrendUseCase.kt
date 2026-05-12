package com.cropguard.ai.domain.usecase.stats

import com.cropguard.ai.domain.repository.DetectionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.*
import javax.inject.Inject

data class DailyTrend(
    val date: Long,
    val healthyCount: Int,
    val diseasedCount: Int
)

class GetDailyTrendUseCase @Inject constructor(
    private val repository: DetectionRepository
) {
    operator fun invoke(): Flow<List<DailyTrend>> {
        val sevenDaysAgo = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -7)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.timeInMillis

        return repository.getDetectionsSince(sevenDaysAgo).map { detections ->
            detections.groupBy {
                val cal = Calendar.getInstance().apply {
                    timeInMillis = it.timestamp
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                cal.timeInMillis
            }.map { (date, list) ->
                DailyTrend(
                    date = date,
                    healthyCount = list.count { it.isHealthy },
                    diseasedCount = list.count { !it.isHealthy }
                )
            }.sortedBy { it.date }
        }
    }
}
