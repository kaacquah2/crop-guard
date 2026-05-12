package com.cropguard.ai.presentation.screens.outbreakmap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.domain.model.ScanResult
import com.cropguard.ai.domain.usecase.settings.ObserveOfflineModeUseCase
import com.cropguard.ai.domain.usecase.connectivity.ObserveNetworkConnectivityUseCase
import com.cropguard.ai.domain.usecase.scan.GetScanHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OutbreakHotspot(
    val title: String,
    val affectedCount: Int,
    val riskLevel: String,
    val locationHint: String,
    val avgLat: Double? = null,
    val avgLon: Double? = null,
)

data class OutbreakMapUiState(
    val hotspots: List<OutbreakHotspot> = emptyList(),
    val selectedRegion: String? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isOffline: Boolean = false,
)

@HiltViewModel
class OutbreakMapViewModel @Inject constructor(
    private val getScanHistoryUseCase: GetScanHistoryUseCase,
    private val observeNetworkConnectivityUseCase: ObserveNetworkConnectivityUseCase,
    private val observeOfflineModeUseCase: ObserveOfflineModeUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(OutbreakMapUiState())
    val uiState: StateFlow<OutbreakMapUiState> = _uiState.asStateFlow()

    fun onRegionSelected(region: String) {
        _uiState.update { it.copy(selectedRegion = if (it.selectedRegion == region) null else region) }
    }

    init {
        viewModelScope.launch {
            try {
                getScanHistoryUseCase().collect { scans ->
                    _uiState.update {
                        it.copy(
                            hotspots = buildHotspots(scans),
                            isLoading = false,
                            errorMessage = null,
                        )
                    }
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Unable to load outbreak hotspots.",
                    )
                }
            }
        }
        viewModelScope.launch {
            combine(
                observeNetworkConnectivityUseCase(),
                observeOfflineModeUseCase(),
            ) { isOnline, offlinePref ->
                !isOnline || offlinePref
            }.collect { offline ->
                _uiState.update { it.copy(isOffline = offline) }
            }
        }
    }

    private fun buildHotspots(scans: List<ScanResult>): List<OutbreakHotspot> {
        return scans
            .filter { it.severity.equals("diseased", true) || it.severity.equals("warning", true) }
            .groupBy { "${it.cropType}: ${it.diseaseName}" }
            .entries
            .sortedByDescending { it.value.size }
            .take(8)
            .map { (key, grouped) ->
                val risk = when {
                    grouped.size >= 5 -> "High"
                    grouped.size >= 3 -> "Medium"
                    else -> "Low"
                }
                val withGeo = grouped.count { it.latitude != null && it.longitude != null }
                val locationHint = if (withGeo > 0) {
                    "$withGeo geotagged reports"
                } else {
                    "No geotag available"
                }
                val avgLat = grouped.filter { it.latitude != null }.mapNotNull { it.latitude }.average().takeIf { !it.isNaN() }
                val avgLon = grouped.filter { it.longitude != null }.mapNotNull { it.longitude }.average().takeIf { !it.isNaN() }

                OutbreakHotspot(
                    title = key,
                    affectedCount = grouped.size,
                    riskLevel = risk,
                    locationHint = locationHint,
                    avgLat = avgLat,
                    avgLon = avgLon,
                )
            }
    }
}
