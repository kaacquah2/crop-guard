package com.cropguard.ai.presentation.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.domain.model.User
import com.cropguard.ai.domain.model.UserStats
import com.cropguard.ai.domain.usecase.settings.ObserveOfflineModeUseCase
import com.cropguard.ai.domain.usecase.settings.ObserveHighQualityScansUseCase
import com.cropguard.ai.domain.usecase.settings.SetOfflineModeUseCase
import com.cropguard.ai.domain.usecase.settings.SetHighQualityScansUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val user: User? = null,
    val stats: UserStats = UserStats(0, 0, 0, 0),
    val alertsEnabled: Boolean = true,
    val offlineMode: Boolean = false,
    val highQualityScans: Boolean = true,
    val isOffline: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val getUserStatsUseCase: GetUserStatsUseCase,
    private val observeSettingsUseCase: ObserveSettingsUseCase,
    private val observeOfflineModeUseCase: ObserveOfflineModeUseCase,
    private val observeHighQualityScansUseCase: ObserveHighQualityScansUseCase,
    private val setOfflineModeUseCase: SetOfflineModeUseCase,
    private val setHighQualityScansUseCase: SetHighQualityScansUseCase,
    private val updateNotificationSettingsUseCase: UpdateNotificationSettingsUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val observeNetworkConnectivityUseCase: ObserveNetworkConnectivityUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState

    init {
        viewModelScope.launch {
            combine(
                getUserProfileUseCase(),
                getUserStatsUseCase()
            ) { user, stats -> Pair(user, stats) }.collect { (user, stats) ->
                _uiState.update { it.copy(user = user, stats = stats) }
            }
        }
        viewModelScope.launch {
            observeSettingsUseCase().collect { settings ->
                _uiState.update { it.copy(alertsEnabled = settings.notificationsEnabled) }
            }
        }
        viewModelScope.launch {
            observeOfflineModeUseCase().collect { enabled ->
                _uiState.update { it.copy(offlineMode = enabled) }
            }
        }
        viewModelScope.launch {
            observeHighQualityScansUseCase().collect { enabled ->
                _uiState.update { it.copy(highQualityScans = enabled) }
            }
        }
        viewModelScope.launch {
            combine(
                observeNetworkConnectivityUseCase(),
                observeOfflineModeUseCase()
            ) { isOnline, offlinePref ->
                !isOnline || offlinePref
            }.collect { offline ->
                _uiState.update { it.copy(isOffline = offline) }
            }
        }
    }

    fun onAlertsToggled(enabled: Boolean) {
        viewModelScope.launch {
            updateNotificationSettingsUseCase(enabled)
            _uiState.update { it.copy(alertsEnabled = enabled) }
        }
    }

    fun onOfflineModeToggled(enabled: Boolean) {
        viewModelScope.launch {
            setOfflineModeUseCase(enabled)
            _uiState.update { it.copy(offlineMode = enabled) }
        }
    }

    fun onHighQualityToggled(enabled: Boolean) {
        viewModelScope.launch {
            setHighQualityScansUseCase(enabled)
            _uiState.update { it.copy(highQualityScans = enabled) }
        }
    }

    fun onSignOut(onDone: () -> Unit) {
        viewModelScope.launch {
            logoutUseCase()
            onDone()
        }
    }
}
