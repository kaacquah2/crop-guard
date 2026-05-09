package com.cropguard.ai.presentation.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.cropguard.ai.R
import com.cropguard.ai.presentation.components.BottomNavBar
import com.cropguard.ai.presentation.components.CropGuardCard
import com.cropguard.ai.presentation.components.OfflineBanner
import com.cropguard.ai.presentation.components.SectionLabel
import com.cropguard.ai.presentation.navigation.NavRoute
import com.cropguard.ai.presentation.theme.CropGuardColors
import com.cropguard.ai.presentation.theme.maxReadableContentWidth
import com.cropguard.ai.presentation.theme.minimumTouchTarget
import com.cropguard.ai.presentation.theme.rememberDeviceClass
import com.cropguard.ai.presentation.theme.screenHorizontalPadding
import com.cropguard.ai.util.ScreenSecurityConfiner

@Composable
fun ProfileScreen(
    navController: NavHostController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    ScreenSecurityConfiner()
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showProDetails by remember { mutableStateOf(false) }
    val deviceClass = rememberDeviceClass()
    val screenPadding = deviceClass.screenHorizontalPadding()

    if (showProDetails) {
        AlertDialog(
            onDismissRequest = { showProDetails = false },
            title = { Text(stringResource(R.string.profile_pro_farmer)) },
            text = { Text(stringResource(R.string.profile_pro_farmer_details)) },
            confirmButton = {
                TextButton(onClick = { showProDetails = false }) {
                    Text(stringResource(R.string.common_ok))
                }
            }
        )
    }

    Scaffold(
        bottomBar = { BottomNavBar(navController, NavRoute.Profile.route) },
        containerColor = CropGuardColors.Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(CropGuardColors.Background)
                .verticalScroll(rememberScrollState())
                .imePadding()
        ) {
            OfflineBanner(isOffline = state.isOffline)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = deviceClass.maxReadableContentWidth())
                    .background(
                        Brush.verticalGradient(
                            listOf(CropGuardColors.DarkM, CropGuardColors.Background)
                        )
                    )
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(CropGuardColors.PrimaryLight, CropGuardColors.Primary)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val av = state.user?.avatarUri
                    if (!av.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(context).data(av).crossfade(true).build(),
                            contentDescription = stringResource(R.string.accessibility_profile_avatar),
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
                Text(
                    text = state.user?.name ?: stringResource(R.string.home_user_fallback),
                    style = MaterialTheme.typography.titleLarge,
                    color = CropGuardColors.OnBackground
                )
                Text(
                    text = state.user?.email ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CropGuardColors.Muted
                )
                val loc = state.user?.farmLocation?.takeIf { it.isNotBlank() }
                val cropsLine = state.user?.cropTypesGrown?.takeIf { it.isNotBlank() }
                when {
                    loc != null && cropsLine != null -> {
                        Text(
                            text = stringResource(R.string.profile_location_crops_line, loc, cropsLine),
                            style = MaterialTheme.typography.bodySmall,
                            color = CropGuardColors.Muted,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    loc != null -> {
                        Text(
                            text = loc,
                            style = MaterialTheme.typography.bodySmall,
                            color = CropGuardColors.Muted,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    cropsLine != null -> {
                        Text(
                            text = cropsLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = CropGuardColors.Muted,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
                state.user?.farmName?.takeIf { it.isNotBlank() }?.let { farm ->
                    Text(
                        text = "${stringResource(R.string.profile_farm_label)}: $farm",
                        style = MaterialTheme.typography.bodySmall,
                        color = CropGuardColors.GreenXL,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.profile_pro_farmer).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = CropGuardColors.GreenXL,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(CropGuardColors.Primary.copy(alpha = 0.27f))
                            .border(1.dp, CropGuardColors.PrimaryLight, RoundedCornerShape(20.dp))
                                .minimumTouchTarget()
                            .clickable { showProDetails = true }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                    Text(
                        text = stringResource(R.string.profile_pro_farmer_badge_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = CropGuardColors.Muted,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                val totalScans = state.stats.totalScans
                val healthScore = if (totalScans > 0) {
                    (state.stats.healthyScans * 100) / totalScans
                } else {
                    0
                }
                val diseasesCaught = state.stats.diseasedScans + state.stats.warningScans
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ProfileStatCell(value = totalScans.toString(), label = stringResource(R.string.profile_stat_scans))
                    ProfileStatCell(value = healthScore.toString(), label = stringResource(R.string.profile_stat_health_score))
                    ProfileStatCell(value = diseasesCaught.toString(), label = stringResource(R.string.profile_stat_diseases_caught))
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = deviceClass.maxReadableContentWidth())
                    .padding(screenPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CropGuardCard(modifier = Modifier.fillMaxWidth()) {
                    SectionLabel(text = stringResource(R.string.profile_lifetime_stats), modifier = Modifier.padding(bottom = 8.dp))
                    Text(
                        text = "${stringResource(R.string.home_stats_total_label)}: ${state.stats.totalScans} · " +
                            "${stringResource(R.string.home_stats_healthy_label)}: ${state.stats.healthyScans} · " +
                            "${stringResource(R.string.home_stats_diseased_label)}: ${state.stats.diseasedScans}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CropGuardColors.Muted
                    )
                }
                CropGuardCard(modifier = Modifier.fillMaxWidth()) {
                        SectionLabel(text = stringResource(R.string.profile_section_account), modifier = Modifier.padding(bottom = 8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                                .minimumTouchTarget()
                                .clickable { navController.navigate(NavRoute.EditProfile.route) },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(CropGuardColors.SurfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = CropGuardColors.Primary, modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = stringResource(R.string.profile_edit_profile),
                            style = MaterialTheme.typography.bodyMedium,
                            color = CropGuardColors.OnBackground,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Default.ArrowForward, contentDescription = null, tint = CropGuardColors.Muted, modifier = Modifier.size(16.dp))
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                                .minimumTouchTarget()
                                .clickable { navController.navigate(NavRoute.Settings.route) },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CropGuardColors.SurfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = CropGuardColors.Primary, modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = stringResource(R.string.profile_privacy_security),
                                style = MaterialTheme.typography.bodyMedium,
                                color = CropGuardColors.OnBackground,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(Icons.Default.ArrowForward, contentDescription = null, tint = CropGuardColors.Muted, modifier = Modifier.size(16.dp))
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                                .minimumTouchTarget()
                                .clickable { navController.navigate(NavRoute.Settings.route) },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CropGuardColors.SurfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Settings, contentDescription = null, tint = CropGuardColors.Primary, modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = stringResource(R.string.settings_title),
                                style = MaterialTheme.typography.bodyMedium,
                                color = CropGuardColors.OnBackground,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(Icons.Default.ArrowForward, contentDescription = null, tint = CropGuardColors.Muted, modifier = Modifier.size(16.dp))
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                                .minimumTouchTarget()
                                .clickable { navController.navigate(NavRoute.DiseaseLibrary.route) },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CropGuardColors.SurfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Book, contentDescription = null, tint = CropGuardColors.Primary, modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = stringResource(R.string.profile_disease_library),
                                style = MaterialTheme.typography.bodyMedium,
                                color = CropGuardColors.OnBackground,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(Icons.Default.ArrowForward, contentDescription = null, tint = CropGuardColors.Muted, modifier = Modifier.size(16.dp))
                        }
                }
                CropGuardCard(modifier = Modifier.fillMaxWidth()) {
                        SectionLabel(text = stringResource(R.string.profile_section_preferences), modifier = Modifier.padding(bottom = 8.dp))
                        PreferenceRow(icon = Icons.Default.Notifications, title = stringResource(R.string.profile_disease_alerts), checked = state.alertsEnabled, onCheckedChange = viewModel::onAlertsToggled)
                        PreferenceRow(icon = Icons.Default.WifiOff, title = stringResource(R.string.profile_offline_mode), checked = state.offlineMode, onCheckedChange = viewModel::onOfflineModeToggled)
                        PreferenceRow(icon = Icons.Default.HighQuality, title = stringResource(R.string.profile_high_quality_scan), checked = state.highQualityScans, onCheckedChange = viewModel::onHighQualityToggled)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumTouchTarget()
                        .clickable {
                            viewModel.onSignOut {
                                navController.navigate(NavRoute.Login.route) { popUpTo(0) { inclusive = true } }
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Logout, contentDescription = null, tint = CropGuardColors.Error, modifier = Modifier.size(20.dp))
                    Text(
                        text = stringResource(R.string.profile_sign_out),
                        style = MaterialTheme.typography.titleMedium,
                        color = CropGuardColors.Error
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileStatCell(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = CropGuardColors.GreenXL
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = CropGuardColors.Muted,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
private fun PreferenceRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(CropGuardColors.SurfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = CropGuardColors.Primary, modifier = Modifier.size(18.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = CropGuardColors.OnBackground,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = CropGuardColors.OnBackground,
                checkedTrackColor = CropGuardColors.PrimaryLight,
                uncheckedThumbColor = CropGuardColors.Muted,
                uncheckedTrackColor = CropGuardColors.Border
            )
        )
    }
}
