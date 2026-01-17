package com.example.kirana.utils

import android.location.Location
import com.example.kirana.model.TourismPlace
import kotlin.math.roundToInt

object DistanceHelper {

    // Fungsi menghitung jarak (dalam KM)
    fun calculateDistance(
        userLat: Double, userLng: Double,
        placeLat: Double, placeLng: Double
    ): Double {
        val userLocation = Location("User").apply {
            latitude = userLat
            longitude = userLng
        }

        val placeLocation = Location("Place").apply {
            latitude = placeLat
            longitude = placeLng
        }

        // Hasilnya dalam meter, kita bagi 1000 biar jadi KM
        val distanceInMeters = userLocation.distanceTo(placeLocation)
        return (distanceInMeters / 1000.0)
    }

    // Fungsi pembantu untuk memformat angka (misal: 12.5 km)
    fun formatDistance(distance: Double): String {
        return "${String.format("%.1f", distance)} km"
    }
}