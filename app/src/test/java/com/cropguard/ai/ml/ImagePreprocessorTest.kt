package com.cropguard.ai.ml

import com.cropguard.ai.core.utils.ModelConfig
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for ImagePreprocessor normalization logic.
 * Ensures that pixel values are correctly mapped to the model's required range.
 */
class ImagePreprocessorTest {

    @Test
    fun normalizeRgbChannelBytes_white_isMax() {
        val (r, g, b) = ImagePreprocessor.normalizeRgbChannelBytes(255, 255, 255)
        assertEquals("Red channel should be max", ModelConfig.NORMALIZE_MAX, r, 1e-5f)
        assertEquals("Green channel should be max", ModelConfig.NORMALIZE_MAX, g, 1e-5f)
        assertEquals("Blue channel should be max", ModelConfig.NORMALIZE_MAX, b, 1e-5f)
    }

    @Test
    fun normalizeRgbChannelBytes_black_isMin() {
        val (r, g, b) = ImagePreprocessor.normalizeRgbChannelBytes(0, 0, 0)
        assertEquals("Red channel should be min", ModelConfig.NORMALIZE_MIN, r, 1e-5f)
        assertEquals("Green channel should be min", ModelConfig.NORMALIZE_MIN, g, 1e-5f)
        assertEquals("Blue channel should be min", ModelConfig.NORMALIZE_MIN, b, 1e-5f)
    }
    
    @Test
    fun normalizeRgbChannelBytes_midGray_isZero() {
        // (128/255) * 2 - 1 is approx 0.0039f
        val (r, g, b) = ImagePreprocessor.normalizeRgbChannelBytes(127, 127, 127)
        val expected = (127f / 255f) * (ModelConfig.NORMALIZE_MAX - ModelConfig.NORMALIZE_MIN) + ModelConfig.NORMALIZE_MIN
        assertEquals("Mid-gray Red mismatch", expected, r, 1e-5f)
        assertEquals("Mid-gray Green mismatch", expected, g, 1e-5f)
        assertEquals("Mid-gray Blue mismatch", expected, b, 1e-5f)
    }

    @Test
    fun normalizeRgbChannelBytes_pureRed() {
        val (r, g, b) = ImagePreprocessor.normalizeRgbChannelBytes(255, 0, 0)
        assertEquals("Red should be max", ModelConfig.NORMALIZE_MAX, r, 1e-5f)
        assertEquals("Green should be min", ModelConfig.NORMALIZE_MIN, g, 1e-5f)
        assertEquals("Blue should be min", ModelConfig.NORMALIZE_MIN, b, 1e-5f)
    }
}
