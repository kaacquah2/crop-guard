package com.cropguard.ai.presentation.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.domain.model.DetectionResult
import com.cropguard.ai.domain.usecase.history.GetDetectionByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ComparisonViewModel @Inject constructor(
    private val getDetectionByIdUseCase: GetDetectionByIdUseCase
) : ViewModel() {

    private val _scan1 = MutableStateFlow<DetectionResult?>(null)
    val scan1: StateFlow<DetectionResult?> = _scan1

    private val _scan2 = MutableStateFlow<DetectionResult?>(null)
    val scan2: StateFlow<DetectionResult?> = _scan2

    fun loadScans(id1: Int, id2: Int) {
        viewModelScope.launch {
            _scan1.value = getDetectionByIdUseCase(id1)
            _scan2.value = getDetectionByIdUseCase(id2)
        }
    }
}
