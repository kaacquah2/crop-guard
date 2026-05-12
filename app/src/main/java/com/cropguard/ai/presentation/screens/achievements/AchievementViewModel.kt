package com.cropguard.ai.presentation.screens.achievements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.domain.model.Achievement
import com.cropguard.ai.domain.usecase.achievements.ObserveAchievementsUseCase
import com.cropguard.ai.domain.usecase.achievements.SeedAchievementsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AchievementViewModel @Inject constructor(
    private val observeAchievementsUseCase: ObserveAchievementsUseCase,
    private val seedAchievementsUseCase: SeedAchievementsUseCase
) : ViewModel() {

    val achievements: StateFlow<List<Achievement>> =
        observeAchievementsUseCase()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            seedAchievementsUseCase()
        }
    }
}
