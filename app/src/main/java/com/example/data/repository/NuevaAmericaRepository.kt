package com.example.data.repository

import com.example.data.local.FavoriteDao
import com.example.data.local.FavoriteStopEntity
import com.example.data.local.IncidentDao
import com.example.data.local.IncidentEntity
import com.example.data.local.LocationDao
import com.example.data.local.LocationHistoryEntity
import com.example.data.model.AdminDashboardStats
import com.example.data.model.BusStop
import com.example.data.model.Direction
import com.example.data.model.DriverStatus
import com.example.data.model.IncidentReport
import com.example.data.model.IncidentType
import com.example.data.model.TransportRoute
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.data.model.Vehicle
import com.example.data.model.VehicleLocationUpdate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.UUID

class NuevaAmericaRepository(
    private val locationDao: LocationDao,
    private val favoriteDao: FavoriteDao,
    private val incidentDao: IncidentDao
) {
    private val repositoryScope = CoroutineScope(Dispatchers.IO)

    // Current Session State
    private val _currentUser = MutableStateFlow<User?>(
        User(
            id = "user_demo_1",
            name = "Pasajero Demostración",
            email = "pasajero@nuevaamerica.pe",
            phone = "+51 987 654 321",
            role = UserRole.PASSENGER
        )
    )
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // Routes List
    private val _routes = MutableStateFlow<List<TransportRoute>>(emptyList())
    val routes: StateFlow<List<TransportRoute>> = _routes.asStateFlow()

    // Active Vehicles Location Updates
    private val _activeVehicles = MutableStateFlow<List<VehicleLocationUpdate>>(emptyList())
    val activeVehicles: StateFlow<List<VehicleLocationUpdate>> = _activeVehicles.asStateFlow()

    // Registered Drivers List (Admin Management)
    private val _drivers = MutableStateFlow<List<User>>(emptyList())
    val drivers: StateFlow<List<User>> = _drivers.asStateFlow()

    // Vehicles List (Admin Management)
    private val _vehicles = MutableStateFlow<List<Vehicle>>(emptyList())
    val vehicles: StateFlow<List<Vehicle>> = _vehicles.asStateFlow()

    // Admin Stats
    private val _adminStats = MutableStateFlow(
        AdminDashboardStats(
            activeVehiclesCount = 8,
            connectedDriversCount = 8,
            registeredUsersCount = 1420,
            totalKilometersToday = 1845.5,
            pendingIncidentsCount = 2
        )
    )
    val adminStats: StateFlow<AdminDashboardStats> = _adminStats.asStateFlow()

    // System Parameters
    val trackingIntervalSeconds = MutableStateFlow(3)
    val alertRadiusMeters = MutableStateFlow(500)

    init {
        seedInitialData()
        startSimulationEngine()
    }

    private fun seedInitialData() {
        // Sample Route 101: Nueva América - Ruta Brasil / Arequipa (Lima, Perú)
        val route101Coords = listOf(
            Pair(-12.046374, -77.042793), // Plaza San Martín / Cercado
            Pair(-12.062153, -77.037128), // Av. Arequipa Cdra 5
            Pair(-12.083112, -77.034509), // Av. Arequipa / Javier Prado
            Pair(-12.105423, -77.029811), // Miraflores / Ovalo Gutierrez
            Pair(-12.121340, -77.030100)  // Parque Kennedy
        )

        val route101Stops = listOf(
            BusStop("stop_1", "route_101", "Paradero Central Plaza San Martín", -12.046374, -77.042793, 1),
            BusStop("stop_2", "route_101", "Paradero Av. Arequipa / México", -12.062153, -77.037128, 2),
            BusStop("stop_3", "route_101", "Paradero Av. Arequipa / Javier Prado", -12.083112, -77.034509, 3),
            BusStop("stop_4", "route_101", "Paradero Miraflores / Angamos", -12.105423, -77.029811, 4),
            BusStop("stop_5", "route_101", "Paradero Final Parque Kennedy", -12.121340, -77.030100, 5)
        )

        val route102Coords = listOf(
            Pair(-12.054320, -77.085112), // San Miguel / Faucett
            Pair(-12.071230, -77.068900), // Av. Brasil / La Marina
            Pair(-12.085430, -77.051200), // Av. Brasil / San Felipe
            Pair(-12.098700, -77.034100)  // San Isidro / Corpac
        )

        val route102Stops = listOf(
            BusStop("stop_102_1", "route_102", "Paradero Faucett / La Marina", -12.054320, -77.085112, 1),
            BusStop("stop_102_2", "route_102", "Paradero Av. Brasil / La Marina", -12.071230, -77.068900, 2),
            BusStop("stop_102_3", "route_102", "Paradero Av. Brasil / Hosp. Del Niño", -12.085430, -77.051200, 3)
        )

        _routes.value = listOf(
            TransportRoute("route_101", "R-101", "Ruta 101 - Expreso Arequipa / Miraflores", "#0D47A1", route101Coords, route101Stops),
            TransportRoute("route_102", "R-102", "Ruta 102 - Troncal Brasil / San Isidro", "#1E88E5", route102Coords, route102Stops)
        )

        _drivers.value = listOf(
            User("d1", "Carlos Mendoza", "carlos.mendoza@nuevaamerica.pe", "+51 912 345 678", UserRole.DRIVER),
            User("d2", "Jorge Quispe", "jorge.quispe@nuevaamerica.pe", "+51 923 456 789", UserRole.DRIVER),
            User("d3", "Manuel Flores", "manuel.flores@nuevaamerica.pe", "+51 934 567 890", UserRole.DRIVER),
            User("d4", "Roberto Ramos", "roberto.ramos@nuevaamerica.pe", "+51 945 678 901", UserRole.DRIVER)
        )

        _vehicles.value = listOf(
            Vehicle("v1", "Unidad 42", "A1B-234", "Mercedes Benz OF-1721", 45, true, "Carlos Mendoza"),
            Vehicle("v2", "Unidad 15", "B5C-789", "Volvo B270F", 50, true, "Jorge Quispe"),
            Vehicle("v3", "Unidad 08", "C9D-123", "Hyundai Super Aero City", 40, true, "Manuel Flores"),
            Vehicle("v4", "Unidad 27", "D2E-456", "Agrale MA 15.0", 42, false, null)
        )

        _activeVehicles.value = listOf(
            VehicleLocationUpdate(
                vehicleId = "v1",
                unitNumber = "Unidad 42",
                driverName = "Carlos Mendoza",
                routeId = "route_101",
                routeCode = "R-101",
                routeName = "Ruta 101 - Expreso Arequipa / Miraflores",
                direction = Direction.IDA,
                latitude = -12.062153,
                longitude = -77.037128,
                speedKmh = 38.5,
                batteryLevel = 92,
                driverStatus = DriverStatus.EN_SERVICIO,
                nextStopName = "Paradero Av. Arequipa / Javier Prado",
                nextStopEtaMin = 3,
                distanceToUserKm = 0.8
            ),
            VehicleLocationUpdate(
                vehicleId = "v2",
                unitNumber = "Unidad 15",
                driverName = "Jorge Quispe",
                routeId = "route_101",
                routeCode = "R-101",
                routeName = "Ruta 101 - Expreso Arequipa / Miraflores",
                direction = Direction.VUELTA,
                latitude = -12.105423,
                longitude = -77.029811,
                speedKmh = 42.0,
                batteryLevel = 84,
                driverStatus = DriverStatus.EN_SERVICIO,
                nextStopName = "Paradero Av. Arequipa / México",
                nextStopEtaMin = 6,
                distanceToUserKm = 2.4
            ),
            VehicleLocationUpdate(
                vehicleId = "v3",
                unitNumber = "Unidad 08",
                driverName = "Manuel Flores",
                routeId = "route_102",
                routeCode = "R-102",
                routeName = "Ruta 102 - Troncal Brasil / San Isidro",
                direction = Direction.IDA,
                latitude = -12.071230,
                longitude = -77.068900,
                speedKmh = 29.0,
                batteryLevel = 78,
                driverStatus = DriverStatus.EN_SERVICIO,
                nextStopName = "Paradero Av. Brasil / Hosp. Del Niño",
                nextStopEtaMin = 2,
                distanceToUserKm = 1.1
            )
        )

        // Seed sample incident
        repositoryScope.launch {
            incidentDao.insertIncident(
                IncidentEntity(
                    incidentId = "inc_1",
                    reporterName = "María Gómez (Pasajera)",
                    vehicleUnit = "Unidad 15",
                    type = IncidentType.TRAFICO.label,
                    description = "Congestionamiento pesado en cruce con Av. Javier Prado por obras de mantenimiento.",
                    timestampMs = System.currentTimeMillis() - 15 * 60 * 1000,
                    latitude = -12.083112,
                    longitude = -77.034509,
                    isResolved = false
                )
            )
        }
    }

    private fun startSimulationEngine() {
        repositoryScope.launch {
            var step = 0
            while (true) {
                delay(3000) // update every 3 seconds
                step++
                _activeVehicles.value = _activeVehicles.value.map { vehicle ->
                    // Slight location drift along route to simulate smooth GPS movement
                    val latOffset = (Math.sin(step * 0.2 + vehicle.vehicleId.hashCode()) * 0.00015)
                    val lngOffset = (Math.cos(step * 0.2 + vehicle.vehicleId.hashCode()) * 0.00015)
                    val newSpeed = (30.0 + Math.sin(step * 0.5) * 12.0).coerceAtLeast(10.0)
                    val newEta = ((vehicle.nextStopEtaMin - 1).takeIf { it > 1 } ?: (2..7).random())

                    vehicle.copy(
                        latitude = vehicle.latitude + latOffset,
                        longitude = vehicle.longitude + lngOffset,
                        speedKmh = Math.round(newSpeed * 10.0) / 10.0,
                        lastUpdateMs = System.currentTimeMillis(),
                        nextStopEtaMin = newEta
                    )
                }
            }
        }
    }

    fun switchRole(role: UserRole) {
        val name = when (role) {
            UserRole.ADMIN -> "Administrador Nueva América"
            UserRole.DRIVER -> "Carlos Mendoza (Chofer)"
            UserRole.PASSENGER -> "Pasajero Frecuente"
        }
        val email = when (role) {
            UserRole.ADMIN -> "admin@nuevaamerica.pe"
            UserRole.DRIVER -> "carlos.mendoza@nuevaamerica.pe"
            UserRole.PASSENGER -> "pasajero@nuevaamerica.pe"
        }
        _currentUser.value = User(
            id = "user_${role.name.lowercase()}",
            name = name,
            email = email,
            role = role
        )
    }

    // Driver Location Update (From GPS Service)
    fun updateDriverLocation(
        vehicleId: String,
        lat: Double,
        lng: Double,
        speedKmh: Double,
        status: DriverStatus
    ) {
        _activeVehicles.value = _activeVehicles.value.map { vehicle ->
            if (vehicle.vehicleId == vehicleId) {
                vehicle.copy(
                    latitude = lat,
                    longitude = lng,
                    speedKmh = speedKmh,
                    driverStatus = status,
                    lastUpdateMs = System.currentTimeMillis()
                )
            } else vehicle
        }

        // Cache offline record if required
        repositoryScope.launch {
            locationDao.insertLocation(
                LocationHistoryEntity(
                    vehicleId = vehicleId,
                    latitude = lat,
                    longitude = lng,
                    speedKmh = speedKmh,
                    timestampMs = System.currentTimeMillis(),
                    isSynced = true
                )
            )
        }
    }

    // Favorites Management
    val favoriteStops: Flow<List<FavoriteStopEntity>> = favoriteDao.getAllFavoriteStops()

    suspend fun addFavoriteStop(stop: BusStop, routeName: String) {
        favoriteDao.insertFavorite(
            FavoriteStopEntity(
                stopId = stop.id,
                stopName = stop.name,
                routeName = routeName,
                latitude = stop.latitude,
                longitude = stop.longitude
            )
        )
    }

    suspend fun removeFavoriteStop(stopId: String) {
        favoriteDao.deleteFavoriteById(stopId)
    }

    fun isFavorite(stopId: String): Flow<Boolean> = favoriteDao.isFavorite(stopId)

    // Incident Reports
    val incidentReports: Flow<List<IncidentReport>> = incidentDao.getAllIncidents().map { entities ->
        entities.map { entity ->
            IncidentReport(
                id = entity.incidentId,
                reporterName = entity.reporterName,
                vehicleUnit = entity.vehicleUnit,
                type = IncidentType.values().find { it.label == entity.type } ?: IncidentType.OTRO,
                description = entity.description,
                timestampMs = entity.timestampMs,
                latitude = entity.latitude,
                longitude = entity.longitude,
                isResolved = entity.isResolved
            )
        }
    }

    suspend fun reportIncident(
        reporterName: String,
        vehicleUnit: String,
        type: IncidentType,
        description: String,
        latitude: Double,
        longitude: Double
    ) {
        incidentDao.insertIncident(
            IncidentEntity(
                incidentId = UUID.randomUUID().toString(),
                reporterName = reporterName,
                vehicleUnit = vehicleUnit,
                type = type.label,
                description = description,
                timestampMs = System.currentTimeMillis(),
                latitude = latitude,
                longitude = longitude,
                isResolved = false
            )
        )
    }

    suspend fun resolveIncident(id: String) {
        incidentDao.resolveIncident(id)
    }

    // Admin Operations
    fun addDriver(name: String, email: String, phone: String) {
        val newDriver = User(
            id = UUID.randomUUID().toString(),
            name = name,
            email = email,
            phone = phone,
            role = UserRole.DRIVER
        )
        _drivers.value = _drivers.value + newDriver
    }

    fun toggleDriverStatus(driverId: String) {
        _drivers.value = _drivers.value.map { d ->
            if (d.id == driverId) d.copy(isActive = !d.isActive) else d
        }
    }

    fun deleteDriver(driverId: String) {
        _drivers.value = _drivers.value.filter { it.id != driverId }
    }

    fun addVehicle(unitNumber: String, plate: String, model: String, capacity: Int) {
        val newVehicle = Vehicle(
            unitNumber = unitNumber,
            plateNumber = plate,
            modelName = model,
            capacity = capacity
        )
        _vehicles.value = _vehicles.value + newVehicle
    }

    fun assignVehicleToDriver(vehicleId: String, driverName: String) {
        _vehicles.value = _vehicles.value.map { v ->
            if (v.id == vehicleId) {
                v.copy(isAssigned = true, assignedDriverName = driverName)
            } else v
        }
    }
}
