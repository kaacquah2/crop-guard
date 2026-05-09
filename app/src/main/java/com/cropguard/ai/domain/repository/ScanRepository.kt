package com.cropguard.ai.domain.repository

import com.cropguard.ai.domain.model.ClassificationResult
import com.cropguard.ai.domain.model.ScanResult
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for scan classification and local persistence.
 */
interface ScanRepository {

    /**
     * Runs the ML model on encoded image bytes (e.g. JPEG). Decoding and tensor prep are
     * implemented in the data layer.
     */
    suspend fun classify(imageBytes: ByteArray): ClassificationResult

    /**
     * Persists a scan result locally and returns its identifier.
     */
    suspend fun saveScanResult(result: ScanResult): Long

    /**
     * Observes all scan results, ordered by timestamp.
     */
    fun observeScanHistory(): Flow<List<ScanResult>>

    /**
     * Observes a single scan result by identifier.
     */
    fun observeScanById(id: Long): Flow<ScanResult?>

    /**
     * Deletes the provided scan result.
     */
    suspend fun deleteScan(result: ScanResult)

    /**
     * Synchronizes all pending scans with the backend.
     */
    suspend fun syncPendingScans()

    /**
     * Marks a specific scan as permanently failed to prevent further retries.
     */
    suspend fun markAsPermanentlyFailed(id: Long)
}

