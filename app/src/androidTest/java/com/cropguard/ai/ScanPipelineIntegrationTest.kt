package com.cropguard.ai

import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cropguard.ai.domain.usecase.scan.AnalyzeScanUseCase
import com.cropguard.ai.domain.repository.DetectionRepository
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

/**
 * End-to-end integration test for the scan pipeline.
 * Tests the path from Bitmap input to Room database persistence.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class ScanPipelineIntegrationTest {
    @get:Rule
    var hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var analyzeScanUseCase: AnalyzeScanUseCase

    @Inject
    lateinit var repository: DetectionRepository

    @Before
    fun init() {
        hiltRule.inject()
    }

    @Test
    fun scanPipeline_fromBitmapToRoom_persistsCorrectData() =
        runBlocking {
        // 1. Prepare a test bitmap (e.g., a green square to represent a healthy leaf)
        val bitmap = Bitmap.createBitmap(224, 224, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.GREEN)
        }
        val mockImagePath = "/data/user/0/com.cropguard.ai/cache/test_scan.jpg"

        // 2. Execute the full scan pipeline
        val result = analyzeScanUseCase(bitmap, mockImagePath)

        // 3. Assert the immediate result
        assertNotNull("Result should not be null", result)
        assertTrue("Detection ID should be generated", result.id > 0)
        
        // 4. Verify data persistence in Room
        val savedRecord = repository.getById(result.id)
        assertNotNull("Record should be persisted in Room", savedRecord)
        assertEquals("Image path mismatch", mockImagePath, savedRecord?.imagePath)
        assertEquals("Label mismatch", result.diseaseLabel, savedRecord?.diseaseLabel)
        assertEquals("Confidence mismatch", result.confidence, savedRecord?.confidence ?: 0f, 1e-5f)
        
        // 5. Verify it appears in history list
        val history = repository.getAllDetections()
        assertTrue("History should contain the new scan", history.any { it.id == result.id })
    }
}
