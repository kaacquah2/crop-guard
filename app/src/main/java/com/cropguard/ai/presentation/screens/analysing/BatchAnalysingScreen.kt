package com.cropguard.ai.presentation.screens.analysing

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.cropguard.ai.presentation.theme.CropGuardColors

@Composable
fun BatchAnalysingScreen(
    imagePaths: List<String>,
    onNavigateToResult: (List<Int>) -> Unit,
    onNavigateError: () -> Unit,
    viewModel: BatchAnalysingViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.startAnalysis(imagePaths)
    }

    LaunchedEffect(state) {
        if (state is BatchAnalysingState.Success) {
            val result = (state as BatchAnalysingState.Success).result
            onNavigateToResult(result.results.map { it.id })
        } else if (state is BatchAnalysingState.Error) {
            onNavigateError()
        }
    }

    BackHandler(enabled = state is BatchAnalysingState.Processing) { }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CropGuardColors.Surface)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Batch Analysis in Progress",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            ),
            color = CropGuardColors.Primary
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Processing ${imagePaths.size} leaf scans for higher accuracy",
            style = MaterialTheme.typography.bodyMedium,
            color = CropGuardColors.OnBackgroundSecondary
        )
        
        Spacer(Modifier.height(32.dp))
        
        val currentIndex = if (state is BatchAnalysingState.Processing) {
            (state as BatchAnalysingState.Processing).currentIndex
        } else if (state is BatchAnalysingState.Success) {
            imagePaths.size
        } else {
            0
        }
        
        LinearProgressIndicator(
            progress = if (imagePaths.isNotEmpty()) currentIndex.toFloat() / imagePaths.size else 0f,
            modifier = Modifier.fillMaxWidth().height(12.dp),
            color = CropGuardColors.Primary,
            trackColor = Color.LightGray
        )
        
        Spacer(Modifier.height(24.dp))
        
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(imagePaths) { index, _ ->
                val isDone = index < currentIndex
                val isProcessing = index == currentIndex
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.Pending,
                        contentDescription = null,
                        tint = if (isDone) CropGuardColors.Primary else if (isProcessing) CropGuardColors.Warning else Color.Gray,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Leaf Scan ${index + 1}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isProcessing) CropGuardColors.Primary else CropGuardColors.OnBackground,
                        fontWeight = if (isProcessing) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}
