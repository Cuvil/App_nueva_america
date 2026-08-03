package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.FavoriteStopEntity
import com.example.data.model.AdminDashboardStats
import com.example.data.model.BusStop
import com.example.data.model.DriverStatus
import com.example.data.model.IncidentReport
import com.example.data.model.IncidentType
import com.example.data.model.TransportRoute
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.data.model.Vehicle
import com.example.data.model.VehicleLocationUpdate
import com.example.data.repository.NuevaAmericaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val repository = NuevaAmericaRepository(
        locationDao = database.locationDao(),
        favoriteDao = database.favoriteDao(),
        incidentDao = database.incidentDao()
    )

    // Current Session
    val currentUser: StateFlow<User?> = repository.currentUser

    // Master Routes
    val routes: StateFlow<List<TransportRoute>> = repository.routes

    // Search and Filtering State
    val searchQuery = MutableStateFlow("")
    val selectedRouteFilter = MutableStateFlow<TransportRoute?>(null)

    // Master Active Vehicles
    val activeVehicles: StateFlow<List<VehicleLocationUpdate>> = repository.activeVehicles

    // Filtered Vehicles Stream
    val filteredVehicles: StateFlow<List<VehicleLocationUpdate>> = combine(
        repository.activeVehicles,
        searchQuery,
        selectedRouteFilter
    ) { vehicles, query, routeFilter ->
        vehicles.filter { v ->
            val matchesQuery = query.isEmpty() ||
                    v.unitNumber.contains(query, ignoreCase = true) ||
                    v.routeCode.contains(query, ignoreCase = true) ||
                    v.routeName.contains(query, ignoreCase = true) ||
                    v.driverName.contains(query, ignoreCase = true)

            val matchesRoute = routeFilter == null || v.routeId == routeFilter.id
            matchesQuery && matchesRoute
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Currently Selected Vehicle Card
    val selectedVehicle = MutableStateFlow<VehicleLocationUpdate?>(null)

    // Admin Management Data
    val drivers: StateFlow<List<User>> = repository.drivers
    val vehicles: StateFlow<List<Vehicle>> = repository.vehicles
    val adminStats: StateFlow<AdminDashboardStats> = repository.adminStats

    // Favorites & Incidents
    val favoriteStops: StateFlow<List<FavoriteStopEntity>> = repository.favoriteStops
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val incidentReports: StateFlow<List<IncidentReport>> = repository.incidentReports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Driver Active State
    val isDriverTrackingActive = MutableStateFlow(false)
    val driverStatus = MutableStateFlow(DriverStatus.EN_SERVICIO)
    val selectedAssignedVehicle = MutableStateFlow("Unidad 42 (A1B-234)")

    fun switchRole(role: UserRole) {
        repository.switchRole(role)
    }

    fun selectVehicle(vehicle: VehicleLocationUpdate?) {
        selectedVehicle.value = vehicle
    }

    fun setRouteFilter(route: TransportRoute?) {
        selectedRouteFilter.value = if (selectedRouteFilter.value == route) null else route
    }

    // Driver Actions
    fun toggleDriverTracking() {
        isDriverTrackingActive.value = !isDriverTrackingActive.value
    }

    fun setDriverStatus(status: DriverStatus) {
        driverStatus.value = status
    }

    // Favorites
    fun toggleFavoriteStop(stop: BusStop, routeName: String) {
        viewModelScope.launch {
            val isFav = favoriteStops.value.any { it.stopId == stop.id }
            if (isFav) {
                repository.removeFavoriteStop(stop.id)
            } else {
                repository.addFavoriteStop(stop, routeName)
            }
        }
    }

    // Incident Reporting
    fun reportIncident(
        vehicleUnit: String,
        type: IncidentType,
        description: String,
        lat: Double = -12.083112,
        lng: Double = -77.034509
    ) {
        viewModelScope.launch {
            val user = currentUser.value?.name ?: "Pasajero"
            repository.reportIncident(user, vehicleUnit, type, description, lat, lng)
        }
    }

    fun resolveIncident(id: String) {
        viewModelScope.launch {
            repository.resolveIncident(id)
        }
    }

    // Admin Operations
    fun addDriver(name: String, email: String, phone: String) {
        repository.addDriver(name, email, phone)
    }

    fun toggleDriverActive(driverId: String) {
        repository.toggleDriverStatus(driverId)
    }

    fun deleteDriver(driverId: String) {
        repository.deleteDriver(driverId)
    }

    fun addVehicle(unitNumber: String, plate: String, model: String, capacity: Int) {
        repository.addVehicle(unitNumber, plate, model, capacity)
    }

    fun assignVehicle(vehicleId: String, driverName: String) {
        repository.assignVehicleToDriver(vehicleId, driverName)
    }
}
