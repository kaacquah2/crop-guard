package com.cropguard.ai.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.cropguard.ai.presentation.theme.CropGuardColors
import androidx.compose.ui.res.stringResource
import com.cropguard.ai.R

enum class BadgeStatus { HEALTHY, DISEASED, UNCERTAIN }

@Composable
fun StatusBadge(status: BadgeStatus, modifier: Modifier = Modifier) {
    val (bg, textColor, label) = when (status) {
        BadgeStatus.HEALTHY -> Triple(
            CropGuardColors.HealthyBgLight, 
            CropGuardColors.Healthy, 
            stringResource(R.string.result_healthy_badge)
        )
        BadgeStatus.DISEASED -> Triple(
            CropGuardColors.DiseaseBgLight, 
            CropGuardColors.DiseaseRed, 
            stringResource(R.string.result_disease_badge)
        )
        BadgeStatus.UNCERTAIN -> Triple(
            CropGuardColors.LowConfidenceBgLight, 
            CropGuardColors.LowConfidence, 
            stringResource(R.string.result_low_conf_badge)
        )
    }
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = textColor,
        modifier = modifier
            .clip(RoundedCornerShape(99.dp))
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 2.dp)
            .semantics { contentDescription = label }
    )
}
