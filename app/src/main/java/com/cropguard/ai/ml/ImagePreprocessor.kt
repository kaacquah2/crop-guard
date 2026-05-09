package com.cropguard.ai.ml

import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import com.cropguard.ai.core.utils.ModelConfig
import java.nio.ByteBuffer
import java.nio.ByteOrder

object ImagePreprocessor {
    private const val PIXEL_SIZE = 3
    private const val BYTES_PER_FLOAT = 4

    /**
     * Preprocesses a bitmap for TFLite inference.
     * Optionally rotates the bitmap based on EXIF data if [imagePath] is provided.
     */
    fun preprocess(bitmap: Bitmap, imagePath: String? = null): ByteBuffer {
        var processedBitmap = bitmap
        
        // Handle rotation if path is provided
        imagePath?.let {
            try {
                val exif = ExifInterface(it)
                val orientation = exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
                val rotation = when (orientation) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
                if (rotation != 0f) {
                    val matrix = Matrix().apply { postRotate(rotation) }
                    processedBitmap = Bitmap.createBitmap(
                        bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val scaled = Bitmap.createScaledBitmap(processedBitmap, ModelConfig.INPUT_SIZE, ModelConfig.INPUT_SIZE, true)
        val buffer = ByteBuffer.allocateDirect(
            1 * ModelConfig.INPUT_SIZE * ModelConfig.INPUT_SIZE * PIXEL_SIZE * BYTES_PER_FLOAT
        ).apply { order(ByteOrder.nativeOrder()) }

        val pixels = IntArray(ModelConfig.INPUT_SIZE * ModelConfig.INPUT_SIZE)
        scaled.getPixels(pixels, 0, ModelConfig.INPUT_SIZE, 0, 0, ModelConfig.INPUT_SIZE, ModelConfig.INPUT_SIZE)

        for (pixel in pixels) {
            val r = (pixel shr 16) and 0xFF
            val g = (pixel shr 8) and 0xFF
            val b = pixel and 0xFF
            
            val (rn, gn, bn) = normalizeRgbChannelBytes(r, g, b)
            buffer.putFloat(rn)
            buffer.putFloat(gn)
            buffer.putFloat(bn)
        }

        if (scaled != bitmap && scaled != processedBitmap) scaled.recycle()
        if (processedBitmap != bitmap) processedBitmap.recycle()
        
        return buffer
    }

    /**
     * Pure normalization for JVM tests (no [Bitmap]).
     */
    fun normalizeRgbChannelBytes(r: Int, g: Int, b: Int): Triple<Float, Float, Float> {
        val min = ModelConfig.NORMALIZE_MIN
        val span = ModelConfig.NORMALIZE_MAX - ModelConfig.NORMALIZE_MIN
        val rf = (r and 0xFF) / 255f
        val gf = (g and 0xFF) / 255f
        val bf = (b and 0xFF) / 255f
        return Triple(
            rf * span + min,
            gf * span + min,
            bf * span + min,
        )
    }
}
