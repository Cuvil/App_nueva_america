package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.IncidentType
import com.example.data.model.TransportRoute
import com.example.data.model.VehicleLocationUpdate
import com.example.ui.components.IncidentReportDialog
import com.example.ui.components.MapViewContainer
import com.example.ui.components.VehicleInfoCard
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryBlue
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassengerHomeScreen(
    viewModel: AppViewModel,
    onNavigateToFavorites: () -> Unit,
    onNavigateToIncidents: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeVehicles by viewModel.filteredVehicles.collectAsState()
    val routes by viewModel.routes.collectAsState()
    val selectedRoute by viewModel.selectedRouteFilter.collectAsState()
    val selectedVehicle by viewModel.selectedVehicle.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val incidents by viewModel.incidentReports.collectAsState()

    var showIncidentDialogForVehicle by remember { mutableStateOf<VehicleLocationUpdate?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Interactive Map Canvas
            MapViewContainer(
                userLat = -12.083112,
                userLng = -77.034509,
                activeVehicles = activeVehicles,
                selectedRoute = selectedRoute,
                selectedVehicle = selectedVehicle,
                onVehicleClick = { vehicle -> viewModel.selectVehicle(vehicle) },
                onStopClick = { }
            )

            // Top Floating Search Bar and Route Filters
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .align(Alignment.TopCenter)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Buscar",
                            tint = PrimaryBlue
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.searchQuery.value = it },
                            placeholder = { Text("Buscar ruta, conductor o unidad...", fontSize = 13.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("search_route_input"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent
                            )
                        )

                        // Favorites Shortcut Button
                        IconButton(
                            onClick = onNavigateToFavorites,
                            modifier = Modifier.testTag("nav_favorites_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Paraderos Favoritos",
                                tint = SecondaryBlue
                            )
                        }

                        // Incidents Badge Shortcut Button
                        IconButton(
                            onClick = onNavigateToIncidents,
                            modifier = Modifier.testTag("nav_incidents_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (incidents.isNotEmpty()) {
                                        Badge { Text("${incidents.size}") }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Reportes de Incidencias",
                                    tint = StatusRed
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Route Filter Pills
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    item {
                        RouteFilterChip(
                            label = "Todas las Rutas",
                            isSelected = selectedRoute == null,
                            onClick = { viewModel.setRouteFilter(null) }
                        )
                    }
                    items(routes) { route ->
                        RouteFilterChip(
                            label = "${route.code} (${route.stops.size} Paraderos)",
                            isSelected = selectedRoute?.id == route.id,
                            onClick = { viewModel.setRouteFilter(route) }
                        )
                    }
                }
            }

            // Bottom Selected Vehicle Card or Quick Buses Carousel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            ) {
                if (selectedVehicle != null) {
                    VehicleInfoCard(
                        vehicle = selectedVehicle!!,
                        onClose = { viewModel.selectVehicle(null) },
                        onReportIncident = { vehicle -> showIncidentDialogForVehicle = vehicle }
                    )
                } else {
                    // Quick Active Buses Carousel at Bottom
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    ) {
                        Text(
                            text = "Buses en tiempo real cerca a ti",
                            color = PrimaryBlue,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(activeVehicles) { vehicle ->
                                ActiveBusMiniCard(
                                    vehicle = vehicle,
                                    onClick = { viewModel.selectVehicle(vehicle) }
                                )
                            }
                        }
                    }
                }
            }

            // Incident Dialog
            showIncidentDialogForVehicle?.let { vehicle ->
                IncidentReportDialog(
                    vehicleUnit = vehicle.unitNumber,
                    onDismiss = { showIncidentDialogForVehicle = null },
                    onSubmit = { type, desc ->
                        viewModel.reportIncident(vehicle.unitNumber, type, desc, vehicle.latitude, vehicle.longitude)
                        showIncidentDialogForVehicle = null
                    }
                )
            }
        }
    }
}

@Composable
fun RouteFilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) PrimaryBlue else Color.White,
        shadowElevation = 4.dp
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.White else TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun ActiveBusMiniCard(
    vehicle: VehicleLocationUpdate,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier
            .width(220.dp)
            .testTag("bus_mini_card_${vehicle.unitNumber}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(PrimaryBlue.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsBus,
                            contentDescription = null,
                            tint = PrimaryBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = vehicle.unitNumber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = PrimaryBlue
                ) {
                    Text(
                        text = vehicle.routeCode,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Navigation,
                    contentDescription = null,
                    tint = SecondaryBlue,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Sentido ${vehicle.direction.label} • ${vehicle.speedKmh} km/h",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Llegada estimada",
                    fontSize = 10.sp,
                    color = TextSecondary
                )
                Text(
                    text = "~ ${vehicle.nextStopEtaMin} min",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = StatusGreen
                )
            }
        }
    }
}
