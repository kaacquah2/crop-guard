package com.cropguard.ai.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.cropguard.ai.R

/**
 * A circular progress ring that represents the "Farm Health Score".
 * Animates from 0 to the target percentage.
 */
@Composable
fun FarmHealthRing(
    percentage: Float,
    modifier: Modifier = Modifier,
    size: Dp = 100.dp,
    strokeWidth: Dp = 10.dp
) {
    val context = LocalContext.current
    val animatable = remember { Animatable(0f) }

    LaunchedEffect(percentage) {
        animatable.animateTo(
            targetValue = percentage,
            animationSpec = tween(
                durationMillis = 1500,
                easing = FastOutSlowInEasing
            )
        )
    }

    val color = when {
        animatable.value >= 0.8f -> CropGuardColors.Healthy
        animatable.value >= 0.5f -> CropGuardColors.LowConfidence
        else -> CropGuardColors.DiseaseRed
    }

    val pct = (percentage * 100).toInt()

    Box(
        contentAlignment = Alignment.Center, 
        modifier = modifier
            .size(size)
            .semantics {
                contentDescription = context.getString(R.string.accessibility_farm_health_score, pct)
            }
    ) {
        Canvas(modifier = Modifier.size(size)) {
            // Background ring
            drawArc(
                color = Color.LightGray.copy(alpha = 0.3f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )
            // Animated progress ring
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = animatable.value * 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )
        }
        Text(
            text = "${(animatable.value * 100).toInt()}%",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            ),
            color = CropGuardColors.OnBackground
        )
    }
}
