package com.cropguard.ai.domain.usecase.scan

import android.graphics.Bitmap
import com.cropguard.ai.data.local.preferences.SessionPreferencesDataSource
import com.cropguard.ai.ml.CropDiseaseClassifier
import com.cropguard.ai.domain.model.DetectionResult
import com.cropguard.ai.domain.model.ScanSeverity
import com.cropguard.ai.domain.repository.DetectionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Encapsulates the logic for analyzing a scan:
 * 1. Perform ML inference.
 * 2. Save the result to local database.
 * 3. Return the result.
 */
class AnalyzeScanUseCase @Inject constructor(
    private val classifier: CropDiseaseClassifier,
    private val segmenter: LeafSegmenter,
    private val repository: DetectionRepository,
    private val sessionPrefs: SessionPreferencesDataSource
) {
    suspend operator fun invoke(bitmap: Bitmap, imagePath: String): DetectionResult = withContext(Dispatchers.Default) {
        // Step 1: Segment leaf from background
        val segmentedBitmap = segmenter.segment(bitmap)
        
        // Step 2: Classify segmented leaf
        val classification = classifier.classify(segmentedBitmap, imagePath)
        
        val currentUserId = sessionPrefs.currentUserId.first()
        val fallbackUserId = sessionPrefs.fallbackUserId.first()
        val userId = currentUserId ?: fallbackUserId ?: "guest"
        
        // Recycle the bitmaps as soon as inference is done to free up memory
        if (!bitmap.isRecycled) {
            bitmap.recycle()
        }
        if (segmentedBitmap != bitmap && !segmentedBitmap.isRecycled) {
            segmentedBitmap.recycle()
        }
        
        val severity = if (classification.isHealthy) {
            ScanSeverity.HEALTHY
        } else {
            when {
                classification.confidence >= 0.90f -> ScanSeverity.SEVERE
                classification.confidence >= 0.75f -> ScanSeverity.MODERATE
                classification.confidence >= 0.60f -> ScanSeverity.EARLY
                else -> ScanSeverity.UNCLEAR
            }
        }

        val result = DetectionResult(
            userId = userId,
            imagePath = imagePath,
            diseaseLabel = classification.label,
            displayName = classification.diseaseInfo.displayName.ifBlank { classification.label },
            confidence = classification.confidence,
            severity = severity,
            isHealthy = classification.isHealthy,
            cropType = classification.diseaseInfo.cropType,
            cause = classification.diseaseInfo.cause,
            treatments = classification.diseaseInfo.treatments,
            timestamp = System.currentTimeMillis()
        )
        
        val id = repository.save(result)
        result.copy(id = id.toInt())
    }
}
