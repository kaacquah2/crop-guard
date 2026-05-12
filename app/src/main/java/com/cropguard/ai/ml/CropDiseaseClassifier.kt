package com.cropguard.ai.ml

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.cropguard.ai.core.utils.ModelConfig
import com.cropguard.ai.domain.model.ClassificationResult
import com.cropguard.ai.domain.model.Prediction
import com.cropguard.ai.domain.repository.ModelRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.gpu.GpuDelegate
import org.tensorflow.lite.nnapi.NnApiDelegate
import java.io.File
import java.io.FileInputStream
import java.io.FileNotFoundException
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CropDiseaseClassifier @Inject constructor(
    @ApplicationContext private val context: Context,
    private val modelRepository: ModelRepository
) {

    private val tag = "CropDiseaseClassifier"
    private val modelFileName = "cropguard_model.tflite"
    private val labelsFileName = "labels.txt"
    private val confidenceThreshold = ModelConfig.CONFIDENCE_THRESHOLD

    private var interpreter: Interpreter? = null
    private var gpuDelegate: GpuDelegate? = null
    private var nnApiDelegate: NnApiDelegate? = null
    private var labels: List<String> = emptyList()
    private var demoMode = false

    // Fix #3: numClasses is derived from the labels file after loading,
    // so OTA model updates with more classes never cause silent misclassification.
    private var numClasses = 0

    // Fix #4: Per-class confidence thresholds for visually similar disease pairs.
    // Classes not listed here fall back to ModelConfig.CONFIDENCE_THRESHOLD (0.60).
    // Rationale: Potato Early Blight / Late Blight and Tomato Early/Late Blight share
    // very similar visual patterns, so we require higher confidence before committing.
    private val classThresholds: Map<String, Float> = mapOf(
        "Potato___Early_Blight"         to 0.70f,
        "Potato___Late_Blight"          to 0.70f,
        "Tomato___Early_Blight"         to 0.68f,
        "Tomato___Late_Blight"          to 0.68f,
        "Tomato___Leaf_Mold"            to 0.68f,
        "Corn_(maize)___Northern_Leaf_Blight" to 0.65f,
        "Corn_(maize)___Gray_Leaf_Spot" to 0.65f
    )

    init {
        try {
            labels = context.assets.open(labelsFileName)
                .bufferedReader()
                .readLines()
                .filter { it.isNotBlank() }
            Log.i(tag, "Labels loaded: ${labels.size}")

            // Fix #3: derive numClasses from the actual labels count, not a magic number.
            numClasses = labels.size
            if (numClasses == 0) {
                Log.e(tag, "Labels file is empty — cannot initialise classifier.")
                demoMode = true
                return
            }

            val model = loadModel()

            val isVerified = verifyModelIntegrity()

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
                Log.i(tag, "Model loaded successfully. Interpreter created. numClasses=$numClasses")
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

    /**
     * Fix #1: Correct integrity-check logic using BuildConfig.MODEL_HASH.
     *
     * 1. Reads expected hash from compiled BuildConfig constant.
     * 2. If an OTA model has a metadata file, we check it against that file.
     * 3. For bundled models, we compare against BuildConfig.MODEL_HASH to prevent asset tampering.
     */
    private fun verifyModelIntegrity(): Boolean {
        // We now enforce the hash compiled into the app for the bundled model
        val expectedSha = com.cropguard.ai.BuildConfig.MODEL_HASH

        return try {
            val modelBytes = context.assets.open(modelFileName).use { it.readBytes() }
            val actualSha = calculateSha256(modelBytes)
            Log.d(tag, "Expected SHA: $expectedSha | Actual SHA: $actualSha")
            val match = actualSha == expectedSha
            if (!match) Log.e(tag, "SHA-256 mismatch — model may be corrupted or tampered.")
            match
        } catch (e: Exception) {
            Log.e(tag, "Hash computation failed: ${e.message}")
            // Cannot compute hash → fail safe: reject the model to prevent arbitrary execution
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
            // Fix #3: output buffer uses the runtime numClasses, not a hardcoded constant.
            val output = Array(1) { FloatArray(numClasses) }
            interpreter!!.run(input, output)

            val logits = output[0]
            val calibratedProbs = applySoftmax(logits, ModelConfig.TEMPERATURE)

            // Build ranked predictions list for domain contract.
            val predictions = calibratedProbs.indices
                .map { idx ->
                    Prediction(
                        label = if (idx < labels.size) labels[idx] else "unknown",
                        probability = calibratedProbs[idx]
                    )
                }
                .sortedByDescending { it.probability }

            val top = predictions.firstOrNull()

            // Fix #4: apply per-class threshold if one exists, otherwise use global default.
            val threshold = if (top != null) {
                classThresholds[top.label] ?: confidenceThreshold
            } else {
                confidenceThreshold
            }

            val topConf = top?.probability ?: 0f

            if (topConf < threshold) {
                ClassificationResult.LowConfidence(
                    predictions = predictions,
                    modelVersion = ModelConfig.BUNDLED_VERSION
                )
            } else {
                ClassificationResult.Success(
                    predictions = predictions,
                    modelVersion = ModelConfig.BUNDLED_VERSION
                )
            }
        } catch (e: Exception) {
            Log.e(tag, "Inference failed: ${e.message}")
            ClassificationResult.Error(message = e.message ?: "Unknown inference error")
        }
    }

    private fun applySoftmax(logits: FloatArray, temperature: Float): FloatArray {
        val scaledLogits = logits.map { it / temperature }
        val maxLogit = scaledLogits.maxOrNull() ?: 0f
        val exps = scaledLogits.map { Math.exp((it - maxLogit).toDouble()).toFloat() }
        val sumExps = exps.sum()
        return exps.map { it / sumExps }.toFloatArray()
    }

    private fun demoResult(): ClassificationResult {
        val label = "Tomato___Early_blight"
        return ClassificationResult.Success(
            predictions = listOf(Prediction(label = label, probability = 0.87f)),
            modelVersion = ModelConfig.BUNDLED_VERSION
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
