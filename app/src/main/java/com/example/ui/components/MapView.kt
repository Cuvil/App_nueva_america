package com.example.ui.components

import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.preference.PreferenceManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Traffic
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.BusStop
import com.example.data.model.Direction
import com.example.data.model.TransportRoute
import com.example.data.model.VehicleLocationUpdate
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryBlue
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusYellow
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView as OsmMapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

@Composable
fun MapViewContainer(
    modifier: Modifier = Modifier,
    userLat: Double = -12.083112,
    userLng: Double = -77.034509,
    activeVehicles: List<VehicleLocationUpdate>,
    selectedRoute: TransportRoute?,
    selectedVehicle: VehicleLocationUpdate?,
    onVehicleClick: (VehicleLocationUpdate) -> Unit,
    onStopClick: (BusStop) -> Unit
) {
    val context = LocalContext.current
    var isTrafficEnabled by remember { mutableStateOf(false) }
    var mapViewInstance by remember { mutableStateOf<OsmMapView?>(null) }

    // Initialize osmdroid configuration
    DisposableEffect(Unit) {
        Configuration.getInstance().load(context, PreferenceManager.getDefaultSharedPreferences(context))
        Configuration.getInstance().userAgentValue = context.packageName
        onDispose { }
    }

    Box(modifier = modifier.fillMaxSize().testTag("interactive_map_view")) {
        AndroidView(
            factory = { ctx ->
                OsmMapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                    controller.setZoom(14.5)
                    controller.setCenter(GeoPoint(userLat, userLng))
                    mapViewInstance = this
                }
            },
            update = { mapView ->
                mapView.overlays.clear()

                // 1. Draw User Location Marker
                val userMarker = Marker(mapView).apply {
                    position = GeoPoint(userLat, userLng)
                    title = "Tu ubicación"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                mapView.overlays.add(userMarker)

                // 2. Draw Selected Route Polyline & Stops
                selectedRoute?.let { route ->
                    val polyline = Polyline(mapView).apply {
                        val geoPoints = route.pathCoordinates.map { GeoPoint(it.first, it.second) }
                        setPoints(geoPoints)
                        outlinePaint.color = AndroidColor.parseColor(route.colorHex)
                        outlinePaint.strokeWidth = 10f
                        outlinePaint.strokeCap = Paint.Cap.ROUND
                    }
                    mapView.overlays.add(polyline)

                    // Draw Bus Stops
                    route.stops.forEach { stop ->
                        val stopMarker = Marker(mapView).apply {
                            position = GeoPoint(stop.latitude, stop.longitude)
                            title = stop.name
                            snippet = "Paradero ${stop.orderIndex} - ${route.code}"
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                            setOnMarkerClickListener { _, _ ->
                                onStopClick(stop)
                                true
                            }
                        }
                        mapView.overlays.add(stopMarker)
                    }
                }

                // 3. Draw Active Vehicles
                activeVehicles.forEach { vehicle ->
                    val vehicleMarker = Marker(mapView).apply {
                        position = GeoPoint(vehicle.latitude, vehicle.longitude)
                        title = "${vehicle.unitNumber} (${vehicle.routeCode})"
                        snippet = "Chofer: ${vehicle.driverName}\nVelocidad: ${vehicle.speedKmh} km/h\nSentido: ${vehicle.direction.label}"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        setOnMarkerClickListener { _, _ ->
                            onVehicleClick(vehicle)
                            true
                        }
                    }
                    mapView.overlays.add(vehicleMarker)
                }

                // Center on selected vehicle if clicked
                selectedVehicle?.let { v ->
                    mapView.controller.animateTo(GeoPoint(v.latitude, v.longitude))
                }

                mapView.invalidate()
            },
            modifier = Modifier.fillMaxSize()
        )

        // Overlay Map Controls
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp),
            horizontalAlignment = Alignment.End
        ) {
            // Traffic Toggle Button
            FloatingActionButton(
                onClick = { isTrafficEnabled = !isTrafficEnabled },
                containerColor = if (isTrafficEnabled) StatusYellow else Color.White,
                contentColor = if (isTrafficEnabled) Color.White else PrimaryBlue,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("toggle_traffic_button"),
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.Traffic,
                    contentDescription = "Tráfico en tiempo real",
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Zoom In
            FloatingActionButton(
                onClick = { mapViewInstance?.controller?.zoomIn() },
                containerColor = Color.White,
                contentColor = PrimaryBlue,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("zoom_in_button"),
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.ZoomIn,
                    contentDescription = "Acercar mapa",
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Zoom Out
            FloatingActionButton(
                onClick = { mapViewInstance?.controller?.zoomOut() },
                containerColor = Color.White,
                contentColor = PrimaryBlue,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("zoom_out_button"),
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.ZoomOut,
                    contentDescription = "Alejar mapa",
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Re-center on User Location
            FloatingActionButton(
                onClick = {
                    mapViewInstance?.controller?.animateTo(GeoPoint(userLat, userLng))
                },
                containerColor = PrimaryBlue,
                contentColor = Color.White,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("recenter_user_button"),
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = "Mi ubicación",
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Active Status Badge Banner at Top Left
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            color = PrimaryBlue,
            tonalElevation = 6.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(StatusGreen)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${activeVehicles.size} Unidades Activas",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
