package com.example.kirana.ui.home

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kirana.data.repository.AuthRepository
import com.example.kirana.data.repository.LocationRepository
import com.example.kirana.model.TourismPlace
import com.example.kirana.utils.DistanceHelper
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val locationRepository: LocationRepository,
    private val firestore: FirebaseFirestore // Inject Firestore
) : ViewModel() {

    private val _currentLocation = MutableStateFlow<Location?>(null)
    val currentLocation = _currentLocation.asStateFlow()

    private val _places = MutableStateFlow<List<TourismPlace>>(emptyList())
    val places = _places.asStateFlow()

    // Flag loading agar UI tidak kosong saat ambil data
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    fun getUserLocation() {
        viewModelScope.launch {
            _isLoading.value = true
            val result = locationRepository.getCurrentLocation()
            _currentLocation.value = result

            // Setelah dapat lokasi user, baru kita ambil data wisata dari Server
            if (result != null) {
                fetchPlacesFromFirebase(result)
            } else {
                _isLoading.value = false
            }
        }
    }

    private fun fetchPlacesFromFirebase(userLoc: Location) {
        // REQ-ADM-02: Mengambil data real-time dari collection 'destinations'
        firestore.collection("destinations")
            .get()
            .addOnSuccessListener { documents ->
                val placeList = mutableListOf<TourismPlace>()

                for (document in documents) {
                    try {
                        // Mapping dari JSON Firestore ke Object Kotlin
                        val id = document.id
                        val name = document.getString("name") ?: "Tanpa Nama"
                        val description = document.getString("description") ?: "-"
                        val lat = document.getDouble("latitude") ?: 0.0
                        val lng = document.getDouble("longitude") ?: 0.0
                        val photo = document.getString("photoUrl") ?: ""

                        // Hitung jarak langsung di sini
                        val distance = DistanceHelper.calculateDistance(
                            userLoc.latitude, userLoc.longitude,
                            lat, lng
                        )

                        placeList.add(
                            TourismPlace(id, name, description, lat, lng, photo, distance)
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                // Sorting: Urutkan dari yang terdekat (REQ-LBS-02)
                _places.value = placeList.sortedBy { it.distanceInKm }
                _isLoading.value = false
            }
            .addOnFailureListener {
                _isLoading.value = false
                // Bisa tambahkan error handling jika perlu
            }
    }

    fun logout() {
        authRepository.logout()
    }
}