package com.cropguard.ai.presentation.screens.analysing

import android.graphics.BitmapFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.domain.model.DetectionResult
import com.cropguard.ai.domain.usecase.history.GetStatsSummaryUseCase
import com.cropguard.ai.domain.usecase.achievements.CheckAndUnlockAchievementUseCase
import com.cropguard.ai.domain.usecase.scan.AnalyzeScanUseCase
import com.cropguard.ai.core.utils.ModelConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AnalysingState {
    object Idle : AnalysingState()
    object Processing : AnalysingState()
    data class Success(val detectionId: Int, val isLowConfidence: Boolean, val confidence: Float, val imagePath: String) : AnalysingState()
    data class Error(val message: String) : AnalysingState()
}

@HiltViewModel
class AnalysingViewModel @Inject constructor(
    private val analyzeScanUseCase: AnalyzeScanUseCase,
    private val getStatsSummaryUseCase: GetStatsSummaryUseCase,
    private val checkAndUnlockAchievementUseCase: CheckAndUnlockAchievementUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<AnalysingState>(AnalysingState.Idle)
    val state: StateFlow<AnalysingState> = _state

    fun analyseImage(imagePath: String) {
        viewModelScope.launch {
            _state.value = AnalysingState.Processing
            
            // Artificial delay to show the nice loading screen
            delay(2000)

            try {
                val bitmap = BitmapFactory.decodeFile(imagePath) ?: throw Exception("Failed to decode image")
                val result = analyzeScanUseCase(bitmap, imagePath)
                
                // Achievement check (logic preserved for now)
                val (total, healthy, crops) = getStatsSummaryUseCase()
                checkAndUnlockAchievementUseCase(total, healthy, total - healthy, crops)

                _state.value = AnalysingState.Success(
                    result.id, 
                    result.confidence < ModelConfig.CONFIDENCE_THRESHOLD,
                    result.confidence, 
                    imagePath
                )
            } catch (e: Exception) {
                _state.value = AnalysingState.Error(e.message ?: "Analysis failed")
            }
        }
    }
}
