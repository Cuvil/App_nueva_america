package com.example.data.model

import java.util.UUID

enum class UserRole {
    ADMIN,
    DRIVER,
    PASSENGER
}

enum class DriverStatus(val label: String) {
    DISPONIBLE("Disponible"),
    EN_SERVICIO("En servicio"),
    FUERA_DE_SERVICIO("Fuera de servicio")
}

enum class Direction(val label: String) {
    IDA("Ida"),
    VUELTA("Vuelta")
}

enum class IncidentType(val label: String) {
    ACCIDENTE("Accidente"),
    TRAFICO("Tráfico Denso"),
    DESVIO("Desvío de Ruta"),
    RETRASO("Retraso Significativo"),
    OTRO("Otro Incidente")
}

data class User(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val email: String,
    val phone: String = "",
    val role: UserRole,
    val isActive: Boolean = true
)

data class Vehicle(
    val id: String = UUID.randomUUID().toString(),
    val unitNumber: String, // e.g. "Unidad 42"
    val plateNumber: String, // e.g. "A1B-234"
    val modelName: String, // e.g. "Mercedes Benz Bus 2023"
    val capacity: Int = 45,
    val isAssigned: Boolean = false,
    val assignedDriverName: String? = null
)

data class BusStop(
    val id: String = UUID.randomUUID().toString(),
    val routeId: String,
    val name: String, // e.g., "Paradero Av. Brasil / Javier Prado"
    val latitude: Double,
    val longitude: Double,
    val orderIndex: Int
)

data class TransportRoute(
    val id: String = UUID.randomUUID().toString(),
    val code: String, // e.g. "R-101"
    val name: String, // e.g. "Ruta 101 - Expreso Lima / Brasil"
    val colorHex: String = "#0D47A1",
    val pathCoordinates: List<Pair<Double, Double>>, // Lat, Lng
    val stops: List<BusStop> = emptyList()
)

data class VehicleLocationUpdate(
    val vehicleId: String,
    val unitNumber: String,
    val driverName: String,
    val routeId: String,
    val routeCode: String,
    val routeName: String,
    val direction: Direction,
    val latitude: Double,
    val longitude: Double,
    val speedKmh: Double,
    val batteryLevel: Int = 88,
    val lastUpdateMs: Long = System.currentTimeMillis(),
    val driverStatus: DriverStatus = DriverStatus.EN_SERVICIO,
    val nextStopName: String = "Siguiente Paradero",
    val nextStopEtaMin: Int = 4,
    val distanceToUserKm: Double = 1.2
)

data class IncidentReport(
    val id: String = UUID.randomUUID().toString(),
    val reporterName: String,
    val vehicleUnit: String,
    val type: IncidentType,
    val description: String,
    val timestampMs: Long = System.currentTimeMillis(),
    val latitude: Double,
    val longitude: Double,
    val isResolved: Boolean = false
)

data class AdminDashboardStats(
    val activeVehiclesCount: Int,
    val connectedDriversCount: Int,
    val registeredUsersCount: Int,
    val totalKilometersToday: Double,
    val pendingIncidentsCount: Int
)
