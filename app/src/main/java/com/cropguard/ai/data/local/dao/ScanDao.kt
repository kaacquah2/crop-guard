package com.cropguard.ai.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.cropguard.ai.data.local.entity.ScanEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data access object for crop scan entities.
 * Simplified for single-user offline operation.
 */
@Dao
interface ScanDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScan(scan: ScanEntity): Long

    @Update
    suspend fun updateScan(scan: ScanEntity)

    @Delete
    suspend fun deleteScan(scan: ScanEntity)

    @Query("SELECT * FROM scans ORDER BY timestampMillis DESC")
    fun getAllScans(): Flow<List<ScanEntity>>

    @Query("SELECT * FROM scans WHERE id = :id LIMIT 1")
    fun getScanById(id: Long): Flow<ScanEntity?>

    @Query("SELECT * FROM scans WHERE isHealthy = :isHealthy ORDER BY timestampMillis DESC")
    fun getScansByHealthStatus(isHealthy: Boolean): Flow<List<ScanEntity>>

    @Query("SELECT COUNT(*) FROM scans")
    fun observeScanCount(): Flow<Int>

    @Query("SELECT * FROM scans WHERE isSynced = 0 AND syncPermanentlyFailed = 0")
    suspend fun getPendingScans(): List<ScanEntity>

    @Query("UPDATE scans SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: Long)

    @Query("UPDATE scans SET syncPermanentlyFailed = 1 WHERE id = :id")
    suspend fun markAsPermanentlyFailed(id: Long)

    @Query("DELETE FROM scans")
    suspend fun deleteAll()
}

