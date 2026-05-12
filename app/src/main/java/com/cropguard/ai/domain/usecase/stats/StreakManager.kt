package com.cropguard.ai.domain.usecase.stats

import android.content.SharedPreferences
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StreakManager @Inject constructor(
    private val prefs: SharedPreferences
) {
    companion object {
        private const val KEY_STREAK_COUNT = "streak_count"
        private const val KEY_LAST_SCAN_DATE = "last_scan_date"
    }

    fun getStreak(): Int = prefs.getInt(KEY_STREAK_COUNT, 0)

    fun recordScan() {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val lastScan = prefs.getLong(KEY_LAST_SCAN_DATE, 0)
        
        if (lastScan == 0L) {
            prefs.edit().putInt(KEY_STREAK_COUNT, 1).putLong(KEY_LAST_SCAN_DATE, today).apply()
            return
        }

        val diff = today - lastScan
        val oneDay = 24 * 60 * 60 * 1000L

        when {
            diff == oneDay -> {
                val currentStreak = getStreak()
                prefs.edit().putInt(KEY_STREAK_COUNT, currentStreak + 1).putLong(KEY_LAST_SCAN_DATE, today).apply()
            }
            diff > oneDay -> {
                prefs.edit().putInt(KEY_STREAK_COUNT, 1).putLong(KEY_LAST_SCAN_DATE, today).apply()
            }
            // Same day, do nothing
        }
    }

    fun getDaysSinceLastScan(): Int {
        val lastScan = prefs.getLong(KEY_LAST_SCAN_DATE, 0)
        if (lastScan == 0L) return 99 // Never scanned
        val today = System.currentTimeMillis()
        return ((today - lastScan) / (24 * 60 * 60 * 1000L)).toInt()
    }
}
