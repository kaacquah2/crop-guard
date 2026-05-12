package com.cropguard.ai.presentation.screens.result

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.cropguard.ai.R
import com.cropguard.ai.domain.model.DetectionResult
import com.cropguard.ai.domain.model.UiState
import com.cropguard.ai.presentation.components.*
import com.cropguard.ai.presentation.theme.CropGuardColors
import com.cropguard.ai.util.InAppReviewManager
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    detectionId: Int,
    onBack: () -> Unit,
    onScanAgain: () -> Unit,
    viewModel: ResultViewModel = hiltViewModel()
) {
    var showFeedbackDialog by remember { mutableStateOf(false) }
    val uiState by viewModel.uiState.collectAsState()
    val shouldShowReviewPrompt by viewModel.shouldShowReviewPrompt.collectAsState()
    val context = LocalContext.current
    
    LaunchedEffect(shouldShowReviewPrompt) {
        if (shouldShowReviewPrompt && context is androidx.fragment.app.FragmentActivity) {
            // Get InAppReviewManager from Hilt EntryPoint
            val entryPoint = dagger.hilt.android.EntryPointAccessors.fromApplication(
                context.applicationContext,
                ResultEntryPoint::class.java
            )
            entryPoint.inAppReviewManager().launchReviewFlow(context)
            viewModel.onReviewPromptShown()
        }
    }

    LaunchedEffect(detectionId) {
        viewModel.loadResult(detectionId)
    }

    Scaffold(
        topBar = {
            val title = when (val s = uiState) {
                is UiState.Success -> if (s.data.isHealthy) stringResource(R.string.result_healthy_title) else stringResource(R.string.result_disease_title)
                else -> stringResource(R.string.loading)
            }
            val bgColor = when (val s = uiState) {
                is UiState.Success -> if (s.data.isHealthy) CropGuardColors.Primary else CropGuardColors.DiseaseRed
                else -> CropGuardColors.Primary
            }

            TopAppBar(
                title = { Text(title, color = Color.White) },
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
                    if (uiState is UiState.Success) {
                        IconButton(onClick = {
                            val data = (uiState as UiState.Success<DetectionResult>).data
                            val file = File(data.imagePath)
                            val uri = androidx.core.content.FileProvider.getUriForFile(
                                context,
                                "com.cropguard.ai.fileprovider",
                                file
                            )
                            val shareText = "CropGuard Result: ${data.displayName} detected on ${data.cropType}. Confidence: ${(data.confidence * 100).toInt()}%."
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "image/jpeg"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                putExtra(Intent.EXTRA_TEXT, shareText)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Result"))
                        }) {
                            Icon(
                                imageVector = Icons.Default.Share, 
                                contentDescription = stringResource(R.string.accessibility_share), 
                                tint = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor)
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is UiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(state.message) }
            is UiState.Success -> {
                val isRequestingExpert by viewModel.isRequestingExpert.collectAsState()
                val expertRequestSent by viewModel.expertRequestSent.collectAsState()
                val feedbackSent by viewModel.feedbackSent.collectAsState()
                // Fix #3: pass ViewModel callbacks as lambdas — ResultContent receives no ViewModel reference
                ResultContent(
                    result = state.data,
                    padding = padding,
                    onScanAgain = onScanAgain,
                    isRequestingExpert = isRequestingExpert,
                    expertRequestSent = expertRequestSent,
                    feedbackSent = feedbackSent,
                    onAskExpert = { viewModel.requestExpertHelp("Please review this scan.") },
                    onSpeakResult = { viewModel.speakResult(state.data) },
                    onSubmitFeedback = { correctedLabel -> viewModel.submitFeedback(state.data, correctedLabel) }
                )
            }
            else -> {}
        }
    }
}

@Composable
fun ResultContent(
    result: DetectionResult,
    padding: PaddingValues,
    onScanAgain: () -> Unit,
    isRequestingExpert: Boolean = false,
    expertRequestSent: Boolean = false,
    feedbackSent: Boolean = false,
    onAskExpert: () -> Unit = {},
    // Fix #3: ViewModel callbacks are now plain lambdas — composable has no ViewModel reference
    onSpeakResult: () -> Unit = {},
    onSubmitFeedback: (String) -> Unit = {}
) {
    val color = if (result.isHealthy) CropGuardColors.Healthy else CropGuardColors.DiseaseRed
    val bgColor = if (result.isHealthy) CropGuardColors.HealthyBg else CropGuardColors.DiseaseBg
    val borderColor = if (result.isHealthy) CropGuardColors.Healthy else CropGuardColors.DiseaseRed

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
    ) {
        AsyncImage(
            model = File(result.imagePath),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(180.dp),
            contentScale = ContentScale.Crop
        )

        Column(modifier = Modifier.padding(16.dp)) {
            CropGuardCard(backgroundColor = bgColor, borderColor = borderColor) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = result.displayName,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = CropGuardColors.OnBackground
                            )
                            Spacer(Modifier.width(8.dp))
                            // Fix #3: call the lambda, not viewModel directly
                            IconButton(
                                onClick = onSpeakResult,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "Speak results",
                                    tint = CropGuardColors.Primary
                                )
                            }
                        }
                        if (!result.isHealthy) {
                            Text(
                                text = result.cause,
                                style = MaterialTheme.typography.bodySmall,
                                color = CropGuardColors.DiseaseBadgeText
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        StatusBadge(status = if (result.isHealthy) BadgeStatus.HEALTHY else BadgeStatus.DISEASED)
                        if (!result.isHealthy) {
                            Spacer(Modifier.height(4.dp))
                            SeverityBadge(severity = result.severity)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                ConfidenceBar(confidence = result.confidence, color = color)
            }

            Spacer(Modifier.height(24.dp))

            SectionLabel(if (result.isHealthy) stringResource(R.string.result_healthy_tips_title) else stringResource(R.string.result_what_to_do))
            Spacer(Modifier.height(12.dp))

            result.treatments.forEachIndexed { index, treatment ->
                Row(modifier = Modifier.padding(bottom = 12.dp)) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(CropGuardColors.Healthy),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (index + 1).toString(),
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = treatment,
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 20.sp
                    )
                }
            }

            if (!result.isHealthy) {
                Spacer(Modifier.height(8.dp))
                CropGuardCard(
                    backgroundColor = CropGuardColors.SurfaceVariant,
                    borderColor = CropGuardColors.Border
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Event,
                            contentDescription = null,
                            tint = CropGuardColors.GreenXL,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Recovery Plan Scheduled",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = CropGuardColors.OnBackground
                            )
                            Text(
                                text = "Reminders set for Day 1, 3, and 7",
                                style = MaterialTheme.typography.labelSmall,
                                color = CropGuardColors.OnBackgroundSecondary
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.result_disclaimer),
                style = MaterialTheme.typography.labelSmall,
                color = CropGuardColors.OnBackgroundSecondary
            )
            
            Spacer(Modifier.height(32.dp))
            
            if (expertRequestSent) {
                Text(
                    text = "Expert review requested successfully!",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = CropGuardColors.HealthyGreen,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            } else {
                SecondaryButton(
                    text = if (isRequestingExpert) "Sending..." else "Ask for Expert Help",
                    onClick = onAskExpert,
                    enabled = !isRequestingExpert,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                )
            }

            PrimaryButton(
                text = stringResource(R.string.result_scan_another),
                onClick = onScanAgain
            )
            
            Spacer(Modifier.height(16.dp))
            // feedbackSent is now a plain parameter — no viewModel reference inside this composable
            if (!feedbackSent) {
                TextButton(
                    onClick = { showFeedbackDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Was this wrong? Help us improve", color = CropGuardColors.Primary)
                }
            } else {
                Text(
                    "Thank you for your feedback!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CropGuardColors.Healthy,
                    modifier = Modifier.padding(16.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }

            Spacer(Modifier.height(32.dp))
        }
    }

    if (showFeedbackDialog) {
        AlertDialog(
            onDismissRequest = { showFeedbackDialog = false },
            title = { Text("What was the correct result?", fontWeight = FontWeight.Bold) },
            text = {
                val labels = remember { com.cropguard.ai.ml.DiseaseDatabase.getAllLabels() }
                var searchQuery by remember { mutableStateOf("") }
                val filteredLabels = labels.filter { it.contains(searchQuery, ignoreCase = true) }

                Column {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search disease...") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(8.dp))
                    androidx.compose.foundation.lazy.LazyColumn(
                        modifier = Modifier.height(300.dp)
                    ) {
                        items(filteredLabels.size) { index ->
                            val label = filteredLabels[index]
                            val info = com.cropguard.ai.ml.DiseaseDatabase.getInfo(label)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    // Fix #3: call the lambda, not viewModel directly
                                    .clickable {
                                        onSubmitFeedback(label)
                                        showFeedbackDialog = false
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(info.displayName, style = MaterialTheme.typography.bodyLarge)
                            }
                            Divider(thickness = 0.5.dp, color = CropGuardColors.Divider)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFeedbackDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@dagger.hilt.EntryPoint
@dagger.hilt.InstallIn(dagger.hilt.components.SingletonComponent::class)
interface ResultEntryPoint {
    fun inAppReviewManager(): InAppReviewManager
}
