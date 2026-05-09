package com.cropguard.ai

import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cropguard.ai.domain.repository.AuthRepository
import com.cropguard.ai.domain.repository.DetectionRepository
import com.cropguard.ai.domain.usecase.scan.AnalyzeScanUseCase
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

/**
 * Verifies that user data (scans) is preserved when migrating from
 * an anonymous account to a linked email/password account.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class AuthMigrationTest {

    @get:Rule
    var hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var authRepository: AuthRepository

    @Inject
    lateinit var detectionRepository: DetectionRepository

    @Inject
    lateinit var analyzeScanUseCase: AnalyzeScanUseCase

    @Before
    fun init() {
        hiltRule.inject()
    }

    @Test
    fun anonymousToLinkedMigration_preservesScanHistory() = runBlocking {
        // 1. Sign in anonymously
        authRepository.signInAnonymously()
        
        // 2. Perform some guest scans
        val bitmap = Bitmap.createBitmap(224, 224, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.GREEN)
        }
        analyzeScanUseCase(bitmap, "/cache/guest_scan_1.jpg")
        analyzeScanUseCase(bitmap, "/cache/guest_scan_2.jpg")
        
        val initialHistoryCount = detectionRepository.getAllDetections().size
        assertEquals("Should have 2 guest scans", 2, initialHistoryCount)
        
        // 3. Link to a permanent account
        // Note: In real test, this would use a mock firebase auth or test credentials
        val testEmail = "migrated_farmer_${System.currentTimeMillis()}@example.com"
        authRepository.linkAnonymousAccount(testEmail, "SecurePassword123!")
        
        // 4. Verify history is still there
        val postMigrationHistory = detectionRepository.getAllDetections()
        assertEquals(
            "Scan history must be preserved after account linking",
            initialHistoryCount,
            postMigrationHistory.size
        )
        
        // 5. Verify records can be retrieved
        assertTrue("Scans should still be accessible", postMigrationHistory.all { it.id > 0 })
    }
}
