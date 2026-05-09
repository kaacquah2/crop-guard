package com.cropguard.ai.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.cropguard.ai.R
import com.cropguard.ai.presentation.theme.CropGuardColors
import kotlin.math.roundToInt

@Composable
fun ConfidenceBar(
    confidence: Float,
    color: Color,
    modifier: Modifier = Modifier,
    showLabel: Boolean = true
) {
    val context = LocalContext.current
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }

    val animatedProgress by animateFloatAsState(
        targetValue = if (started) confidence else 0f,
        animationSpec = tween(durationMillis = 600),
        label = "confidence"
    )

    val pct = (confidence * 100).roundToInt()

    Column(modifier = modifier.semantics {
        contentDescription = context.getString(R.string.accessibility_confidence_bar, pct)
    }) {
        if (showLabel) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AI confidence",
                    style = MaterialTheme.typography.labelMedium,
                    color = CropGuardColors.OnBackgroundSecondary
                )
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.titleSmall,
                    color = color
                )
            }
            Spacer(Modifier.height(4.dp))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(Color(0xFFE0E0E0))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(99.dp))
                    .background(color)
            )
        }
    }
}
