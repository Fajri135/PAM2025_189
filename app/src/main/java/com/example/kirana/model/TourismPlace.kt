package com.example.kirana.model

data class TourismPlace(
    val id: String,
    val name: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val photoUrl: String,
    var distanceInKm: Double = 0.0 // Nanti diisi otomatis oleh rumus
)