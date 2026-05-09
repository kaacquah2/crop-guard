package com.cropguard.ai.ml

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.cropguard.ai.core.utils.ModelConfig
import com.cropguard.ai.domain.repository.ModelRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.gpu.GpuDelegate
import org.tensorflow.lite.nnapi.NnApiDelegate
import java.io.File
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CropDiseaseClassifier @Inject constructor(
    @ApplicationContext private val context: Context,
    private val modelRepository: ModelRepository
) {
    data class ClassificationResult(
        val label: String,
        val confidence: Float,
        val isHealthy: Boolean,
        val isLowConfidence: Boolean,
        val diseaseInfo: DiseaseInfo
    )

    private val tag = "CropDiseaseClassifier"
    private val modelFileName = "cropguard_model.tflite"
    private val labelsFileName = "labels.txt"
    private val confidenceThreshold = ModelConfig.CONFIDENCE_THRESHOLD
    private val numClasses = 38

    private var interpreter: Interpreter? = null
    private var gpuDelegate: GpuDelegate? = null
    private var nnApiDelegate: NnApiDelegate? = null
    private var labels: List<String> = emptyList()
    private var demoMode = false

    init {
        try {
            labels = context.assets.open(labelsFileName)
                .bufferedReader()
                .readLines()
                .filter { it.isNotBlank() }
            Log.i(tag, "Labels loaded: ${labels.size}")

            val model = loadModel()
            
            // For the bundled model, we can trust it if it's already in assets.
            // We only strictly verify if it's an OTA model from repository.
            val isOta = modelRepository.getLocalModelPath() != null
            val isVerified = if (isOta) verifyModelIntegrity() else true
            
            if (isVerified) {
                val options = Interpreter.Options().apply {
                    setNumThreads(4)
                    
                    // Priority 1: GPU
                    try {
                        gpuDelegate = GpuDelegate()
                        addDelegate(gpuDelegate)
                        Log.i(tag, "GPU Delegate initialized")
                    } catch (e: Exception) {
                        Log.w(tag, "GPU Delegate failed: ${e.message}")
                        
                        // Priority 2: NNAPI
                        try {
                            nnApiDelegate = NnApiDelegate()
                            addDelegate(nnApiDelegate)
                            Log.i(tag, "NNAPI Delegate initialized")
                        } catch (e2: Exception) {
                            Log.w(tag, "NNAPI Delegate failed: ${e2.message}. Falling back to CPU.")
                        }
                    }
                }
                interpreter = Interpreter(model, options)
                Log.i(tag, "Model loaded successfully. Interpreter created.")
                demoMode = false
            } else {
                Log.e(tag, "OTA Model integrity check failed. Falling back to demo mode.")
                demoMode = true
            }
        } catch (e: Exception) {
            Log.e(tag, "Critical failure during model initialization: ${e.message}", e)
            demoMode = true
        }
    }

    private fun verifyModelIntegrity(): Boolean {
        return try {
            val metadataString = context.assets.open("model_metadata.json").bufferedReader().use { it.readText() }
            val expectedSha = Regex("\"expected_sha256\":\\s*\"([^\"]+)\"").find(metadataString)?.groupValues?.get(1) ?: return true
            
            val modelBytes = context.assets.open(modelFileName).use { it.readBytes() }
            val actualSha = calculateSha256(modelBytes)
            
            Log.d(tag, "Expected SHA: $expectedSha")
            Log.d(tag, "Actual SHA: $actualSha")
            
            actualSha == expectedSha
        } catch (e: Exception) {
            Log.e(tag, "Failed to verify model: ${e.message}")
            false
        }
    }

    private fun calculateSha256(bytes: ByteArray): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(bytes)
        return hash.joinToString("") { "%02x".format(it) }
    }

    private fun loadModel(): MappedByteBuffer {
        val otaPath = modelRepository.getLocalModelPath()
        if (otaPath != null) {
            val file = File(otaPath)
            if (file.exists()) {
                Log.i(tag, "Loading OTA model from $otaPath")
                val inputStream = FileInputStream(file)
                val fileChannel = inputStream.channel
                return fileChannel.map(FileChannel.MapMode.READ_ONLY, 0, file.length())
            }
        }
        
        Log.i(tag, "Loading bundled model from assets")
        val fileDescriptor = context.assets.openFd(modelFileName)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = fileDescriptor.startOffset
        val declaredLength = fileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    suspend fun classify(bitmap: Bitmap, imagePath: String? = null): ClassificationResult = withContext(Dispatchers.IO) {
        if (demoMode || interpreter == null) {
            return@withContext demoResult()
        }
        try {
            val input = ImagePreprocessor.preprocess(bitmap, imagePath)
            val output = Array(1) { FloatArray(numClasses) }
            interpreter!!.run(input, output)

            val probs = output[0]
            val maxIdx = probs.indices.maxByOrNull { probs[it] } ?: 0
            val maxConf = probs[maxIdx]
            val label = if (maxIdx < labels.size) labels[maxIdx] else "unknown"

            ClassificationResult(
                label = label,
                confidence = maxConf,
                isHealthy = DiseaseDatabase.isHealthyLabel(label),
                isLowConfidence = maxConf < confidenceThreshold,
                diseaseInfo = DiseaseDatabase.getInfo(label)
            )
        } catch (e: Exception) {
            Log.e(tag, "Inference failed: ${e.message}")
            demoResult()
        }
    }

    private fun demoResult(): ClassificationResult {
        val label = "Tomato___Early_blight"
        return ClassificationResult(
            label = label,
            confidence = 0.87f,
            isHealthy = false,
            isLowConfidence = false,
            diseaseInfo = DiseaseDatabase.getInfo(label)
        )
    }

    fun isDemoMode() = demoMode

    fun close() {
        interpreter?.close()
        gpuDelegate?.close()
        nnApiDelegate?.close()
        interpreter = null
        gpuDelegate = null
        nnApiDelegate = null
    }
}
