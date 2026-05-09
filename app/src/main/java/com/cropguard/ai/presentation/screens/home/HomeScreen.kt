package com.cropguard.ai.presentation.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.cropguard.ai.R
import com.cropguard.ai.domain.model.DetectionResult
import com.cropguard.ai.domain.usecase.stats.FarmStats
import com.cropguard.ai.presentation.components.*
import com.cropguard.ai.presentation.theme.CropGuardColors
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    onNavigateToScanner: () -> Unit,
    onNavigateToGallery: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToAchievements: () -> Unit,
    onNavigateToResult: (Int) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val recentScans by viewModel.recentScans.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val weatherSummary by viewModel.weatherSummary.collectAsState()
    val isWeatherLoading by viewModel.isWeatherLoading.collectAsState()
    val tips = stringArrayResource(R.array.daily_tips)
    val dailyTip = tips[viewModel.getDailyTipIndex(tips.size)]

    Scaffold(
        topBar = { HomeTopBar() }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                TipCard(tip = dailyTip)
            }

            item {
                WeatherCard(
                    summary = weatherSummary,
                    isLoading = isWeatherLoading,
                    onRetry = viewModel::refreshWeather
                )
            }

            item {
                FarmHealthCard(stats = stats, onAchievementsClick = onNavigateToAchievements)
            }

            item {
                ActionSection(
                    onScanClick = onNavigateToScanner,
                    onGalleryClick = onNavigateToGallery,
                    onHistoryClick = onNavigateToHistory
                )
            }

            if (recentScans.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = stringResource(R.string.home_recent_scans),
                        onActionClick = onNavigateToHistory,
                        actionLabel = stringResource(R.string.home_see_all)
                    )
                }

                items(recentScans) { scan ->
                    RecentScanRow(scan = scan, onClick = { onNavigateToResult(scan.id) })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar() {
    TopAppBar(
        title = {
            Column {
                Text(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    stringResource(R.string.home_welcome),
                    style = MaterialTheme.typography.labelSmall,
                    color = CropGuardColors.OnBackgroundSecondary
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = CropGuardColors.Surface)
    )
}

@Composable
fun FarmHealthCard(stats: FarmStats, onAchievementsClick: () -> Unit) {
    CropGuardCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FarmHealthRing(percentage = stats.healthScore, modifier = Modifier.size(80.dp))
            
            Spacer(Modifier.width(20.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.home_farm_health),
                    style = MaterialTheme.typography.labelLarge,
                    color = CropGuardColors.OnBackgroundSecondary
                )
                Row(verticalAlignment = Alignment.Bottom) {
                    AnimatedCounter(
                        targetValue = stats.totalScans,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = " Total Scans",
                        style = MaterialTheme.typography.labelSmall,
                        color = CropGuardColors.OnBackgroundSecondary,
                        modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                    )
                }
                
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column {
                        Text("Healthy", style = MaterialTheme.typography.labelSmall, color = CropGuardColors.Healthy)
                        AnimatedCounter(targetValue = stats.healthyScans, style = MaterialTheme.typography.titleMedium, color = CropGuardColors.Healthy)
                    }
                    Column {
                        Text("Diseased", style = MaterialTheme.typography.labelSmall, color = CropGuardColors.DiseaseRed)
                        AnimatedCounter(targetValue = stats.diseasedScans, style = MaterialTheme.typography.titleMedium, color = CropGuardColors.DiseaseRed)
                    }
                }
            }
        }
        
        Spacer(Modifier.height(16.dp))
        
        Button(
            onClick = onAchievementsClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = CropGuardColors.SurfaceVariant),
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = CropGuardColors.Primary
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.home_achievements_button),
                    color = CropGuardColors.Primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun WeatherCard(
    summary: String?,
    isLoading: Boolean,
    onRetry: () -> Unit
) {
    CropGuardCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Local Weather",
                    style = MaterialTheme.typography.labelLarge,
                    color = CropGuardColors.OnBackgroundSecondary
                )
                Spacer(Modifier.height(4.dp))
                if (isLoading) {
                    Text(
                        text = "Updating…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CropGuardColors.Muted
                    )
                } else if (summary != null) {
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = CropGuardColors.OnBackground
                    )
                } else {
                    Text(
                        text = "Weather unavailable",
                        style = MaterialTheme.typography.bodySmall,
                        color = CropGuardColors.Muted
                    )
                }
            }
            
            if (!isLoading && summary == null) {
                TextButton(onClick = onRetry) {
                    Text("Retry", style = MaterialTheme.typography.labelLarge, color = CropGuardColors.Primary)
                }
            } else if (!isLoading) {
                IconButton(onClick = onRetry) {
                    Icon(
                        imageVector = androidx.compose.material.icons.filled.Refresh,
                        contentDescription = "Refresh weather",
                        tint = CropGuardColors.Muted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TipCard(tip: String) {
    CropGuardCard(
        backgroundColor = CropGuardColors.HealthyBg,
        borderColor = CropGuardColors.Healthy
    ) {
        Column {
            Text(
                stringResource(R.string.home_todays_tip),
                style = MaterialTheme.typography.labelLarge,
                color = CropGuardColors.Healthy
            )
            Spacer(Modifier.height(4.dp))
            Text(
                tip,
                style = MaterialTheme.typography.bodyLarge,
                color = CropGuardColors.OnBackground
            )
        }
    }
}

@Composable
fun ActionSection(
    onScanClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onHistoryClick: () -> Unit
) {
    Column {
        SectionLabel(stringResource(R.string.home_what_to_do))
        Spacer(Modifier.height(12.dp))
        PrimaryButton(
            text = stringResource(R.string.home_scan_now),
            onClick = onScanClick,
            icon = Icons.Default.CameraAlt
        )
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            SecondaryButton(
                text = stringResource(R.string.home_gallery),
                onClick = onGalleryClick,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(12.dp))
            SecondaryButton(
                text = stringResource(R.string.home_history),
                onClick = onHistoryClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    onActionClick: () -> Unit,
    actionLabel: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SectionLabel(title)
        Text(
            text = actionLabel,
            style = MaterialTheme.typography.labelLarge,
            color = CropGuardColors.Primary,
            modifier = Modifier.clickable { onActionClick() }
        )
    }
}

@Composable
fun RecentScanRow(scan: DetectionResult, onClick: () -> Unit) {
    val date = remember(scan.timestamp) {
        SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(scan.timestamp))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = File(scan.imagePath),
            contentDescription = stringResource(R.string.nav_history),
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(CropGuardColors.SurfaceVariant),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = scan.displayName,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1
            )
            Text(
                text = "$date • ${scan.cropType}",
                style = MaterialTheme.typography.bodySmall,
                color = CropGuardColors.OnBackgroundSecondary
            )
        }
        StatusBadge(
            status = if (scan.isHealthy) BadgeStatus.HEALTHY else BadgeStatus.DISEASED
        )
    }
}
