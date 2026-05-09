package com.cropguard.ai.data.image

import android.graphics.Bitmap

/**
 * Downsamples captures before JPEG encode / quality analysis when high-quality mode is off.
 * Model-specific resize lives in [com.cropguard.ai.ml.ImagePreprocessor].
 */
object ScanBitmapPipeline {

    private const val LOW_QUALITY_MAX_SIDE = 1024

    fun prepareForClassifierPipeline(bitmap: Bitmap, highQualityEnabled: Boolean): Bitmap {
        if (highQualityEnabled) {
            return bitmap
        }
        val longestSide = maxOf(bitmap.width, bitmap.height)
        if (longestSide <= LOW_QUALITY_MAX_SIDE) {
            return bitmap
        }
        val scale = LOW_QUALITY_MAX_SIDE.toFloat() / longestSide.toFloat()
        val targetWidth = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val targetHeight = (bitmap.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
    }
}
