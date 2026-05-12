package com.cropguard.ai.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "detections",
    indices = [
        Index(value = ["timestamp"]),
        Index(value = ["userId"])
    ]
)
data class DetectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val imagePath: String,
    val diseaseLabel: String,
    val displayName: String,
    val confidence: Float,
    val isHealthy: Boolean,
    val cropType: String,
    val cause: String,
    val treatments: String, // JSON array stored as string
    val timestamp: Long = System.currentTimeMillis(),
    val fieldId: String? = null
)
