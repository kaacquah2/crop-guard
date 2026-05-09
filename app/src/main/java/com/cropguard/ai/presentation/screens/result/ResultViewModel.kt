package com.cropguard.ai.presentation.screens.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.domain.model.DetectionResult
import com.cropguard.ai.domain.model.UiState
import com.cropguard.ai.domain.repository.DetectionRepository
import com.cropguard.ai.domain.usecase.community.ExpertConsultationUseCase
import com.cropguard.ai.domain.usecase.review.ShouldPromptReviewUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResultViewModel @Inject constructor(
    private val repository: DetectionRepository,
    private val reminderScheduler: TreatmentReminderScheduler,
    private val expertConsultationUseCase: ExpertConsultationUseCase,
    private val shouldPromptReviewUseCase: ShouldPromptReviewUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<DetectionResult>>(UiState.Loading)
    val uiState: StateFlow<UiState<DetectionResult>> = _uiState

    private val _isRequestingExpert = MutableStateFlow(false)
    val isRequestingExpert: StateFlow<Boolean> = _isRequestingExpert

    private val _expertRequestSent = MutableStateFlow(false)
    val expertRequestSent: StateFlow<Boolean> = _expertRequestSent
    
    private val _shouldShowReviewPrompt = MutableStateFlow(false)
    val shouldShowReviewPrompt: StateFlow<Boolean> = _shouldShowReviewPrompt

    private val _reminderScheduled = MutableStateFlow(false)
    
    init {
        viewModelScope.launch {
            shouldPromptReviewUseCase().collectLatest { shouldShow ->
                _shouldShowReviewPrompt.value = shouldShow
            }
        }
    }
    
    fun onReviewPromptShown() {
        _shouldShowReviewPrompt.value = false
    }
    
    fun requestExpertHelp(message: String) {
        val state = _uiState.value
        if (state is UiState.Success) {
            viewModelScope.launch {
                _isRequestingExpert.value = true
                expertConsultationUseCase(state.data, message)
                _isRequestingExpert.value = false
                _expertRequestSent.value = true
            }
        }
    }

    fun loadResult(id: Int) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val result = repository.getById(id)
            if (result != null) {
                _uiState.value = UiState.Success(result)
                // Schedule treatment reminders for diseased detections
                if (!result.isHealthy && !_reminderScheduled.value) {
                    reminderScheduler.schedule(
                        detectionId = result.id,
                        diseaseName = result.displayName
                    )
                    _reminderScheduled.value = true
                }
            } else {
                _uiState.value = UiState.Error("Result not found")
            }
        }
    }
}
