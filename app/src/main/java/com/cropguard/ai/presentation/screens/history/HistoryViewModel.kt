package com.cropguard.ai.presentation.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.domain.model.DetectionResult
import com.cropguard.ai.domain.usecase.history.ObserveHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val observeHistoryUseCase: ObserveHistoryUseCase
) : ViewModel() {

    private val _detections = MutableStateFlow<List<DetectionResult>>(emptyList())
    val detections: StateFlow<List<DetectionResult>> = _detections

    private val _selectedTab = MutableStateFlow(0) // 0: All, 1: Diseased, 2: Healthy
    val selectedTab: StateFlow<Int> = _selectedTab

    init {
        loadDetections()
    }

    fun setTab(index: Int) {
        _selectedTab.value = index
        loadDetections()
    }

    private fun loadDetections() {
        viewModelScope.launch {
            val filter = when (_selectedTab.value) {
                1 -> ObserveHistoryUseCase.Filter.DISEASED
                2 -> ObserveHistoryUseCase.Filter.HEALTHY
                else -> ObserveHistoryUseCase.Filter.ALL
            }
            observeHistoryUseCase(filter).collectLatest {
                _detections.value = it
            }
        }
    }
}
