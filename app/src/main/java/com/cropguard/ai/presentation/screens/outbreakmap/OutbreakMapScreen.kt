package com.cropguard.ai.presentation.screens.outbreakmap

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.cropguard.ai.R
import com.cropguard.ai.presentation.components.CropGuardCard
import com.cropguard.ai.presentation.components.GhanaRegionMap
import com.cropguard.ai.presentation.components.OfflineBanner
import com.cropguard.ai.presentation.components.PrimaryButton
import com.cropguard.ai.presentation.theme.CropGuardColors
import com.cropguard.ai.presentation.theme.maxReadableContentWidth
import com.cropguard.ai.presentation.theme.minimumTouchTarget
import com.cropguard.ai.presentation.theme.rememberDeviceClass
import com.cropguard.ai.presentation.theme.screenHorizontalPadding

@Composable
fun OutbreakMapScreen(
    navController: NavHostController,
    viewModel: OutbreakMapViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val deviceClass = rememberDeviceClass()
    val screenPadding = deviceClass.screenHorizontalPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CropGuardColors.Background)
    ) {
        OfflineBanner(isOffline = state.isOffline)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(screenPadding)
                .widthIn(max = deviceClass.maxReadableContentWidth()),
            verticalArrangement = Arrangement.spacedBy(screenPadding),
        ) {
            Text(
                text = stringResource(R.string.common_back),
                style = MaterialTheme.typography.bodyMedium,
                color = CropGuardColors.Muted,
                modifier = Modifier
                    .minimumTouchTarget()
                    .clickable { navController.popBackStack() },
            )
            Text(
                text = stringResource(R.string.feature_outbreak_map_title),
                style = MaterialTheme.typography.headlineSmall,
                color = CropGuardColors.OnBackground,
            )

            when {
                state.isLoading -> {
                    Text(
                        text = stringResource(R.string.result_loading),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CropGuardColors.Muted,
                    )
                }

                !state.errorMessage.isNullOrBlank() -> {
                    CropGuardCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = state.errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = CropGuardColors.Error,
                        )
                        PrimaryButton(
                            text = stringResource(R.string.common_retry),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = screenPadding),
                            onClick = { navController.popBackStack() },
                        )
                    }
                }

                state.hotspots.isEmpty() -> {
                    CropGuardCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.outbreak_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = CropGuardColors.OnBackground,
                        )
                        Text(
                            text = stringResource(R.string.outbreak_empty_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = CropGuardColors.Muted,
                            modifier = Modifier.padding(top = screenPadding),
                        )
                    }
                }

                else -> {
                    CropGuardCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.outbreak_map_summary),
                            style = MaterialTheme.typography.bodyMedium,
                            color = CropGuardColors.Muted,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        
                        GhanaRegionMap(
                            hotspots = state.hotspots,
                            selectedRegion = state.selectedRegion,
                            onRegionSelected = viewModel::onRegionSelected,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp)
                        )
                    }
                    val filteredHotspots = if (state.selectedRegion == null) {
                        state.hotspots
                    } else {
                        state.hotspots.filter { it.title.contains(state.selectedRegion!!, ignoreCase = true) }
                    }
                    filteredHotspots.forEach { hotspot ->
                        CropGuardCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = hotspot.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = CropGuardColors.OnBackground,
                            )
                            Text(
                                text = stringResource(
                                    R.string.outbreak_case_count,
                                    hotspot.affectedCount,
                                    hotspot.riskLevel,
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = CropGuardColors.Muted,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                            Text(
                                text = hotspot.locationHint,
                                style = MaterialTheme.typography.labelSmall,
                                color = CropGuardColors.Muted,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

