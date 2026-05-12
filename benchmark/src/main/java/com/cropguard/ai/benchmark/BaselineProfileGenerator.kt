package com.cropguard.ai.benchmark

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    @Test
    fun generate() = baselineProfileRule.collect(
        packageName = "com.cropguard.ai",
        includeInStartupProfile = true
    ) {
        pressHome()
        startActivityAndWait()

        // Add critical journeys here
        // 1. Navigate to Scanner
        // 2. Navigate to History
        // 3. Navigate to Fields
    }
}
