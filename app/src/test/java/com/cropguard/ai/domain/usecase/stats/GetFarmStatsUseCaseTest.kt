package com.cropguard.ai.domain.usecase.stats

import com.cropguard.ai.domain.model.DetectionResult
import com.cropguard.ai.domain.repository.DetectionRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Date

/**
 * Unit tests for GetFarmStatsUseCase.
 * Verifies that the rolling window calculation correctly filters and averages scan data.
 */
class GetFarmStatsUseCaseTest {

    private val repository = mockk<DetectionRepository>()
    private val useCase = GetFarmStatsUseCase(repository)

    @Test
    fun invoke_withAllScansInWindow_calculatesCorrectScore() = runBlocking {
        val now = System.currentTimeMillis()
        val detections = listOf(
            createMockDetection(id = 1, isHealthy = true, timestamp = now - 1000),
            createMockDetection(id = 2, isHealthy = true, timestamp = now - 5000),
            createMockDetection(id = 3, isHealthy = false, timestamp = now - 10000)
        )
        
        every { repository.getDetectionsSince(any()) } returns flowOf(detections)
        
        val stats = useCase().first()
        
        assertEquals(3, stats.totalScans)
        assertEquals(2, stats.healthyScans)
        assertEquals(1, stats.diseasedScans)
        assertEquals(2f / 3f, stats.healthScore, 1e-5f)
    }

    @Test
    fun invoke_withEmptyDatabase_returnsPerfectScore() = runBlocking {
        every { repository.getDetectionsSince(any()) } returns flowOf(emptyList())
        
        val stats = useCase().first()
        
        assertEquals(0, stats.totalScans)
        assertEquals(1.0f, stats.healthScore, 1e-5f)
    }

    @Test
    fun invoke_boundaryCheck_filtersCorrectScans() = runBlocking {
        val now = System.currentTimeMillis()
        val thirtyDaysAgo = now - (30 * 24 * 60 * 60 * 1000L)
        
        // UseCase should request scans since thirtyDaysAgo
        // We verify that the repository is called with the correct timestamp
        every { repository.getDetectionsSince(match { it >= thirtyDaysAgo - 1000 && it <= thirtyDaysAgo + 1000 }) } returns flowOf(emptyList())
        
        useCase().first()
    }

    private fun createMockDetection(id: Int, isHealthy: Boolean, timestamp: Long): DetectionResult {
        return DetectionResult(
            id = id,
            diseaseLabel = if (isHealthy) "healthy" else "disease",
            confidence = 0.9f,
            isHealthy = isHealthy,
            timestamp = timestamp,
            imagePath = "",
            cropType = "Corn",
            displayName = "Corn",
            isLowConfidence = false
        )
    }
}
