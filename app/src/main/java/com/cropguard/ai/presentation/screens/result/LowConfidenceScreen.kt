package com.cropguard.ai.presentation.screens.result

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.cropguard.ai.R
import com.cropguard.ai.presentation.components.*
import com.cropguard.ai.presentation.theme.CropGuardColors
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LowConfidenceScreen(
    confidence: Float,
    imagePath: String,
    onBack: () -> Unit,
    onTryAgain: () -> Unit,
    onOpenGallery: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.result_low_conf_title), color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack, 
                            contentDescription = stringResource(R.string.accessibility_back), 
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CropGuardColors.LowConfidence)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                Image(
                    painter = rememberAsyncImagePainter(File(imagePath)),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alpha = 0.6f
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CropGuardCard(
                    backgroundColor = CropGuardColors.LowConfidenceBgLight,
                    borderColor = CropGuardColors.LowConfidence
                ) {
                    Text(
                        text = stringResource(R.string.result_low_conf_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = CropGuardColors.LowConfidence
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.result_low_conf_body, (confidence * 100).toInt()),
                        style = MaterialTheme.typography.bodyLarge,
                        color = CropGuardColors.OnBackground
                    )
                    Spacer(Modifier.height(12.dp))
                    ConfidenceBar(confidence = confidence, color = CropGuardColors.LowConfidence)
                }

                Spacer(Modifier.height(32.dp))
                
                Text(
                    text = stringResource(R.string.result_low_conf_guidance),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = CropGuardColors.OnBackgroundSecondary
                )

                Spacer(Modifier.height(48.dp))

                PrimaryButton(
                    text = stringResource(R.string.result_try_again),
                    onClick = onTryAgain
                )
                Spacer(Modifier.height(12.dp))
                SecondaryButton(
                    text = stringResource(R.string.result_choose_gallery),
                    onClick = onOpenGallery
                )
            }
        }
    }
}
