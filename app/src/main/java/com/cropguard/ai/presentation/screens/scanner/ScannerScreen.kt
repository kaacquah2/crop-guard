package com.cropguard.ai.presentation.screens.scanner

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LayersClear
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cropguard.ai.R
import com.cropguard.ai.presentation.theme.CropGuardColors
import com.cropguard.ai.util.PreviewQualityBand
import com.cropguard.ai.util.ScanPreviewQuality
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import java.io.File
import java.util.*
import java.util.concurrent.Executor
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
    onNavigateBack: () -> Unit,
    onImageCaptured: (String) -> Unit,
    viewModel: ScannerViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri: Uri? ->
            uri?.let {
                val path = viewModel.saveUriToCache(context, it)
                if (path != null) onImageCaptured(path)
            }
        }
    )

    val isBatchMode by viewModel.isBatchMode.collectAsStateWithLifecycle()
    val capturedImages by viewModel.capturedImages.collectAsStateWithLifecycle()

    if (cameraPermissionState.status.isGranted) {
        ScannerContent(
            onBack = onNavigateBack,
            onCapture = { path ->
                if (isBatchMode) {
                    viewModel.addCapturedImage(path)
                } else {
                    onImageCaptured(path)
                }
            },
            onOpenGallery = {
                galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onFrameAnalyzed = { bitmap -> viewModel.onFrameAnalyzed(bitmap) },
            liveInference = viewModel.liveInference.collectAsStateWithLifecycle().value,
            qualityState = viewModel.qualityState.collectAsStateWithLifecycle().value,
            isBatchMode = isBatchMode,
            capturedCount = capturedImages.size,
            onToggleBatchMode = { viewModel.toggleBatchMode() },
            onProceedBatch = {
                navController.navigate(NavRoute.BatchAnalysing.createRoute(capturedImages)) {
                    popUpTo(NavRoute.Scanner.route) { inclusive = true }
                }
            }
        )
    } else {
        PermissionRationale(
            shouldShowRationale = cameraPermissionState.status.shouldShowRationale,
            onRequestPermission = { cameraPermissionState.launchPermissionRequest() },
            onBack = onNavigateBack
        )
    }
}

@Composable
fun ScannerContent(
    onBack: () -> Unit,
    onCapture: (String) -> Unit,
    onOpenGallery: () -> Unit,
    onFrameAnalyzed: (Bitmap) -> Unit,
    liveInference: LiveInference?,
    qualityState: ScanPreviewQuality?,
    isBatchMode: Boolean = false,
    capturedCount: Int = 0,
    onToggleBatchMode: () -> Unit = {},
    onProceedBatch: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    
    val previewView = remember { PreviewView(context) }
    val imageCapture = remember { ImageCapture.Builder().build() }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
    
    var torchEnabled by remember { mutableStateOf(false) }
    var camera by remember { mutableStateOf<androidx.camera.core.Camera?>(null) }

    LaunchedEffect(Unit) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }
            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                .build()
                .also { analysis ->
                    analysis.setAnalyzer(analysisExecutor) { imageProxy ->
                        val bitmap = imageProxy.toBitmap()
                        onFrameAnalyzed(bitmap)
                        imageProxy.close()
                    }
                }
            try {
                cameraProvider.unbindAll()
                camera = cameraProvider.bindToLifecycle(
                    lifecycleOwner, cameraSelector, preview, imageCapture, imageAnalysis
                )
            } catch (e: Exception) {
                Log.e("Scanner", "Use case binding failed", e)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    LaunchedEffect(torchEnabled) {
        camera?.cameraControl?.enableTorch(torchEnabled)
    }

    DisposableEffect(lifecycleOwner) {
        onDispose {
            analysisExecutor.shutdown()
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            try {
                val cameraProvider = cameraProviderFuture.get()
                cameraProvider.unbindAll()
            } catch (e: Exception) {
                Log.e("Scanner", "Failed to unbind camera on dispose", e)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        ScannerOverlay()

        // 🔴🟢 Live inference badge overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 180.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            AnimatedVisibility(
                visible = liveInference != null,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 }
            ) {
                liveInference?.let { inference ->
                    LiveInferenceBadge(inference = inference)
                }
            }
        }

        // 💡 Quality indicators
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 100.dp, end = 16.dp),
            contentAlignment = Alignment.TopEnd
        ) {
            qualityState?.let { quality ->
                QualityIndicators(quality = quality)
            }
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            SmallTopAppBar(
                title = { Text(stringResource(R.string.scanner_title), color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack, 
                            contentDescription = stringResource(R.string.accessibility_back), 
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onToggleBatchMode) {
                        Icon(
                            imageVector = if (isBatchMode) Icons.Default.Layers else Icons.Default.LayersClear,
                            contentDescription = "Toggle Batch Mode",
                            tint = if (isBatchMode) CropGuardColors.Primary else Color.White
                        )
                    }
                    IconButton(onClick = { torchEnabled = !torchEnabled }) {
                        Icon(
                            imageVector = if (torchEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                            contentDescription = "Toggle Flash",
                            tint = if (torchEnabled) CropGuardColors.Primary else Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.smallTopAppBarColors(containerColor = Color.Black.copy(alpha = 0.4f))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    stringResource(R.string.scanner_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onOpenGallery,
                        modifier = Modifier.size(48.dp).background(Color.White.copy(alpha = 0.2f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary, 
                            contentDescription = stringResource(R.string.accessibility_gallery), 
                            tint = Color.White
                        )
                    }

                    // Shutter button
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable {
                                    haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                    takePhoto(context, imageCapture, ContextCompat.getMainExecutor(context), onCapture)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, CropGuardColors.Primary, CircleShape)
                            )
                        }
                        if (isBatchMode) {
                            Text(
                                text = "$capturedCount / 5 captured",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    if (isBatchMode && capturedCount >= 3) {
                        IconButton(
                            onClick = onProceedBatch,
                            modifier = Modifier.size(48.dp).background(CropGuardColors.Primary, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check, 
                                contentDescription = "Proceed", 
                                tint = Color.White
                            )
                        }
                    } else {
                        // Placeholder to balance the row
                        Spacer(Modifier.size(48.dp))
                    }
                }
            }
        }
    }
}

/**
 * Live inference overlay badge that shows real-time detection result.
 */
@Composable
fun LiveInferenceBadge(inference: LiveInference) {
    val bgColor = if (inference.isHealthy) CropGuardColors.Primary else CropGuardColors.DiseaseRed
    val emoji = if (inference.isHealthy) "🌿" else "⚠️"

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(bgColor.copy(alpha = 0.92f))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (inference.isHealthy) Icons.Default.Eco else Icons.Default.Warning,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp)
        )
        Column {
            Text(
                text = inference.displayLabel,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = "${inference.confidencePercent}% confidence",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
fun ScannerOverlay() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val frameWidth = width * 0.7f
        val frameHeight = frameWidth * 1.2f
        val left = (width - frameWidth) / 2
        val top = (height - frameHeight) / 2

        drawRoundRect(
            color = Color.White,
            topLeft = Offset(left, top),
            size = Size(frameWidth, frameHeight),
            cornerRadius = CornerRadius(12.dp.toPx()),
            style = Stroke(
                width = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            )
        )
    }
}

@Composable
fun PermissionRationale(
    shouldShowRationale: Boolean,
    onRequestPermission: () -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().background(CropGuardColors.Surface).padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = null,
                tint = CropGuardColors.Primary,
                modifier = Modifier.size(64.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(R.string.scanner_permission_rationale),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(24.dp))
            Button(onClick = onRequestPermission) {
                Text(stringResource(R.string.scanner_permission_allow))
            }
            TextButton(onClick = onBack) {
                Text(stringResource(R.string.scanner_permission_not_now), color = CropGuardColors.OnBackgroundSecondary)
            }
        }
    }
}

private fun takePhoto(
    context: Context,
    imageCapture: ImageCapture,
    executor: Executor,
    onCaptured: (String) -> Unit
) {
    val storageDir = File(context.filesDir, "CropGuard").apply { mkdirs() }
    val file = File(storageDir, "capture_${System.currentTimeMillis()}.jpg")
    val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()
    imageCapture.takePicture(
        outputOptions,
        executor,
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                onCaptured(file.absolutePath)
            }
            override fun onError(exception: ImageCaptureException) {
                Log.e("Scanner", "Photo capture failed: ${exception.message}", exception)
            }
        }
    )
}

@Composable
fun QualityIndicators(quality: com.cropguard.ai.util.ScanPreviewQuality) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.End
    ) {
        if (quality.lighting != com.cropguard.ai.util.PreviewQualityBand.GOOD) {
            QualityBadge(
                label = if (quality.lighting == com.cropguard.ai.util.PreviewQualityBand.POOR) "Too Dark" else "Low Light",
                color = if (quality.lighting == com.cropguard.ai.util.PreviewQualityBand.POOR) Color.Red else Color.Yellow,
                icon = Icons.Default.Lightbulb
            )
        }
        if (quality.focus != com.cropguard.ai.util.PreviewQualityBand.GOOD) {
            QualityBadge(
                label = if (quality.focus == com.cropguard.ai.util.PreviewQualityBand.POOR) "Blurry" else "Adjust Focus",
                color = if (quality.focus == com.cropguard.ai.util.PreviewQualityBand.POOR) Color.Red else Color.Yellow,
                icon = Icons.Default.Search
            )
        }
        if (quality.coverage != com.cropguard.ai.util.PreviewQualityBand.GOOD) {
            QualityBadge(
                label = if (quality.coverage == com.cropguard.ai.util.PreviewQualityBand.POOR) "Too Far" else "Move Closer",
                color = if (quality.coverage == com.cropguard.ai.util.PreviewQualityBand.POOR) Color.Red else Color.Yellow,
                icon = Icons.Default.Straighten
            )
        }
    }
}

@Composable
fun QualityBadge(label: String, color: Color, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Surface(
        color = Color.Black.copy(alpha = 0.6f),
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon, 
                contentDescription = null, 
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White
            )
        }
    }
}
