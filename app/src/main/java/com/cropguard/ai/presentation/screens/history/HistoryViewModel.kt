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
    private val observeHistoryUseCase: com.cropguard.ai.domain.usecase.history.ObserveHistoryUseCase,
    private val observeFieldsUseCase: com.cropguard.ai.domain.usecase.field.ObserveFieldsUseCase,
    private val sessionPrefs: com.cropguard.ai.data.local.preferences.SessionPreferencesDataSource
) : ViewModel() {

    private val _detections = MutableStateFlow<List<DetectionResult>>(emptyList())
    val detections: StateFlow<List<DetectionResult>> = _detections

    private val _selectedTab = MutableStateFlow(0) // 0: All, 1: Diseased, 2: Healthy
    val selectedTab: StateFlow<Int> = _selectedTab

    private val _selectedIds = MutableStateFlow<Set<Int>>(emptySet())
    val selectedIds: StateFlow<Set<Int>> = _selectedIds

    private val _isSelectionMode = MutableStateFlow(false)
    val isSelectionMode: StateFlow<Boolean> = _isSelectionMode

    private val _selectedFieldId = MutableStateFlow<String?>(null)
    val selectedFieldId: StateFlow<String?> = _selectedFieldId

    val fields = sessionPrefs.currentUserId.combine(sessionPrefs.fallbackUserId) { current, fallback ->
        current ?: fallback ?: "guest"
    }.flatMapLatest { userId ->
        observeFieldsUseCase(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadDetections()
    }

    fun toggleSelectionMode() {
        _isSelectionMode.value = !_isSelectionMode.value
        if (!_isSelectionMode.value) _selectedIds.value = emptySet()
    }

    fun toggleSelection(id: Int) {
        val current = _selectedIds.value.toMutableSet()
        if (current.contains(id)) {
            current.remove(id)
        } else if (current.size < 2) {
            current.add(id)
        }
        _selectedIds.value = current
    }

    fun setTab(index: Int) {
        _selectedTab.value = index
        loadDetections()
    }

    fun setFieldFilter(fieldId: String?) {
        _selectedFieldId.value = fieldId
        loadDetections()
    }

    private fun loadDetections() {
        viewModelScope.launch {
            val filter = when (_selectedTab.value) {
                1 -> com.cropguard.ai.domain.usecase.history.ObserveHistoryUseCase.Filter.DISEASED
                2 -> com.cropguard.ai.domain.usecase.history.ObserveHistoryUseCase.Filter.HEALTHY
                else -> com.cropguard.ai.domain.usecase.history.ObserveHistoryUseCase.Filter.ALL
            }
            observeHistoryUseCase(filter).collectLatest { list ->
                _detections.value = if (_selectedFieldId.value != null) {
                    list.filter { it.fieldId == _selectedFieldId.value }
                } else {
                    list
                }
            }
        }
    }
}
