package com.tourguidepro.shared.maps

data class MapLocation(
    val latitude: Double,
    val longitude: Double,
    val name: String? = null
)

data class MapRoute(
    val waypoints: List<MapLocation>,
    val distance: Double? = null,
    val duration: Double? = null
)

expect class MapService(apiKey: String) {
    suspend fun getDirections(origin: MapLocation, destination: MapLocation): MapRoute?
    suspend fun searchPlaces(query: String, center: MapLocation? = null): List<MapLocation>
    fun getMapUrl(location: MapLocation, zoom: Int = 15): String
}
