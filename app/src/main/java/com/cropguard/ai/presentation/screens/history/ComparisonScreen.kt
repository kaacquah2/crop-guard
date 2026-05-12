package com.cropguard.ai.presentation.screens.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.cropguard.ai.domain.model.DetectionResult
import com.cropguard.ai.presentation.components.BadgeStatus
import com.cropguard.ai.presentation.components.StatusBadge
import com.cropguard.ai.presentation.theme.CropGuardColors
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComparisonScreen(
    scanId1: Int,
    scanId2: Int,
    onBack: () -> Unit,
    viewModel: ComparisonViewModel = hiltViewModel()
) {
    LaunchedEffect(scanId1, scanId2) {
        viewModel.loadScans(scanId1, scanId2)
    }

    val scan1 by viewModel.scan1.collectAsState()
    val scan2 by viewModel.scan2.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scan Comparison", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CropGuardColors.Surface)
            )
        }
    ) { padding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(CropGuardColors.Surface)
        ) {
            ComparisonColumn(scan = scan1, modifier = Modifier.weight(1f))
            Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(CropGuardColors.Divider))
            ComparisonColumn(scan = scan2, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun ComparisonColumn(scan: DetectionResult?, modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (scan == null) {
            CircularProgressIndicator(modifier = Modifier.padding(32.dp))
        } else {
            val date = remember(scan.timestamp) {
                SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(scan.timestamp))
            }

            AsyncImage(
                model = File(scan.imagePath),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.height(16.dp))
            Text(scan.displayName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text(date, style = MaterialTheme.typography.labelSmall, color = CropGuardColors.OnBackgroundSecondary)
            Spacer(Modifier.height(8.dp))
            StatusBadge(status = if (scan.isHealthy) BadgeStatus.HEALTHY else BadgeStatus.DISEASED)
            Spacer(Modifier.height(16.dp))
            
            Text("Confidence", style = MaterialTheme.typography.labelSmall, color = CropGuardColors.OnBackgroundSecondary)
            Text("${(scan.confidence * 100).toInt()}%", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = CropGuardColors.Primary)
            
            Spacer(Modifier.height(16.dp))
            Text("Severity", style = MaterialTheme.typography.labelSmall, color = CropGuardColors.OnBackgroundSecondary)
            Text(scan.severity, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        }
    }
}
