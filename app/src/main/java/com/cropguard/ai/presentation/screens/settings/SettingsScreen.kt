package com.cropguard.ai.presentation.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.cropguard.ai.R
import com.cropguard.ai.presentation.components.SectionLabel
import com.cropguard.ai.presentation.theme.CropGuardColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavHostController,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val largeTextMode by viewModel.largeTextMode.collectAsState()
    val showConfidence by viewModel.showConfidence.collectAsState()
    val currentLanguage by viewModel.currentLanguage.collectAsState()
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val deleteError by viewModel.deleteError.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.settings_title), fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.settings_subtitle), style = MaterialTheme.typography.labelSmall, color = CropGuardColors.OnBackgroundSecondary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CropGuardColors.Surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            SettingsSection(stringResource(R.string.settings_display)) {
                SettingsActionRow(
                    label = stringResource(R.string.settings_language),
                    value = currentLanguage.displayName,
                    onClick = { showLanguageDialog = true }
                )
                SettingsToggleRow(
                    label = stringResource(R.string.settings_large_text),
                    checked = largeTextMode,
                    onCheckedChange = { viewModel.setLargeTextMode(it) }
                )
                SettingsToggleRow(
                    label = stringResource(R.string.settings_show_confidence),
                    checked = showConfidence,
                    onCheckedChange = { viewModel.setShowConfidence(it) }
                )
            }

            SettingsSection(stringResource(R.string.settings_model_data)) {
                SettingsInfoRow(
                    label = stringResource(R.string.settings_model_version),
                    value = stringResource(R.string.settings_model_value),
                    badge = stringResource(R.string.settings_model_status),
                    actionLabel = stringResource(R.string.settings_model_check),
                    onActionClick = { viewModel.checkForModelUpdates() }
                )
                SettingsInfoRow(
                    label = stringResource(R.string.settings_supported_crops),
                    value = stringResource(R.string.settings_crops_value)
                )
                SettingsActionRow(
                    label = stringResource(R.string.settings_clear_history),
                    color = CropGuardColors.DiseaseRed,
                    onClick = { showClearDialog = true }
                )
                SettingsActionRow(
                    label = "Delete Account",
                    color = CropGuardColors.DiseaseRed,
                    onClick = { showDeleteDialog = true }
                )
            }

            SettingsSection(stringResource(R.string.settings_about)) {
                SettingsInfoRow(
                    label = stringResource(R.string.settings_about_app),
                    value = stringResource(R.string.settings_about_value)
                )
                SettingsInfoRow(
                    label = stringResource(R.string.settings_disclaimer_label),
                    value = stringResource(R.string.settings_disclaimer)
                )
                SettingsActionRow(
                    label = stringResource(R.string.settings_privacy_policy),
                    onClick = { navController.navigate(com.cropguard.ai.presentation.navigation.NavRoute.PrivacyPolicy.route) }
                )
                SettingsActionRow(
                    label = stringResource(R.string.settings_terms_of_service),
                    onClick = { navController.navigate(com.cropguard.ai.presentation.navigation.NavRoute.TermsOfService.route) }
                )
            }

            Spacer(Modifier.height(32.dp))
        }
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(stringResource(R.string.settings_language_select), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    com.cropguard.ai.util.LanguageManager.Language.values().forEach { language ->
                        val isSelected = language == currentLanguage
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isSelected) CropGuardColors.Primary.copy(alpha = 0.1f) else Color.Transparent,
                                    androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    viewModel.setLanguage(language)
                                    showLanguageDialog = false
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = {
                                    viewModel.setLanguage(language)
                                    showLanguageDialog = false
                                }
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = language.displayName,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (isSelected) CropGuardColors.Primary else CropGuardColors.OnBackground,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            containerColor = CropGuardColors.Surface
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(stringResource(R.string.settings_clear_confirm_title)) },
            text = { Text(stringResource(R.string.settings_clear_confirm_body)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearHistory()
                    showClearDialog = false
                }) {
                    Text(stringResource(R.string.settings_clear_confirm_yes), color = CropGuardColors.DiseaseRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(stringResource(R.string.settings_clear_confirm_no))
                }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Account?", color = CropGuardColors.DiseaseRed) },
            text = { 
                Column {
                    Text("This will permanently delete your account and all cloud data. This action cannot be undone.")
                    if (deleteError != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(deleteError!!, color = CropGuardColors.DiseaseRed, style = MaterialTheme.typography.labelSmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteAccount {
                        showDeleteDialog = false
                        navController.navigate(com.cropguard.ai.presentation.navigation.NavRoute.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }) {
                    Text("Delete Permanently", color = CropGuardColors.DiseaseRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.padding(top = 24.dp)) {
        SectionLabel(title, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(Modifier.height(8.dp))
        Column(content = content)
    }
}

@Composable
fun SettingsToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = CropGuardColors.Primary, checkedTrackColor = CropGuardColors.HealthyBg)
        )
    }
    Divider(color = CropGuardColors.Divider, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))
}

// ... updating helper rows ...

@Composable
fun SettingsInfoRow(
    label: String, 
    value: String, 
    badge: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, style = MaterialTheme.typography.bodyLarge)
                if (badge != null) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .background(CropGuardColors.HealthyBg, RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(badge, style = MaterialTheme.typography.labelSmall, color = CropGuardColors.HealthyBadgeText)
                    }
                }
            }
            if (actionLabel != null && onActionClick != null) {
                TextButton(onClick = onActionClick) {
                    Text(actionLabel, style = MaterialTheme.typography.labelLarge, color = CropGuardColors.Primary)
                }
            }
        }
        Text(value, style = MaterialTheme.typography.bodyMedium, color = CropGuardColors.OnBackgroundSecondary)
    }
    Divider(color = CropGuardColors.Divider, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))
}

@Composable
fun SettingsActionRow(
    label: String, 
    value: String? = null,
    color: Color = CropGuardColors.OnBackground, 
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(label, style = MaterialTheme.typography.bodyLarge, color = color)
            if (value != null) {
                Text(value, style = MaterialTheme.typography.bodyMedium, color = CropGuardColors.OnBackgroundSecondary)
            }
        }
        Icon(
            imageVector = Icons.Default.ChevronRight, 
            contentDescription = stringResource(R.string.accessibility_expand), 
            tint = CropGuardColors.OnBackgroundSecondary
        )
    }
    Divider(color = CropGuardColors.Divider, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))
}
