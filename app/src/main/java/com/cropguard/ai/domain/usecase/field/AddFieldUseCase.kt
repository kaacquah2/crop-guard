package com.cropguard.ai.domain.usecase.field

import com.cropguard.ai.domain.model.Field
import com.cropguard.ai.domain.repository.FieldRepository

class AddFieldUseCase(
    private val fieldRepository: FieldRepository
) {
    suspend operator fun invoke(field: Field) {
        fieldRepository.saveField(field)
    }
}
