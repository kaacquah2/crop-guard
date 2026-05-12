package com.cropguard.ai.core.utils

object ModelConfig {
    const val INPUT_SIZE = 224
    const val NORMALIZE_MIN = -1f
    const val NORMALIZE_MAX = 1f
    const val MODEL_FILE_NAME = "cropguard_model.tflite"
    const val CONFIDENCE_THRESHOLD = 0.60f
    const val TEMPERATURE = 2.0f
    /** Version tag embedded in [ClassificationResult.Success.modelVersion] for the bundled asset model. */
    const val BUNDLED_VERSION = "bundled-1.0"
}
