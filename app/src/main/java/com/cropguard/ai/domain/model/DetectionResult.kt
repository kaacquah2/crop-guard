package com.cropguard.ai.domain.model

data class DetectionResult(
    val id: Int = 0,
    val userId: String = "",
    val imagePath: String,
    val diseaseLabel: String,
    val displayName: String,
    val confidence: Float,
    val severity: String = ScanSeverity.UNCLEAR,
    val isHealthy: Boolean,
    val cropType: String,
    val cause: String,
    val treatments: List<String>,
    val timestamp: Long
)
