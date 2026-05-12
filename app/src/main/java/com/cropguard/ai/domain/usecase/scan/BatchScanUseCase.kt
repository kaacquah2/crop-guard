package com.cropguard.ai.domain.usecase.scan

import android.graphics.BitmapFactory
import com.cropguard.ai.domain.model.BatchScanResult
import com.cropguard.ai.domain.model.DetectionResult
import com.cropguard.ai.domain.model.ScanSeverity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class BatchScanUseCase @Inject constructor(
    private val analyzeScanUseCase: AnalyzeScanUseCase
) {
    suspend operator fun invoke(imagePaths: List<String>): BatchScanResult = withContext(Dispatchers.Default) {
        val results = mutableListOf<DetectionResult>()
        
        for (path in imagePaths) {
            val bitmap = BitmapFactory.decodeFile(path)
            if (bitmap != null) {
                val result = analyzeScanUseCase(bitmap, path)
                results.add(result)
            }
        }
        
        val totalLeaves = results.size
        val diseasedResults = results.filter { !it.isHealthy }
        val diseasedLeaves = diseasedResults.size
        
        val dominantDisease = if (diseasedResults.isNotEmpty()) {
            diseasedResults.groupBy { it.displayName }
                .maxByOrNull { it.value.size }?.key ?: "Unknown Disease"
        } else {
            "Healthy"
        }
        
        val avgConfidence = if (diseasedResults.isNotEmpty()) {
            diseasedResults.map { it.confidence }.average().toFloat()
        } else {
            results.map { it.confidence }.average().toFloat()
        }
        
        val overallSeverity = if (diseasedLeaves == 0) {
            ScanSeverity.HEALTHY
        } else {
            when {
                avgConfidence >= 0.90f -> ScanSeverity.SEVERE
                avgConfidence >= 0.75f -> ScanSeverity.MODERATE
                avgConfidence >= 0.60f -> ScanSeverity.EARLY
                else -> ScanSeverity.UNCLEAR
            }
        }
        
        val aggregatedSummary = if (diseasedLeaves > 0) {
            "$diseasedLeaves of $totalLeaves leaves show $dominantDisease — ${overallSeverity.replaceFirstChar { it.uppercase() }} infection level."
        } else {
            "All $totalLeaves leaves appear healthy."
        }
        
        BatchScanResult(
            totalLeaves = totalLeaves,
            diseasedLeaves = diseasedLeaves,
            dominantDisease = dominantDisease,
            overallSeverity = overallSeverity,
            results = results,
            aggregatedSummary = aggregatedSummary
        )
    }
}
