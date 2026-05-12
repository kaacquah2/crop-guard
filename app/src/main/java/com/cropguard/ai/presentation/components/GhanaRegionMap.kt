package com.cropguard.ai.presentation.components

import android.preference.PreferenceManager
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.cropguard.ai.presentation.screens.outbreakmap.OutbreakHotspot
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@Composable
fun GhanaRegionMap(
    hotspots: List<OutbreakHotspot>,
    modifier: Modifier = Modifier,
    selectedRegion: String? = null,
    onRegionSelected: (String) -> Unit = {}
) {
    val context = LocalContext.current
    
    // Initialize osmdroid configuration
    val prefs = PreferenceManager.getDefaultSharedPreferences(context)
    Configuration.getInstance().load(context, prefs)
    
    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(6.0)
            controller.setCenter(GeoPoint(7.9465, -1.0232)) // Center of Ghana
        }
    }

    DisposableEffect(mapView) {
        onDispose {
            mapView.onDetach()
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
    ) {
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize(),
            update = { view ->
                view.overlays.clear()
                hotspots.forEach { hotspot ->
                    if (hotspot.avgLat != null && hotspot.avgLon != null) {
                        val marker = Marker(view).apply {
                            position = GeoPoint(hotspot.avgLat, hotspot.avgLon)
                            title = hotspot.title
                            snippet = "${hotspot.affectedCount} cases | Risk: ${hotspot.riskLevel}"
                            setOnMarkerClickListener { _, _ ->
                                onRegionSelected(hotspot.title.split(":").firstOrNull()?.trim() ?: hotspot.title)
                                true
                            }
                        }
                        view.overlays.add(marker)
                    }
                }
                view.invalidate()
            }
        )
    }
}
