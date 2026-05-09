package com.cropguard.ai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing a crop disease scan stored locally.
 * Simplified to match the CropGuard Guide requirements.
 */
@Entity(tableName = "scans")
data class ScanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val cropType: String,
    val diseaseName: String,
    val severity: String,
    val confidence: Double,
    val timestampMillis: Long,
    val imagePath: String,
    val isHealthy: Boolean,
    val modelVersion: String = "bundled-1.0",
    val isSynced: Boolean = false,
    val syncPermanentlyFailed: Boolean = false
)
