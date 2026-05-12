package com.cropguard.ai.presentation.screens.scanner

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.domain.usecase.scan.AnalyzeScanUseCase
import com.cropguard.ai.domain.usecase.scan.SaveScanImageUseCase
import com.cropguard.ai.ml.CropDiseaseClassifier
import com.cropguard.ai.util.ImageQualityAnalyzer
import com.cropguard.ai.util.ScanPreviewQuality
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class ScannerViewModel @Inject constructor(
    private val classifier: CropDiseaseClassifier,
    private val analyzeScanUseCase: AnalyzeScanUseCase,
    private val saveScanImageUseCase: SaveScanImageUseCase
) : ViewModel() {

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        android.util.Log.e("ScannerViewModel", "Unhandled exception: ${throwable.message}", throwable)
    }

    // ----- Live inference & Quality -----
    private val _liveInference = MutableStateFlow<LiveInference?>(null)
    val liveInference: StateFlow<LiveInference?> = _liveInference.asStateFlow()

    private val _qualityState = MutableStateFlow<ScanPreviewQuality?>(null)
    val qualityState: StateFlow<ScanPreviewQuality?> = _qualityState.asStateFlow()

    // Use a shared flow with debounce so we don't saturate the classifier
    private val _frameQueue = MutableSharedFlow<Bitmap>(extraBufferCapacity = 1)

    init {
        viewModelScope.launch(Dispatchers.Default + exceptionHandler) {
            _frameQueue
                .debounce(650L) // analyze at most every 650 ms to save battery
                .filterNotNull()
                .collect { bitmap ->
                    runCatching {
                        // 1. Analyze quality first
                        val quality = ImageQualityAnalyzer.previewScanQuality(bitmap)
                        _qualityState.value = quality

                        // 2. Perform inference
                        val result = classifier.classify(bitmap)
                        _liveInference.value = LiveInference(
                            label = result.diseaseInfo.displayName.ifBlank { result.label },
                            confidence = result.confidence,
                            isHealthy = result.isHealthy
                        )
                    }
                }
        }
    }

    /**
     * Called from the CameraX ImageAnalysis callback with each camera frame.
     * Frames are dropped automatically if the classifier is busy (non-blocking).
     */
    fun onFrameAnalyzed(bitmap: Bitmap) {
        _frameQueue.tryEmit(bitmap)
    }

    // ----- Batch Scan -----
    private val _isBatchMode = MutableStateFlow(false)
    val isBatchMode: StateFlow<Boolean> = _isBatchMode.asStateFlow()

    private val _capturedImages = MutableStateFlow<List<String>>(emptyList())
    val capturedImages: StateFlow<List<String>> = _capturedImages.asStateFlow()

    fun toggleBatchMode() {
        _isBatchMode.value = !_isBatchMode.value
        if (!_isBatchMode.value) {
            _capturedImages.value = emptyList()
        }
    }

    fun addCapturedImage(path: String) {
        if (_isBatchMode.value) {
            _capturedImages.value = _capturedImages.value + path
        }
    }

    fun removeImage(path: String) {
        _capturedImages.value = _capturedImages.value - path
    }

    fun clearBatch() {
        _capturedImages.value = emptyList()
    }

    // ----- Utility -----
    fun saveUriToCache(context: Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val file = File(context.cacheDir, "gallery_${System.currentTimeMillis()}.jpg")
            file.outputStream().use { output ->
                inputStream?.copyTo(output)
            }
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    suspend fun saveUriToPersistentStorage(uri: Uri): String? {
        return saveScanImageUseCase(uri)
    }

    fun getOutputDirectory(context: Context): File {
        val mediaDir = File(context.filesDir, "CropGuard").apply { mkdirs() }
        return mediaDir
    }

    override fun onCleared() {
        super.onCleared()
        // Classifier is @Singleton, so we don't close it here
    }
}
