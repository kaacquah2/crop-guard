package com.cropguard.ai.presentation.screens.analysing

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import com.cropguard.ai.R
import com.cropguard.ai.presentation.theme.CropGuardColors
import java.io.File

@Composable
fun AnalysingScreen(
    imagePath: String,
    onNavigateToResult: (Int) -> Unit,
    onNavigateToLowConfidence: (Float, String) -> Unit,
    onNavigateError: () -> Unit,
    viewModel: AnalysingViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.analyseImage(imagePath)
    }

    LaunchedEffect(state) {
        when (val s = state) {
            is AnalysingState.Success -> {
                if (s.isLowConfidence) {
                    onNavigateToLowConfidence(s.confidence, s.imagePath)
                } else {
                    onNavigateToResult(s.detectionId)
                }
            }
            is AnalysingState.Error -> onNavigateError()
            else -> {}
        }
    }

    // Disable back button during analysis
    BackHandler(enabled = state is AnalysingState.Processing) { }

    Box(modifier = Modifier.fillMaxSize().background(CropGuardColors.Surface)) {
        Image(
            painter = rememberAsyncImagePainter(File(imagePath)),
            contentDescription = stringResource(R.string.analysing_processing),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.5f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                stringResource(R.string.analysing_running),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.analysing_duration),
                style = MaterialTheme.typography.bodyLarge,
                color = CropGuardColors.OnBackgroundSecondary
            )
            Spacer(Modifier.height(32.dp))
            
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = CropGuardColors.Primary,
                trackColor = Color.LightGray
            )
            
            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(R.string.analysing_processing),
                style = MaterialTheme.typography.labelLarge,
                color = CropGuardColors.Primary
            )
        }
    }
}
