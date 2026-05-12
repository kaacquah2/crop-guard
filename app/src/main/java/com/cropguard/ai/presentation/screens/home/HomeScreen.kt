package com.cropguard.ai.presentation.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.cropguard.ai.domain.usecase.meta.GetTipsUseCase
import com.cropguard.ai.domain.usecase.stats.FarmStats
import com.cropguard.ai.presentation.components.AnimatedCounter
import com.cropguard.ai.presentation.components.BadgeStatus
import com.cropguard.ai.presentation.components.CropGuardCard
import com.cropguard.ai.presentation.components.FarmHealthRing
import com.cropguard.ai.presentation.components.PrimaryButton
import com.cropguard.ai.presentation.components.SecondaryButton
import com.cropguard.ai.presentation.components.SectionLabel
import com.cropguard.ai.presentation.components.StatusBadge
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
    onNavigateToCommunity: () -> Unit,
    onNavigateToMap: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val tips = stringArrayResource(R.array.daily_tips)
    val dailyTip = tips[GetTipsUseCase.getDailyTipIndex(tips.size)]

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
            if (uiState.isHighRisk) {
                item {
                    RiskAlertBanner(message = uiState.riskMessage)
                }
            }

            item {
                TipCard(tip = dailyTip)
            }

            item {
                WeatherCard(
                    summary = uiState.weatherSummary,
                    isLoading = uiState.isWeatherLoading,
                    onRetry = viewModel::refreshWeather
                )
            }

            item {
                FarmHealthCard(
                    stats = uiState.stats,
                    streak = uiState.streakCount,
                    onAchievementsClick = onNavigateToAchievements
                )
            }

            if (uiState.dailyTrend.isNotEmpty()) {
                item {
                    DiseaseTrendChart(trend = uiState.dailyTrend)
                }
            }

            if (uiState.fields.any { it.plantingDate != null }) {
                item {
                    HarvestCard(fields = uiState.fields)
                }
            }

            item {
                ActionSection(
                    onScanClick = onNavigateToScanner,
                    onGalleryClick = onNavigateToGallery,
                    onHistoryClick = onNavigateToHistory,
                    onCommunityClick = onNavigateToCommunity,
                    onMapClick = onNavigateToMap
                )
            }

            if (uiState.recentScans.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = stringResource(R.string.home_recent_scans),
                        onActionClick = onNavigateToHistory,
                        actionLabel = stringResource(R.string.home_see_all)
                    )
                }

                items(uiState.recentScans) { scan ->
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
fun RiskAlertBanner(message: String) {
    CropGuardCard(
        backgroundColor = CropGuardColors.DiseaseRedBg,
        borderColor = CropGuardColors.DiseaseRed
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.Warning,
                contentDescription = null,
                tint = CropGuardColors.DiseaseRed
            )
            Spacer(Modifier.width(12.dp))
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = CropGuardColors.OnBackground,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun FarmHealthCard(stats: FarmStats, streak: Int, onAchievementsClick: () -> Unit) {
    CropGuardCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FarmHealthRing(percentage = stats.healthScore, modifier = Modifier.size(80.dp))
            
            Spacer(Modifier.width(20.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.home_farm_health),
                        style = MaterialTheme.typography.labelLarge,
                        color = CropGuardColors.OnBackgroundSecondary
                    )
                    if (streak > 0) {
                        Spacer(Modifier.width(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(CropGuardColors.Primary.copy(alpha = 0.1f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.Whatshot,
                                contentDescription = null,
                                tint = CropGuardColors.Primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "$streak Day Streak",
                                style = MaterialTheme.typography.labelSmall,
                                color = CropGuardColors.Primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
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
fun DiseaseTrendChart(trend: List<com.cropguard.ai.domain.usecase.stats.DailyTrend>) {
    Column {
        SectionLabel("7-Day Health Trend")
        Spacer(Modifier.height(12.dp))
        CropGuardCard {
            androidx.compose.foundation.Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .padding(horizontal = 8.dp)
            ) {
                val barWidth = size.width / 14
                val space = size.width / 14
                val maxCount = (trend.maxOf { it.healthyCount + it.diseasedCount }).coerceAtLeast(1)
                
                trend.forEachIndexed { index, dailyTrend ->
                    val x = index * (barWidth + space) + space / 2
                    val totalHeight = size.height
                    
                    val diseasedHeight = (dailyTrend.diseasedCount.toFloat() / maxCount) * totalHeight
                    val healthyHeight = (dailyTrend.healthyCount.toFloat() / maxCount) * totalHeight
                    
                    // Diseased Bar
                    drawRect(
                        color = CropGuardColors.DiseaseRed,
                        topLeft = androidx.compose.ui.geometry.Offset(x, totalHeight - diseasedHeight),
                        size = androidx.compose.ui.geometry.Size(barWidth, diseasedHeight)
                    )
                    
                    // Healthy Bar
                    drawRect(
                        color = CropGuardColors.Healthy,
                        topLeft = androidx.compose.ui.geometry.Offset(x, totalHeight - diseasedHeight - healthyHeight),
                        size = androidx.compose.ui.geometry.Size(barWidth, healthyHeight)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("7 Days Ago", style = MaterialTheme.typography.labelSmall, color = CropGuardColors.Muted)
                Text("Today", style = MaterialTheme.typography.labelSmall, color = CropGuardColors.Muted)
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
    onHistoryClick: () -> Unit,
    onCommunityClick: () -> Unit,
    onMapClick: () -> Unit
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
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            SecondaryButton(
                text = "Community",
                onClick = onCommunityClick,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(12.dp))
            SecondaryButton(
                text = "Outbreak Map",
                onClick = onMapClick,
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

@Composable
fun HarvestCard(fields: List<com.cropguard.ai.domain.model.Field>) {
    CropGuardCard {
        Column {
            Text(
                "Harvest Countdown",
                style = MaterialTheme.typography.labelLarge,
                color = CropGuardColors.OnBackgroundSecondary
            )
            Spacer(Modifier.height(12.dp))
            fields.filter { it.plantingDate != null }.forEach { field ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(field.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text(field.cropType, style = MaterialTheme.typography.labelSmall, color = CropGuardColors.OnBackgroundSecondary)
                    }
                    val remaining = field.getDaysRemaining() ?: 0
                    Text(
                        "$remaining days",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (remaining < 7) CropGuardColors.DiseaseRed else CropGuardColors.Primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
