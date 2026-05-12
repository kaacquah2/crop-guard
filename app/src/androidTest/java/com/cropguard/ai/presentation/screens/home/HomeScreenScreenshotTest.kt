package com.cropguard.ai.presentation.screens.home

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.cropguard.ai.presentation.theme.CropGuardTheme
import com.cropguard.ai.presentation.navigation.NavRoute
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Visual regression tests for the Home Screen.
 * Uses Roborazzi to capture and compare screenshots.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "xxhdpi")
class HomeScreenScreenshotTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun homeScreen_lightMode_matchesGolden() {
        composeTestRule.setContent {
            CropGuardTheme(darkTheme = false) {
                HomeScreenContent(
                    state = HomeUiState.Success(
                        farmName = "Test Farm",
                        healthScore = 0.85f,
                        recentScans = emptyList(),
                    ),
                    onScanClick = {},
                    onViewHistory = {},
                    onViewOutbreakMap = {},
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage("screenshots/home_screen_light.png")
    }

    @Test
    fun homeScreen_darkMode_matchesGolden() {
        composeTestRule.setContent {
            CropGuardTheme(darkTheme = true) {
                HomeScreenContent(
                    state = HomeUiState.Success(
                        farmName = "Test Farm",
                        healthScore = 0.85f,
                        recentScans = emptyList(),
                    ),
                    onScanClick = {},
                    onViewHistory = {},
                    onViewOutbreakMap = {},
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage("screenshots/home_screen_dark.png")
    }
    
    @Test
    @Config(fontScale = 2.0f)
    fun homeScreen_largeFont_matchesGolden() {
        composeTestRule.setContent {
            CropGuardTheme {
                HomeScreenContent(
                    state = HomeUiState.Success(
                        farmName = "Test Farm",
                        healthScore = 0.85f,
                        recentScans = emptyList(),
                    ),
                    onScanClick = {},
                    onViewHistory = {},
                    onViewOutbreakMap = {},
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage("screenshots/home_screen_large_font.png")
    }
}
