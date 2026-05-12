package com.cropguard.ai.presentation.screens.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.domain.model.BatchScanResult
import com.cropguard.ai.domain.model.DetectionResult
import com.cropguard.ai.domain.model.ScanSeverity
import com.cropguard.ai.domain.usecase.history.GetDetectionsByIdsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BatchResultViewModel @Inject constructor(
    private val getDetectionsByIdsUseCase: GetDetectionsByIdsUseCase
) : ViewModel() {

    private val _batchResult = MutableStateFlow<BatchScanResult?>(null)
    val batchResult: StateFlow<BatchScanResult?> = _batchResult

    fun loadResults(ids: List<Int>) {
        viewModelScope.launch {
            val results = getDetectionsByIdsUseCase(ids)
            if (results.isNotEmpty()) {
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
                
                _batchResult.value = BatchScanResult(
                    totalLeaves = totalLeaves,
                    diseasedLeaves = diseasedLeaves,
                    dominantDisease = dominantDisease,
                    overallSeverity = overallSeverity,
                    results = results,
                    aggregatedSummary = aggregatedSummary
                )
            }
        }
    }
}
