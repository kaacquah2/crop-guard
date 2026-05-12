package com.cropguard.ai.presentation.screens.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.domain.model.DetectionResult
import com.cropguard.ai.domain.model.UiState
import com.cropguard.ai.domain.usecase.community.ExpertConsultationUseCase
import com.cropguard.ai.domain.usecase.feedback.SubmitFeedbackUseCase
import com.cropguard.ai.domain.usecase.history.GetDetectionByIdUseCase
import com.cropguard.ai.domain.usecase.review.ShouldPromptReviewUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResultViewModel @Inject constructor(
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: android.content.Context,
    // Fix #2: Use case owns the lookup — ViewModel is no longer coupled to DetectionRepository directly.
    private val getDetectionByIdUseCase: GetDetectionByIdUseCase,
    private val reminderScheduler: TreatmentReminderScheduler,
    private val expertConsultationUseCase: ExpertConsultationUseCase,
    private val shouldPromptReviewUseCase: ShouldPromptReviewUseCase,
    private val languageManager: com.cropguard.ai.util.LanguageManager,
    private val ttsManager: com.cropguard.ai.util.TtsManager,
    private val submitFeedbackUseCase: SubmitFeedbackUseCase
) : ViewModel() {

    private val _feedbackSent = MutableStateFlow(false)
    val feedbackSent: StateFlow<Boolean> = _feedbackSent

    fun submitFeedback(result: DetectionResult, correctedLabel: String) {
        viewModelScope.launch {
            submitFeedbackUseCase(result, correctedLabel)
            _feedbackSent.value = true
        }
    }

    /**
     * Speaks the scan result aloud in the user's current language via TTS.
     * Exposed as a plain function so the composable calls it through a lambda — the
     * composable never holds a reference to the ViewModel instance.
     */
    fun speakResult(result: DetectionResult) {
        val currentLanguage = languageManager.getCurrentLanguage()
        val textToSpeak = if (result.isHealthy) {
            context.getString(R.string.result_tts_healthy)
        } else {
            context.getString(
                R.string.result_tts_diseased,
                result.displayName,
                (result.confidence * 100).toInt()
            )
        }
        ttsManager.speak(textToSpeak, currentLanguage.code)
    }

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

    /**
     * Fix #2: requestExpertHelp already delegates to [ExpertConsultationUseCase] —
     * the ViewModel never talks to any repository directly for this action.
     */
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

    /**
     * Fix #2: Uses [GetDetectionByIdUseCase] instead of calling the repository directly.
     */
    fun loadResult(id: Int) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val result = getDetectionByIdUseCase(id)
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
