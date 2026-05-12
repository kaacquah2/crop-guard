package com.cropguard.ai.data.repository

import com.cropguard.ai.data.local.DetectionDao
import com.cropguard.ai.data.local.DetectionEntity
import com.cropguard.ai.domain.model.DetectionResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DetectionRepositoryImpl @Inject constructor(
    private val dao: DetectionDao
) : com.cropguard.ai.domain.repository.DetectionRepository {
    override suspend fun save(result: DetectionResult): Long {
        val entity = DetectionEntity(
            userId = result.userId,
            imagePath = result.imagePath,
            diseaseLabel = result.diseaseLabel,
            displayName = result.displayName,
            confidence = result.confidence,
            isHealthy = result.isHealthy,
            cropType = result.cropType,
            cause = result.cause,
            treatments = result.treatments.joinToString("||"),
            timestamp = result.timestamp,
            fieldId = result.fieldId
        )
        return dao.insert(entity)
    }

    override fun getByField(fieldId: String): Flow<List<DetectionResult>> =
        dao.getByField(fieldId).map { list -> list.map { it.toDomain() } }

    override fun getAll(userId: String, fallbackId: String): Flow<List<DetectionResult>> =
        dao.getAllDetections(userId, fallbackId).map { list -> list.map { it.toDomain() } }

    override fun getDiseased(userId: String, fallbackId: String): Flow<List<DetectionResult>> =
        dao.getDiseasedDetections(userId, fallbackId).map { list -> list.map { it.toDomain() } }

    override fun getHealthy(userId: String, fallbackId: String): Flow<List<DetectionResult>> =
        dao.getHealthyDetections(userId, fallbackId).map { list -> list.map { it.toDomain() } }

    override fun getRecent(userId: String, fallbackId: String): Flow<List<DetectionResult>> =
        dao.getRecentDetections(userId, fallbackId).map { list -> list.map { it.toDomain() } }

    override fun getDetectionsSince(timestamp: Long, userId: String, fallbackId: String): Flow<List<DetectionResult>> =
        dao.getDetectionsSince(userId, fallbackId, timestamp).map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: Int): DetectionResult? =
        dao.getById(id)?.toDomain()

    override suspend fun getStatsSummary(userId: String, fallbackId: String): Triple<Int, Int, Set<String>> {
        val all = dao.getAllSync(userId, fallbackId)
        val total = all.size
        val healthy = all.count { it.isHealthy }
        val crops = all.map { it.cropType }.toSet()
        return Triple(total, healthy, crops)
    }

    override suspend fun clearAll() = dao.deleteAll()

    private fun DetectionEntity.toDomain() = DetectionResult(
        id = id,
        userId = userId,
        imagePath = imagePath,
        diseaseLabel = diseaseLabel,
        displayName = displayName,
        confidence = confidence,
        isHealthy = isHealthy,
        cropType = cropType,
        cause = cause,
        treatments = if (treatments.isBlank()) emptyList()
                     else treatments.split("||"),
        timestamp = timestamp,
        fieldId = fieldId
    )
}
