package com.cropguard.ai.domain.usecase.meta

import com.cropguard.ai.domain.model.Tip
import com.cropguard.ai.domain.repository.MetaRepository
import java.util.Calendar
import javax.inject.Inject

/**
 * Fetches crop care tips from the backend.
 */
class GetTipsUseCase @Inject constructor(
    private val metaRepository: MetaRepository
) {
    suspend operator fun invoke(): List<Tip> = metaRepository.getTips()

    companion object {
        /**
         * Calculates a daily index based on the current day of the year.
         * This ensures all users see the same tip on the same day.
         */
        fun getDailyTipIndex(tipsCount: Int): Int {
            if (tipsCount <= 0) return 0
            val calendar = Calendar.getInstance()
            val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
            return dayOfYear % tipsCount
        }
    }
}
