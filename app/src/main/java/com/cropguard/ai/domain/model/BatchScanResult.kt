package com.cropguard.ai.domain.model

data class BatchScanResult(
    val totalLeaves: Int,
    val diseasedLeaves: Int,
    val dominantDisease: String,
    val overallSeverity: String,
    val results: List<DetectionResult>,
    val aggregatedSummary: String
)
