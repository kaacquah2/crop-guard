package com.cropguard.ai.presentation.screens.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.domain.usecase.settings.GetOnboardingCompletedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val getOnboardingCompletedUseCase: GetOnboardingCompletedUseCase
) : ViewModel() {

    private val _onboardingComplete = MutableStateFlow<Boolean?>(null)
    val onboardingComplete: StateFlow<Boolean?> = _onboardingComplete

    init {
        viewModelScope.launch {
            // Minimum splash duration
            delay(1500)
            
            // Race between preference fetch and 5s timeout
            val result = kotlinx.coroutines.withTimeoutOrNull(3500) {
                getOnboardingCompletedUseCase().first()
            }
            
            // Fallback to false (assuming onboarding/login needed) if timeout occurs
            _onboardingComplete.value = result ?: false
        }
    }
}
