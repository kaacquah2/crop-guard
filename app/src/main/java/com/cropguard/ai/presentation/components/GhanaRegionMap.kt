package com.cropguard.ai.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.cropguard.ai.presentation.screens.outbreakmap.OutbreakHotspot
import com.cropguard.ai.presentation.theme.CropGuardColors

@Composable
fun GhanaRegionMap(
    hotspots: List<OutbreakHotspot>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(CropGuardColors.Surface, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Ghana's approximate shape is a rectangle taller than wide
            // We define 16 regions as simplified polygons
            
            val regions = listOf(
                RegionData("Greater Accra", listOf(Offset(0.5f, 0.9f), Offset(0.7f, 0.9f), Offset(0.7f, 0.95f), Offset(0.5f, 0.95f))),
                RegionData("Central", listOf(Offset(0.3f, 0.85f), Offset(0.5f, 0.85f), Offset(0.5f, 0.95f), Offset(0.3f, 0.95f))),
                RegionData("Western", listOf(Offset(0.1f, 0.7f), Offset(0.3f, 0.7f), Offset(0.3f, 0.9f), Offset(0.1f, 0.9f))),
                RegionData("Ashanti", listOf(Offset(0.3f, 0.5f), Offset(0.6f, 0.5f), Offset(0.6f, 0.7f), Offset(0.3f, 0.7f))),
                RegionData("Eastern", listOf(Offset(0.6f, 0.6f), Offset(0.8f, 0.6f), Offset(0.8f, 0.8f), Offset(0.6f, 0.8f))),
                RegionData("Volta", listOf(Offset(0.8f, 0.5f), Offset(0.95f, 0.5f), Offset(0.95f, 0.9f), Offset(0.8f, 0.9f))),
                RegionData("Northern", listOf(Offset(0.3f, 0.1f), Offset(0.7f, 0.1f), Offset(0.8f, 0.3f), Offset(0.2f, 0.3f))),
                RegionData("Upper East", listOf(Offset(0.6f, 0.0f), Offset(0.9f, 0.0f), Offset(0.9f, 0.1f), Offset(0.6f, 0.1f))),
                RegionData("Upper West", listOf(Offset(0.1f, 0.0f), Offset(0.4f, 0.0f), Offset(0.4f, 0.15f), Offset(0.1f, 0.15f))),
                // ... other regions simplified
            )

            regions.forEach { region ->
                val path = Path().apply {
                    val first = region.points.first()
                    moveTo(first.x * w, first.y * h)
                    region.points.drop(1).forEach { p ->
                        lineTo(p.x * w, p.y * h)
                    }
                    close()
                }

                // Check if this region has a hotspot
                val hotspot = hotspots.find { it.title.contains(region.name, ignoreCase = true) }
                val fillColor = when (hotspot?.riskLevel) {
                    "High" -> CropGuardColors.DiseaseRed.copy(alpha = 0.6f)
                    "Medium" -> Color(0xFFFFA500).copy(alpha = 0.4f)
                    else -> CropGuardColors.Primary.copy(alpha = 0.1f)
                }

                drawPath(path, fillColor, style = Fill)
                drawPath(path, CropGuardColors.Border.copy(alpha = 0.5f), style = Stroke(width = 1.dp.toPx()))
            }
            
            // Draw points for specific hotspots
            hotspots.forEach { hotspot ->
                if (hotspot.avgLat != null && hotspot.avgLon != null) {
                    // Simple projection for Ghana (Lat 4.7-11.2, Lon -3.3-1.2)
                    val x = ((hotspot.avgLon!! + 3.3) / 4.5 * w).toFloat().coerceIn(0f, w)
                    val y = ((11.2 - hotspot.avgLat!!) / 6.5 * h).toFloat().coerceIn(0f, h)
                    
                    val color = when (hotspot.riskLevel) {
                        "High" -> CropGuardColors.DiseaseRed
                        "Medium" -> Color(0xFFFFA500)
                        else -> CropGuardColors.Primary
                    }
                    
                    drawCircle(color, 4.dp.toPx(), Offset(x, y))
                    drawCircle(color.copy(alpha = 0.3f), 8.dp.toPx(), Offset(x, y))
                }
            }
        }
    }
}

private data class RegionData(val name: String, val points: List<Offset>)
