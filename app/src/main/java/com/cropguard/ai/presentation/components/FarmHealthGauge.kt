package com.cropguard.ai.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.cropguard.ai.R
import com.cropguard.ai.presentation.theme.CropGuardColors

import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

private const val RING_DP = 72f

/**
 * Farm health: score out of 100, horizontal bar, circular ring (mock-aligned), and attention subtitle.
 */
@Composable
fun FarmHealthGauge(
    healthPercent: Int?,
    attentionCount: Int,
    modifier: Modifier = Modifier
) {
    val pct = (healthPercent ?: 0).coerceIn(0, 100)
    val frac = pct / 100f
    val track = CropGuardColors.Border.copy(alpha = 0.35f)
    val progressColor = when {
        healthPercent == null -> CropGuardColors.Muted
        pct >= 70 -> CropGuardColors.GreenXL
        pct >= 40 -> CropGuardColors.Warning
        else -> CropGuardColors.Error
    }
    val healthScoreText = stringResource(R.string.accessibility_farm_health_score, pct)

    Column(modifier = modifier
        .fillMaxWidth()
        .semantics(mergeDescendants = true) {
            contentDescription = healthScoreText
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = if (healthPercent != null) "$pct" else "—",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CropGuardColors.GreenXL
                    )
                    Text(
                        text = "/100",
                        style = MaterialTheme.typography.titleMedium,
                        color = CropGuardColors.Muted,
                        modifier = Modifier.alignByBaseline()
                    )
                }
                Text(
                    text = when {
                        healthPercent == null -> stringResource(R.string.home_farm_health_empty)
                        attentionCount <= 0 -> stringResource(R.string.home_farm_health_subtitle_good)
                        else -> stringResource(R.string.home_farm_health_subtitle_attention, attentionCount)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = CropGuardColors.Muted,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(RING_DP.dp)
            ) {
                val sweepFrac = if (healthPercent != null) frac else 0f
                Canvas(modifier = Modifier.size(RING_DP.dp)) {
                    val stroke = 8.dp.toPx()
                    drawArc(
                        color = track,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    if (healthPercent != null) {
                        drawArc(
                            color = progressColor,
                            startAngle = -90f,
                            sweepAngle = 360f * sweepFrac,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                }
                Text(
                    text = if (healthPercent != null) "$pct%" else "—",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (healthPercent != null) CropGuardColors.GreenXL else CropGuardColors.Muted
                )
            }
        }
        LinearProgressIndicator(
            progress = { if (healthPercent != null) frac else 0f },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
            color = progressColor,
            trackColor = CropGuardColors.Surface,
        )
    }
}
