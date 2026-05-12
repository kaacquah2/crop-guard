package com.cropguard.ai.presentation.screens.treatmenttracker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.data.local.preferences.SessionPreferencesDataSource
import com.cropguard.ai.domain.model.ScanResult
import com.cropguard.ai.domain.model.ScanSeverity
import com.cropguard.ai.domain.usecase.settings.ObserveOfflineModeUseCase
import com.cropguard.ai.domain.usecase.treatment.ObserveTreatmentCompletionsUseCase
import com.cropguard.ai.domain.usecase.treatment.SetTreatmentCompletedUseCase
import com.cropguard.ai.domain.usecase.connectivity.ObserveNetworkConnectivityUseCase
import com.cropguard.ai.domain.usecase.scan.GetScanHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TreatmentTask(
    val id: Long,
    val title: String,
    val detail: String,
    val priority: String,
    val done: Boolean,
)

data class TreatmentTrackerUiState(
    val tasks: List<TreatmentTask> = emptyList(),
    val isLoading: Boolean = true,
    val isOffline: Boolean = false,
    val errorMessage: String? = null,
)

@HiltViewModel
class TreatmentTrackerViewModel @Inject constructor(
    private val getScanHistoryUseCase: GetScanHistoryUseCase,
    private val observeTreatmentCompletionsUseCase: ObserveTreatmentCompletionsUseCase,
    private val setTreatmentCompletedUseCase: SetTreatmentCompletedUseCase,
    private val sessionPreferencesDataSource: SessionPreferencesDataSource,
    observeNetworkConnectivityUseCase: ObserveNetworkConnectivityUseCase,
    observeOfflineModeUseCase: ObserveOfflineModeUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TreatmentTrackerUiState())
    val uiState: StateFlow<TreatmentTrackerUiState> = _uiState.asStateFlow()

    init {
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
        viewModelScope.launch {
            sessionPreferencesDataSource.currentUserId.flatMapLatest { userId ->
                if (userId.isNullOrBlank()) {
                    flowOf(emptyList<ScanResult>() to emptySet<Long>())
                } else {
                    combine(
                        getScanHistoryUseCase(),
                        observeTreatmentCompletionsUseCase(userId),
                    ) { scans, completed ->
                        scans to completed
                    }
                }
            }.collect { (scans, completed) ->
                _uiState.update {
                    it.copy(
                        tasks = buildTasks(scans, completed),
                        isLoading = false,
                        errorMessage = null,
                    )
                }
            }
        }
    }

    fun toggleTaskDone(taskId: Long) {
        viewModelScope.launch {
            val userId = sessionPreferencesDataSource.currentUserId.first()
            if (userId.isNullOrBlank()) return@launch
            val done = _uiState.value.tasks.find { it.id == taskId }?.done != true
            setTreatmentCompletedUseCase(userId, taskId, done)
        }
    }

    private fun buildTasks(scans: List<ScanResult>, completed: Set<Long>): List<TreatmentTask> {
        return scans
            .filter {
                it.severity.equals(ScanSeverity.DISEASED, ignoreCase = true) ||
                    it.severity.equals(ScanSeverity.WARNING, ignoreCase = true)
            }
            .sortedByDescending { it.timestampMillis }
            .take(12)
            .map { scan ->
                val priority = if (scan.severity.equals(ScanSeverity.DISEASED, ignoreCase = true)) {
                    "High"
                } else {
                    "Medium"
                }
                TreatmentTask(
                    id = scan.id,
                    title = "Treat ${scan.cropType} for ${scan.diseaseName}",
                    detail = "Recheck within 48 hours and rescan after action.",
                    priority = priority,
                    done = completed.contains(scan.id),
                )
            }
    }
}
