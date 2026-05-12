package com.cropguard.ai.presentation.screens.analysing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.domain.model.BatchScanResult
import com.cropguard.ai.domain.usecase.scan.BatchScanUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class BatchAnalysingState {
    object Idle : BatchAnalysingState()
    data class Processing(val currentIndex: Int, val total: Int) : BatchAnalysingState()
    data class Success(val result: BatchScanResult) : BatchAnalysingState()
    data class Error(val message: String) : BatchAnalysingState()
}

@HiltViewModel
class BatchAnalysingViewModel @Inject constructor(
    private val batchScanUseCase: BatchScanUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<BatchAnalysingState>(BatchAnalysingState.Idle)
    val state: StateFlow<BatchAnalysingState> = _state

    fun startAnalysis(imagePaths: List<String>) {
        viewModelScope.launch {
            _state.value = BatchAnalysingState.Processing(0, imagePaths.size)
            
            try {
                // We'll simulate individual progress updates if needed, 
                // but the UseCase currently runs them all.
                // To show progress, we could modify the UseCase to take a callback,
                // but for now we'll just run it and add artificial delay per item.
                
                val result = batchScanUseCase(imagePaths)
                
                // Show each item being processed for UI/UX
                for (i in imagePaths.indices) {
                    _state.value = BatchAnalysingState.Processing(i + 1, imagePaths.size)
                    delay(800) 
                }
                
                _state.value = BatchAnalysingState.Success(result)
            } catch (e: Exception) {
                _state.value = BatchAnalysingState.Error(e.message ?: "Batch analysis failed")
            }
        }
    }
}
