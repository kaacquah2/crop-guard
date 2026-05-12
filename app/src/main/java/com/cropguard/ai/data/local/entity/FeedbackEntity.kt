package com.cropguard.ai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feedback_corrections")
data class FeedbackEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val detectionId: Int,
    val imagePath: String,
    val originalLabel: String,
    val correctedLabel: String,
    val userId: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isUploaded: Boolean = false
)
