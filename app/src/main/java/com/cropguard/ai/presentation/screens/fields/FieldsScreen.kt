package com.cropguard.ai.presentation.screens.fields

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.cropguard.ai.domain.model.Field
import com.cropguard.ai.presentation.components.CropGuardCard
import com.cropguard.ai.presentation.components.PrimaryButton
import com.cropguard.ai.presentation.theme.CropGuardColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FieldsScreen(
    onBack: () -> Unit,
    viewModel: FieldsViewModel = hiltViewModel()
) {
    val fields by viewModel.fields.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Fields", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CropGuardColors.Surface)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = CropGuardColors.Primary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Field")
            }
        }
    ) { padding ->
        if (fields.isEmpty()) {
            EmptyFields(padding) { showAddDialog = true }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(fields) { field ->
                    FieldRow(field = field, onDelete = { viewModel.deleteField(field) })
                }
            }
        }
    }

    if (showAddDialog) {
        AddFieldDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, type, size ->
                viewModel.addField(name, type, size)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun FieldRow(field: Field, onDelete: () -> Unit) {
    CropGuardCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Landscape,
                contentDescription = null,
                tint = CropGuardColors.Primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(field.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${field.cropType} • ${field.sizeHectares} Hectares", style = MaterialTheme.typography.bodySmall, color = CropGuardColors.OnBackgroundSecondary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CropGuardColors.Muted)
            }
        }
    }
}

@Composable
fun EmptyFields(padding: PaddingValues, onAddClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Landscape, contentDescription = null, modifier = Modifier.size(100.dp), tint = CropGuardColors.SurfaceVariant)
        Spacer(Modifier.height(16.dp))
        Text("No fields added yet", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Add your fields to track health and harvest schedules.", textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = CropGuardColors.OnBackgroundSecondary)
        Spacer(Modifier.height(32.dp))
        PrimaryButton(text = "Add First Field", onClick = onAddClick)
    }
}

@Composable
fun AddFieldDialog(onDismiss: () -> Unit, onConfirm: (String, String, Double) -> Unit) {
    var name by remember { mutableStateOf("") }
    var cropType by remember { mutableStateOf("Maize") }
    var size by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Field", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Field Name (e.g. Back plot)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = cropType, onValueChange = { cropType = it }, label = { Text("Crop Type") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = size, onValueChange = { size = it }, label = { Text("Size (Hectares)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name, cropType, size.toDoubleOrNull() ?: 1.0) }) {
                Text("Add", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
