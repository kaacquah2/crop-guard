package com.cropguard.ai.util

import java.text.SimpleDateFormat
import java.util.*

/**
 * Static seasonal guidance for smallholder contexts in Ghana (not a forecast).
 */
object GhanaSeasonalTip {

    fun forNow(): String {
        val month = Calendar.getInstance().get(Calendar.MONTH) + 1
        return when (month) {
            11, 12, 1, 2 -> "Main dry season: irrigate consistently and watch maize/tomato for spider mites."
            3, 4, 5 -> "Transition toward rains: fungal leaf spots often increase—scan early on cassava and yam."
            6, 7, 8, 9, 10 -> "Peak rainy season: high humidity raises blight risk on tomato and maize; scan often."
            else -> "Scan leaves in good light after rain or irrigation."
        }
    }

    fun isHighRisk(): Boolean {
        val month = Calendar.getInstance().get(Calendar.MONTH) + 1
        return month in 6..10
    }

    fun getAlertMessage(): String {
        val monthStr = SimpleDateFormat("MMMM", Locale.getDefault()).format(Date())
        return "It's $monthStr — peak late blight season for tomatoes. Scan your plants before the next rain."
    }
}
