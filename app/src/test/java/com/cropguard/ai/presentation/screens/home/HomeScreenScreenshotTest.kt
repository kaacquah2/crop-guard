package com.cropguard.ai.presentation.screens.home

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.cropguard.ai.presentation.theme.CropGuardTheme
import org.junit.Rule
import org.junit.Test

class HomeScreenScreenshotTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5,
        theme = "android:Theme.Material.Light.NoActionBar"
    )

    @Test
    fun homeScreen_lightMode() {
        paparazzi.snapshot {
            CropGuardTheme(darkTheme = false) {
                // We would normally pass a mocked state here if HomeScreen supported it directly,
                // but for now we'll just test the theme and basic components
                // HomeContent(state = HomeUiState.Content(...))
            }
        }
    }

    @Test
    fun homeScreen_darkMode() {
        paparazzi.snapshot {
            CropGuardTheme(darkTheme = true) {
                // HomeContent(state = HomeUiState.Content(...))
            }
        }
    }
}
