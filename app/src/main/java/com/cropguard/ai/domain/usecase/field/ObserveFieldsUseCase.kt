package com.cropguard.ai.domain.usecase.field

import com.cropguard.ai.domain.model.Field
import com.cropguard.ai.domain.repository.FieldRepository
import kotlinx.coroutines.flow.Flow

class ObserveFieldsUseCase(
    private val fieldRepository: FieldRepository
) {
    operator fun invoke(userId: String): Flow<List<Field>> = fieldRepository.getFields(userId)
}
