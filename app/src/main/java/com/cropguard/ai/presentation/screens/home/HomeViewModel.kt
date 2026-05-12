package com.cropguard.ai.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.domain.model.DetectionResult
import com.cropguard.ai.domain.usecase.scan.GetRecentScansUseCase
import com.cropguard.ai.domain.usecase.stats.GetFarmStatsUseCase
import com.cropguard.ai.domain.usecase.stats.FarmStats
import dagger.hilt.android.lifecycle.HiltViewModel
import com.cropguard.ai.data.weather.OpenMeteoAccraClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.*
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest

data class HomeUiState(
    val dailyTrend: List<com.cropguard.ai.domain.usecase.stats.DailyTrend> = emptyList(),
    val streakCount: Int = 0,
    val isHighRisk: Boolean = false,
    val riskMessage: String = "",
    val fields: List<com.cropguard.ai.domain.model.Field> = emptyList(),
    val recentScans: List<DetectionResult> = emptyList(),
    val stats: FarmStats = FarmStats(0, 0, 0, 1f),
    val weatherSummary: String? = null,
    val isWeatherLoading: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getRecentScansUseCase: GetRecentScansUseCase,
    private val getFarmStatsUseCase: GetFarmStatsUseCase,
    private val weatherClient: OpenMeteoAccraClient,
    private val observeFieldsUseCase: com.cropguard.ai.domain.usecase.field.ObserveFieldsUseCase,
    private val sessionPrefs: com.cropguard.ai.data.local.preferences.SessionPreferencesDataSource,
    private val getDailyTrendUseCase: com.cropguard.ai.domain.usecase.stats.GetDailyTrendUseCase,
    private val streakManager: com.cropguard.ai.domain.usecase.stats.StreakManager
) : ViewModel() {

    private val isHighRisk: Boolean = com.cropguard.ai.util.GhanaSeasonalTip.isHighRisk()
    private val riskMessage: String = com.cropguard.ai.util.GhanaSeasonalTip.getAlertMessage()

    private val userIdFlow = sessionPrefs.currentUserId.combine(sessionPrefs.fallbackUserId) { current, fallback ->
        current ?: fallback ?: "guest"
    }

    private val _weatherSummary = MutableStateFlow<String?>(null)
    private val _isWeatherLoading = MutableStateFlow(false)

    val uiState: StateFlow<HomeUiState> = combine(
        getDailyTrendUseCase(),
        userIdFlow.flatMapLatest { userId -> observeFieldsUseCase(userId) },
        getRecentScansUseCase(),
        getFarmStatsUseCase(),
        _weatherSummary,
        _isWeatherLoading
    ) { dailyTrend, fields, recentScans, stats, weatherSummary, isWeatherLoading ->
        HomeUiState(
            dailyTrend = dailyTrend,
            streakCount = streakManager.getStreak(),
            isHighRisk = isHighRisk,
            riskMessage = riskMessage,
            fields = fields,
            recentScans = recentScans,
            stats = stats,
            weatherSummary = weatherSummary,
            isWeatherLoading = isWeatherLoading
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    init {
        refreshWeather()
    }

    fun refreshWeather() {
        viewModelScope.launch {
            _isWeatherLoading.value = true
            _weatherSummary.value = weatherClient.fetchCurrentSummary()
            _isWeatherLoading.value = false
        }
    }
}
