package com.cropguard.ai.presentation.screens.result

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.cropguard.ai.presentation.components.PrimaryButton
import com.cropguard.ai.presentation.components.SeverityBadge
import com.cropguard.ai.presentation.theme.CropGuardColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchResultScreen(
    detectionIds: List<Int>,
    onBack: () -> Unit,
    onScanAgain: () -> Unit,
    viewModel: BatchResultViewModel = hiltViewModel()
) {
    val batchResult by viewModel.batchResult.collectAsState()

    LaunchedEffect(detectionIds) {
        viewModel.loadResults(detectionIds)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Batch Scan Summary", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CropGuardColors.Primary)
            )
        }
    ) { padding ->
        val result = batchResult
        if (result == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CropGuardColors.SurfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = CropGuardColors.Primary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "Aggregated Result",
                            style = MaterialTheme.typography.titleMedium,
                            color = CropGuardColors.OnBackgroundSecondary
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = result.aggregatedSummary,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                lineHeight = 32.sp
                            ),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            color = CropGuardColors.OnBackground
                        )
                        Spacer(Modifier.height(16.dp))
                        SeverityBadge(severity = result.overallSeverity)
                    }
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    text = "Individual Leaf Results",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(Modifier.height(12.dp))

                result.results.forEach { detection ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        colors = CardDefaults.cardColors(containerColor = CropGuardColors.Surface)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = detection.displayName,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "${(detection.confidence * 100).toInt()}% confidence",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CropGuardColors.OnBackgroundSecondary
                                )
                            }
                            SeverityBadge(severity = detection.severity)
                        }
                    }
                }

                Spacer(Modifier.height(32.dp))

                PrimaryButton(
                    text = "Scan Another Batch",
                    onClick = onScanAgain,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
