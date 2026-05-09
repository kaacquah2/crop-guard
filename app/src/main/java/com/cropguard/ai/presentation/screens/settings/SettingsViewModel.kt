package com.cropguard.ai.presentation.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.data.repository.PreferencesRepository
import com.cropguard.ai.domain.usecase.history.ClearHistoryUseCase
import com.cropguard.ai.domain.usecase.model.UpdateModelUseCase
import com.cropguard.ai.util.LanguageManager
import dagger.hilt.android.lifecycle.HiltViewModel
import com.cropguard.ai.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val clearHistoryUseCase: ClearHistoryUseCase,
    private val updateModelUseCase: UpdateModelUseCase,
    private val languageManager: LanguageManager,
    private val authRepository: AuthRepository
) : ViewModel() {

    val largeTextMode: StateFlow<Boolean> =
        preferencesRepository.largeTextMode.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val showConfidence: StateFlow<Boolean> =
        preferencesRepository.showConfidence.stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val currentLanguage = MutableStateFlow(languageManager.getCurrentLanguage())

    fun setLargeTextMode(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setLargeTextMode(enabled) }
    }

    fun setShowConfidence(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setShowConfidence(enabled) }
    }

    fun setLanguage(language: LanguageManager.Language) {
        languageManager.setLanguage(language)
        currentLanguage.value = language
    }

    fun clearHistory() {
        viewModelScope.launch { clearHistoryUseCase() }
    }

    fun checkForModelUpdates() {
        viewModelScope.launch {
            updateModelUseCase().collect {
                // In a real app, we would update UI state with download progress
            }
        }
    }

    private val _deleteError = MutableStateFlow<String?>(null)
    val deleteError: StateFlow<String?> = _deleteError

    fun deleteAccount(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                authRepository.deleteAccount()
                onSuccess()
            } catch (e: Exception) {
                _deleteError.value = e.message ?: "Failed to delete account"
            }
        }
    }
}
