package com.cropguard.ai.domain.usecase.field

import com.cropguard.ai.domain.repository.FieldRepository

class DeleteFieldUseCase(
    private val fieldRepository: FieldRepository
) {
    suspend operator fun invoke(field: Field) {
        fieldRepository.deleteField(field)
    }
}
