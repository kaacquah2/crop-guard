package com.cropguard.ai.domain.usecase.history

import com.cropguard.ai.domain.model.DetectionResult
import com.cropguard.ai.domain.repository.DetectionRepository
import javax.inject.Inject

/**
 * Retrieves a single [DetectionResult] by its local database id.
 *
 * This use case is the single entry-point for the Result screen to load
 * a stored detection, keeping the ViewModel decoupled from the repository layer.
 */
class GetDetectionByIdUseCase @Inject constructor(
    private val repository: DetectionRepository
) {
    suspend operator fun invoke(id: Int): DetectionResult? = repository.getById(id)
}
