package com.cropguard.ai.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DetectionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: DetectionEntity): Long

    @Query("SELECT * FROM detections WHERE userId = :userId OR userId = :fallbackId ORDER BY timestamp DESC")
    fun getAllDetections(userId: String, fallbackId: String): Flow<List<DetectionEntity>>

    @Query("SELECT * FROM detections WHERE userId = :userId OR userId = :fallbackId")
    suspend fun getAllSync(userId: String, fallbackId: String): List<DetectionEntity>

    @Query("SELECT * FROM detections WHERE (userId = :userId OR userId = :fallbackId) AND isHealthy = 0 ORDER BY timestamp DESC")
    fun getDiseasedDetections(userId: String, fallbackId: String): Flow<List<DetectionEntity>>

    @Query("SELECT * FROM detections WHERE (userId = :userId OR userId = :fallbackId) AND isHealthy = 1 ORDER BY timestamp DESC")
    fun getHealthyDetections(userId: String, fallbackId: String): Flow<List<DetectionEntity>>

    @Query("SELECT * FROM detections WHERE userId = :userId OR userId = :fallbackId ORDER BY timestamp DESC LIMIT 3")
    fun getRecentDetections(userId: String, fallbackId: String): Flow<List<DetectionEntity>>

    @Query("SELECT * FROM detections WHERE id = :id")
    suspend fun getById(id: Int): DetectionEntity?

    @Query("DELETE FROM detections WHERE userId = :userId")
    suspend fun deleteByUserId(userId: String)

    @Query("DELETE FROM detections")
    suspend fun deleteAll()

    @Query("SELECT * FROM detections WHERE (userId = :userId OR userId = :fallbackId) AND timestamp >= :sinceTimestamp ORDER BY timestamp DESC")
    fun getDetectionsSince(userId: String, fallbackId: String, sinceTimestamp: Long): Flow<List<DetectionEntity>>

    @Query("SELECT COUNT(*) FROM detections WHERE userId = :userId OR userId = :fallbackId")
    fun getCount(userId: String, fallbackId: String): Flow<Int>

    @Query("SELECT * FROM detections WHERE fieldId = :fieldId ORDER BY timestamp DESC")
    fun getByField(fieldId: String): Flow<List<DetectionEntity>>
}
