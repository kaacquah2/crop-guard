package com.cropguard.ai.domain.repository

import com.cropguard.ai.domain.model.DetectionResult
import kotlinx.coroutines.flow.Flow

interface DetectionRepository {
    suspend fun save(result: DetectionResult): Long
    fun getAll(userId: String = "current_user", fallbackId: String = "anonymous"): Flow<List<DetectionResult>>
    fun getDiseased(userId: String = "current_user", fallbackId: String = "anonymous"): Flow<List<DetectionResult>>
    fun getHealthy(userId: String = "current_user", fallbackId: String = "anonymous"): Flow<List<DetectionResult>>
    fun getRecent(userId: String = "current_user", fallbackId: String = "anonymous"): Flow<List<DetectionResult>>
    fun getDetectionsSince(timestamp: Long, userId: String = "current_user", fallbackId: String = "anonymous"): Flow<List<DetectionResult>>
    suspend fun getById(id: Int): DetectionResult?
    fun getByField(fieldId: String): Flow<List<DetectionResult>>
    suspend fun getStatsSummary(userId: String = "current_user", fallbackId: String = "anonymous"): Triple<Int, Int, Set<String>>
    suspend fun clearAll()
}
