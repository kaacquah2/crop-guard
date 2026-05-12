package com.cropguard.ai.presentation.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.domain.usecase.settings.SetOnboardingCompletedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val setOnboardingCompletedUseCase: SetOnboardingCompletedUseCase,
    private val languageManager: com.cropguard.ai.util.LanguageManager
) : ViewModel() {

    val currentLanguage = kotlinx.coroutines.flow.MutableStateFlow(languageManager.getCurrentLanguage())

    fun setLanguage(language: com.cropguard.ai.util.LanguageManager.Language) {
        languageManager.setLanguage(language)
        currentLanguage.value = language
    }

    fun completeOnboarding(onFinished: () -> Unit) {
        viewModelScope.launch {
            setOnboardingCompletedUseCase(true)
            onFinished()
        }
    }
}
