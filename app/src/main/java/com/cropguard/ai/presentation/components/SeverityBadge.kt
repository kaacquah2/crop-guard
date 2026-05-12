package com.cropguard.ai.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cropguard.ai.presentation.theme.CropGuardColors
import com.cropguard.ai.presentation.theme.CropGuardShapes

@Composable
fun SeverityBadge(
    severity: String,
    modifier: Modifier = Modifier
) {
    val (containerColor, contentColor) = when (severity.lowercase()) {
        "healthy" -> CropGuardColors.Primary to Color.White
        "early" -> CropGuardColors.SeverityEarly to Color.White
        "moderate" -> CropGuardColors.SeverityModerate to Color.White
        "severe" -> CropGuardColors.SeveritySevere to Color.White
        "warning" -> CropGuardColors.Warning to Color.Black
        else -> CropGuardColors.SurfaceVariant to CropGuardColors.OnBackground
    }
    Text(
        text = severity,
        style = MaterialTheme.typography.labelSmall,
        color = contentColor,
        modifier = modifier
            .background(containerColor, CropGuardShapes.small)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}
