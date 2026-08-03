package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryBlue
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusYellow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AppViewModel

@Composable
fun AdminDashboardScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    val stats by viewModel.adminStats.collectAsState()
    val drivers by viewModel.drivers.collectAsState()
    val vehicles by viewModel.vehicles.collectAsState()
    val routes by viewModel.routes.collectAsState()
    val incidents by viewModel.incidentReports.collectAsState()

    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Choferes", "Vehículos", "Rutas", "Incidencias", "Ajustes")

    var showAddDriverDialog by remember { mutableStateOf(false) }
    var showAddVehicleDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF8FAFC))
        ) {
            // Admin Top Header
            Surface(
                color = PrimaryBlue,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Panel de Control Administrativo",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        text = "Nueva América - Gestión Global",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Metrics Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminStatBadge(
                            title = "Vehículos",
                            value = "${stats.activeVehiclesCount}",
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatBadge(
                            title = "Choferes",
                            value = "${drivers.size}",
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatBadge(
                            title = "Pasajeros",
                            value = "${stats.registeredUsersCount}",
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatBadge(
                            title = "Km Hoy",
                            value = "${stats.totalKilometersToday}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Tab Bar
            ScrollableTabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = Color.White,
                contentColor = PrimaryBlue,
                edgePadding = 16.dp
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = (selectedTabIndex == index),
                        onClick = { selectedTabIndex = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }

            // Tab Contents
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                when (selectedTabIndex) {
                    0 -> DriversManagementTab(
                        drivers = drivers,
                        onAddDriverClick = { showAddDriverDialog = true },
                        onToggleActive = { viewModel.toggleDriverActive(it) },
                        onDeleteDriver = { viewModel.deleteDriver(it) }
                    )
                    1 -> VehiclesManagementTab(
                        vehicles = vehicles,
                        onAddVehicleClick = { showAddVehicleDialog = true }
                    )
                    2 -> RoutesManagementTab(routes = routes)
                    3 -> IncidentsManagementTab(
                        incidents = incidents,
                        onResolve = { viewModel.resolveIncident(it) }
                    )
                    4 -> SystemSettingsTab()
                }
            }

            // Dialogs
            if (showAddDriverDialog) {
                AddDriverDialog(
                    onDismiss = { showAddDriverDialog = false },
                    onSubmit = { name, email, phone ->
                        viewModel.addDriver(name, email, phone)
                        showAddDriverDialog = false
                    }
                )
            }

            if (showAddVehicleDialog) {
                AddVehicleDialog(
                    onDismiss = { showAddVehicleDialog = false },
                    onSubmit = { unit, plate, model, cap ->
                        viewModel.addVehicle(unit, plate, model, cap)
                        showAddVehicleDialog = false
                    }
                )
            }
        }
    }
}

@Composable
fun AdminStatBadge(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.15f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(text = title, fontSize = 10.sp, color = Color.White.copy(alpha = 0.8f))
        }
    }
}

@Composable
fun DriversManagementTab(
    drivers: List<com.example.data.model.User>,
    onAddDriverClick: () -> Unit,
    onToggleActive: (String) -> Unit,
    onDeleteDriver: (String) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Choferes Registrados", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Button(
                onClick = onAddDriverClick,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                modifier = Modifier.testTag("add_driver_button")
            ) {
                Icon(imageVector = Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Nuevo Chofer", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(drivers) { driver ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = driver.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = driver.email, fontSize = 12.sp, color = TextSecondary)
                            Text(text = driver.phone, fontSize = 11.sp, color = TextSecondary)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (driver.isActive) StatusGreen.copy(alpha = 0.15f) else StatusRed.copy(alpha = 0.15f),
                                modifier = Modifier.clickable { onToggleActive(driver.id) }
                            ) {
                                Text(
                                    text = if (driver.isActive) "ACTIVO" else "INACTIVO",
                                    color = if (driver.isActive) StatusGreen else StatusRed,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            IconButton(onClick = { onDeleteDriver(driver.id) }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Eliminar", tint = StatusRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VehiclesManagementTab(
    vehicles: List<com.example.data.model.Vehicle>,
    onAddVehicleClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Flota de Vehículos", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Button(
                onClick = onAddVehicleClick,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                modifier = Modifier.testTag("add_vehicle_button")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Registrar Bus", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(vehicles) { vehicle ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "${vehicle.unitNumber} (${vehicle.plateNumber})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = "Modelo: ${vehicle.modelName} • ${vehicle.capacity} Pasajeros", fontSize = 12.sp, color = TextSecondary)
                            Text(
                                text = if (vehicle.isAssigned) "Chofer Asignado: ${vehicle.assignedDriverName}" else "Sin Chofer Asignado",
                                fontSize = 11.sp,
                                color = if (vehicle.isAssigned) SecondaryBlue else StatusYellow
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoutesManagementTab(routes: List<com.example.data.model.TransportRoute>) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(routes) { route ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = RoundedCornerShape(6.dp), color = PrimaryBlue) {
                            Text(
                                text = route.code,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = route.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "${route.stops.size} Paraderos oficiales configurados en la ruta", fontSize = 12.sp, color = TextSecondary)
                }
            }
        }
    }
}

@Composable
fun IncidentsManagementTab(
    incidents: List<com.example.data.model.IncidentReport>,
    onResolve: (String) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(incidents) { incident ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "${incident.type.label} - ${incident.vehicleUnit}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (incident.isResolved) StatusGreen.copy(alpha = 0.15f) else StatusRed.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = if (incident.isResolved) "RESUELTO" else "PENDIENTE",
                                color = if (incident.isResolved) StatusGreen else StatusRed,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = incident.description, fontSize = 12.sp, color = TextSecondary)
                    Text(text = "Reportado por: ${incident.reporterName}", fontSize = 11.sp, color = PrimaryBlue)

                    if (!incident.isResolved) {
                        Spacer(modifier = Modifier.height(10.dp))
                        TextButton(onClick = { onResolve(incident.id) }) {
                            Text("Marcar como Resuelto")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SystemSettingsTab() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Parámetros Globales del GPS", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Intervalo de transmisión Chofer: 3 segundos", fontSize = 12.sp)
                Text(text = "Radio de Notificación a Pasajero: 500 metros", fontSize = 12.sp)
                Text(text = "Servicio de Autenticación: Supabase Auth / Google OAuth", fontSize = 12.sp)
                Text(text = "Base de datos Backend: PostgreSQL + PostGIS", fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun AddDriverDialog(onDismiss: () -> Unit, onSubmit: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar Nuevo Chofer", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre Completo") })
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Correo Electrónico") })
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Teléfono") })
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotEmpty()) onSubmit(name, email, phone) }) {
                Text("Guardar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
fun AddVehicleDialog(onDismiss: () -> Unit, onSubmit: (String, String, String, Int) -> Unit) {
    var unit by remember { mutableStateOf("") }
    var plate by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar Nuevo Vehículo", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Número de Unidad (ej. Unidad 50)") })
                OutlinedTextField(value = plate, onValueChange = { plate = it }, label = { Text("Placa (ej. F7G-890)") })
                OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("Modelo de Bus") })
            }
        },
        confirmButton = {
            Button(onClick = { if (unit.isNotEmpty()) onSubmit(unit, plate, model, 45) }) {
                Text("Guardar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
