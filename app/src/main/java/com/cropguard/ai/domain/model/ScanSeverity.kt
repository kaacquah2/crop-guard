package com.cropguard.ai.domain.model

/**
 * Stored on [ScanResult.severity] and aligned with UI badges.
 */
object ScanSeverity {
    const val HEALTHY = "healthy"
    const val DISEASED = "diseased"
    const val WARNING = "warning"
    /** Model top score below confidence threshold — result is uncertain / not actionable as a firm diagnosis. */
    const val UNCLEAR = "unclear"
    
    const val EARLY = "early"
    const val MODERATE = "moderate"
    const val SEVERE = "severe"
}
