package com.cropguard.ai.presentation.screens.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.data.local.preferences.SessionPreferencesDataSource
import com.cropguard.ai.domain.model.Field
import com.cropguard.ai.domain.usecase.field.ObserveFieldsUseCase
import com.cropguard.ai.domain.usecase.field.AddFieldUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val observeFieldsUseCase: ObserveFieldsUseCase,
    private val addFieldUseCase: AddFieldUseCase,
    private val sessionPrefs: SessionPreferencesDataSource
) : ViewModel() {

    private val userIdFlow = sessionPrefs.currentUserId.combine(sessionPrefs.fallbackUserId) { current, fallback ->
        current ?: fallback ?: "guest"
    }

    val fields: StateFlow<List<Field>> = userIdFlow.flatMapLatest { userId ->
        observeFieldsUseCase(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updatePlantingDate(field: Field, date: Long) {
        viewModelScope.launch {
            addFieldUseCase(field.copy(plantingDate = date))
        }
    }
}
