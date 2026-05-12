package com.cropguard.ai.ml

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.IntBuffer
import java.nio.channels.FileChannel
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LeafSegmenter @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val tag = "LeafSegmenter"
    private val modelFileName = "cropguard_segmentation.tflite"
    private val inputSize = 256 // Common for segmentation
    private var interpreter: Interpreter? = null

    init {
        try {
            val model = loadModel()
            interpreter = Interpreter(model)
            Log.i(tag, "Segmentation model loaded")
        } catch (e: Exception) {
            Log.e(tag, "Failed to load segmentation model: ${e.message}")
        }
    }

    private fun loadModel(): java.nio.MappedByteBuffer {
        val fileDescriptor = context.assets.openFd(modelFileName)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = fileDescriptor.startOffset
        val declaredLength = fileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    fun segment(bitmap: Bitmap): Bitmap {
        if (interpreter == null) return bitmap

        val scaled = Bitmap.createScaledBitmap(bitmap, inputSize, inputSize, true)
        val input = preprocess(scaled)
        val output = Array(1) { Array(inputSize) { FloatArray(inputSize) } }

        interpreter!!.run(input, output)

        val mask = output[0]
        val segmented = maskBitmap(bitmap, mask)

        scaled.recycle()
        return segmented
    }

    private fun preprocess(bitmap: Bitmap): ByteBuffer {
        val buffer = ByteBuffer.allocateDirect(1 * inputSize * inputSize * 3 * 4)
        buffer.order(ByteOrder.nativeOrder())

        val pixels = IntArray(inputSize * inputSize)
        bitmap.getPixels(pixels, 0, inputSize, 0, 0, inputSize, inputSize)

        for (pixel in pixels) {
            buffer.putFloat(((pixel shr 16) and 0xFF) / 255f)
            buffer.putFloat(((pixel shr 8) and 0xFF) / 255f)
            buffer.putFloat((pixel and 0xFF) / 255f)
        }
        return buffer
    }

    /**
     * Fix #2: Replace O(W×H) Kotlin pixel loop with hardware-accelerated Canvas compositing.
     *
     * Strategy:
     * 1. Create a tiny 256x256 mask bitmap from the float array output (O(N) where N = 65,536).
     * 2. Scale it to the original 4K image dimensions via native graphics.
     * 3. Composite the mask onto the original using Canvas and PorterDuff.Mode.DST_IN.
     *
     * Result: No O(W×H) Kotlin loops, moving the heavy lifting to the GPU/native layer.
     */
    private fun maskBitmap(original: Bitmap, mask: Array<FloatArray>): Bitmap {
        val width = original.width
        val height = original.height

        val maskWidth = mask[0].size
        val maskHeight = mask.size
        
        val alphaPixels = IntArray(maskWidth * maskHeight)
        for (y in 0 until maskHeight) {
            for (x in 0 until maskWidth) {
                val alpha = if (mask[y][x] > 0.5f) 0xFF else 0x00
                // Set alpha channel (Color.BLACK with controlled alpha)
                alphaPixels[y * maskWidth + x] = alpha shl 24
            }
        }
        val maskBitmap = Bitmap.createBitmap(maskWidth, maskHeight, Bitmap.Config.ARGB_8888)
        maskBitmap.setPixels(alphaPixels, 0, maskWidth, 0, 0, maskWidth, maskHeight)

        val scaledMask = Bitmap.createScaledBitmap(maskBitmap, width, height, true)
        val result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(result)
        
        canvas.drawBitmap(original, 0f, 0f, null)
        val paint = android.graphics.Paint().apply {
            xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN)
        }
        canvas.drawBitmap(scaledMask, 0f, 0f, paint)

        maskBitmap.recycle()
        scaledMask.recycle()

        return result
    }

    fun close() {
        interpreter?.close()
        interpreter = null
    }
}
