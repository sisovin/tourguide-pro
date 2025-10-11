package com.tourguidepro.shared.maps

actual class MapService actual constructor(apiKey: String) {
    actual suspend fun getDirections(origin: MapLocation, destination: MapLocation): MapRoute? {
        // TODO: Implement Google Maps API integration for JVM
        // For now, return a mock route
        return MapRoute(
            waypoints = listOf(origin, destination),
            distance = 1000.0, // 1km
            duration = 600.0 // 10 minutes
        )
    }

    actual suspend fun searchPlaces(query: String, center: MapLocation?): List<MapLocation> {
        // TODO: Implement Google Places API integration for JVM
        // For now, return mock results
        return listOf(
            MapLocation(
                latitude = center?.latitude ?: 0.0,
                longitude = center?.longitude ?: 0.0,
                name = "Mock Place"
            )
        )
    }

    actual fun getMapUrl(location: MapLocation, zoom: Int): String {
        return "https://www.google.com/maps/@${location.latitude},${location.longitude},${zoom}z"
    }
}
