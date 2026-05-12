package com.cropguard.ai.presentation.screens.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material3.*
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.cropguard.ai.R
import com.cropguard.ai.presentation.components.PrimaryButton
import com.cropguard.ai.presentation.screens.home.RecentScanRow
import com.cropguard.ai.presentation.theme.CropGuardColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onNavigateToResult: (Int) -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToComparison: (Int, Int) -> Unit,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val detections by viewModel.detections.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val isSelectionMode by viewModel.isSelectionMode.collectAsState()
    val selectedIds by viewModel.selectedIds.collectAsState()
    val fields by viewModel.fields.collectAsState()
    val selectedFieldId by viewModel.selectedFieldId.collectAsState()

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(stringResource(R.string.history_title), fontWeight = FontWeight.Bold)
                            Text(stringResource(R.string.history_subtitle), style = MaterialTheme.typography.labelSmall, color = CropGuardColors.OnBackgroundSecondary)
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.toggleSelectionMode() }) {
                            Icon(
                                imageVector = if (isSelectionMode) androidx.compose.material.icons.Icons.Default.Close else androidx.compose.material.icons.Icons.Default.Compare,
                                contentDescription = "Toggle Comparison Mode",
                                tint = if (isSelectionMode) CropGuardColors.Primary else CropGuardColors.OnBackground
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = CropGuardColors.Surface)
                )
                
                // Field Filter
                if (fields.isNotEmpty()) {
                    ScrollableTabRow(
                        selectedTabIndex = if (selectedFieldId == null) 0 else fields.indexOfFirst { it.id == selectedFieldId } + 1,
                        containerColor = CropGuardColors.Surface,
                        edgePadding = 16.dp,
                        divider = {},
                        indicator = {}
                    ) {
                        Tab(
                            selected = selectedFieldId == null,
                            onClick = { viewModel.setFieldFilter(null) },
                            text = { Text("All Fields", style = MaterialTheme.typography.labelMedium) }
                        )
                        fields.forEach { field ->
                            Tab(
                                selected = selectedFieldId == field.id,
                                onClick = { viewModel.setFieldFilter(field.id) },
                                text = { Text(field.name, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }
                }

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = CropGuardColors.Surface,
                    contentColor = CropGuardColors.Primary,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = CropGuardColors.Primary
                        )
                    }
                ) {
                    val tabs = listOf(
                        stringResource(R.string.history_filter_all),
                        stringResource(R.string.history_filter_diseased),
                        stringResource(R.string.history_filter_healthy)
                    )
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { viewModel.setTab(index) },
                            text = {
                                Text(
                                    text = title,
                                    style = if (selectedTab == index) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium
                                )
                            }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (selectedIds.size == 2) {
                ExtendedFloatingActionButton(
                    text = { Text("Compare Scans") },
                    icon = { Icon(androidx.compose.material.icons.Icons.Default.Compare, contentDescription = null) },
                    onClick = {
                        val ids = selectedIds.toList()
                        onNavigateToComparison(ids[0], ids[1])
                    },
                    containerColor = CropGuardColors.Primary,
                    contentColor = Color.White
                )
            }
        }
    ) { padding ->
        if (detections.isEmpty()) {
            EmptyHistory(padding, onNavigateToScanner)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp)
            ) {
                items(detections) { scan ->
                    val isSelected = selectedIds.contains(scan.id)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isSelected) CropGuardColors.Primary.copy(alpha = 0.1f) else Color.Transparent)
                    ) {
                        RecentScanRow(
                            scan = scan,
                            onClick = {
                                if (isSelectionMode) {
                                    viewModel.toggleSelection(scan.id)
                                } else {
                                    onNavigateToResult(scan.id)
                                }
                            }
                        )
                    }
                    Divider(color = CropGuardColors.Divider, thickness = 0.5.dp)
                }
            }
        }
    }
}

@Composable
fun EmptyHistory(padding: PaddingValues, onScanClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            stringResource(R.string.history_empty_title),
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.history_empty_body),
            style = MaterialTheme.typography.bodyLarge,
            color = CropGuardColors.OnBackgroundSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.height(32.dp))
        PrimaryButton(
            text = stringResource(R.string.history_scan_leaf),
            onClick = onScanClick
        )
    }
}
