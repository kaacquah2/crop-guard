package com.cropguard.ai.presentation.screens.calendar

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.cropguard.ai.domain.model.Field
import com.cropguard.ai.presentation.components.CropGuardCard
import com.cropguard.ai.presentation.theme.CropGuardColors
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onBack: () -> Unit,
    viewModel: CalendarViewModel = hiltViewModel()
) {
    val fields by viewModel.fields.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Planting Calendar", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CropGuardColors.Surface)
            )
        }
    ) { padding ->
        if (fields.isEmpty()) {
            EmptyCalendar(padding)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(fields) { field ->
                    CalendarFieldRow(field = field, onUpdateDate = { viewModel.updatePlantingDate(field, it) })
                }
            }
        }
    }
}

@Composable
fun CalendarFieldRow(field: Field, onUpdateDate: (Long) -> Unit) {
    var showDatePicker by remember { mutableStateOf(false) }

    CropGuardCard {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Eco, contentDescription = null, tint = CropGuardColors.Healthy)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(field.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(field.cropType, style = MaterialTheme.typography.labelSmall, color = CropGuardColors.OnBackgroundSecondary)
                }
            }
            
            Spacer(Modifier.height(16.dp))
            
            if (field.plantingDate == null) {
                Button(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CropGuardColors.SurfaceVariant)
                ) {
                    Text("Set Planting Date", color = CropGuardColors.Primary)
                }
            } else {
                val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(field.plantingDate))
                val daysRemaining = field.getDaysRemaining() ?: 0
                val progress = 1f - (daysRemaining.toFloat() / field.getHarvestDurationDays())
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Planted on", style = MaterialTheme.typography.labelSmall, color = CropGuardColors.OnBackgroundSecondary)
                        Text(dateStr, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Harvest in", style = MaterialTheme.typography.labelSmall, color = CropGuardColors.OnBackgroundSecondary)
                        Text("$daysRemaining days", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = CropGuardColors.Primary)
                    }
                }
                
                Spacer(Modifier.height(12.dp))
                
                LinearProgressIndicator(
                    progress = progress.coerceIn(0f, 1f),
                    modifier = Modifier.fillMaxWidth().height(8.dp).androidx.compose.ui.draw.clip(androidx.compose.foundation.shape.RoundedCornerShape(4.dp)),
                    color = CropGuardColors.Primary,
                    trackColor = CropGuardColors.SurfaceVariant
                )
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { onUpdateDate(it) }
                    showDatePicker = false
                }) {
                    Text("Confirm")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
fun EmptyCalendar(padding: PaddingValues) {
    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(100.dp), tint = CropGuardColors.SurfaceVariant)
        Spacer(Modifier.height(16.dp))
        Text("Calendar is empty", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Add fields and set planting dates to track your harvest schedule.", textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = CropGuardColors.OnBackgroundSecondary)
    }
}
