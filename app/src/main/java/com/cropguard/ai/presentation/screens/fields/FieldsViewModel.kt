package com.cropguard.ai.presentation.screens.fields

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.data.local.preferences.SessionPreferencesDataSource
import com.cropguard.ai.domain.model.Field
import com.cropguard.ai.domain.usecase.field.ObserveFieldsUseCase
import com.cropguard.ai.domain.usecase.field.AddFieldUseCase
import com.cropguard.ai.domain.usecase.field.DeleteFieldUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class FieldsViewModel @Inject constructor(
    private val observeFieldsUseCase: ObserveFieldsUseCase,
    private val addFieldUseCase: AddFieldUseCase,
    private val deleteFieldUseCase: DeleteFieldUseCase,
    private val sessionPrefs: SessionPreferencesDataSource
) : ViewModel() {

    private val userIdFlow = sessionPrefs.currentUserId.combine(sessionPrefs.fallbackUserId) { current, fallback ->
        current ?: fallback ?: "guest"
    }

    val fields: StateFlow<List<Field>> = userIdFlow.flatMapLatest { userId ->
        observeFieldsUseCase(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addField(name: String, cropType: String, size: Double, plantingDate: Long? = null) {
        viewModelScope.launch {
            val userId = userIdFlow.first()
            val field = Field(
                id = UUID.randomUUID().toString(),
                name = name,
                cropType = cropType,
                sizeHectares = size,
                plantingDate = plantingDate,
                userId = userId
            )
            addFieldUseCase(field)
        }
    }

    fun deleteField(field: Field) {
        viewModelScope.launch {
            deleteFieldUseCase(field)
        }
    }
}
