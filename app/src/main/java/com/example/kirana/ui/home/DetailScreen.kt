package com.example.kirana.ui.home

import android.Manifest
import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.kirana.model.TourismPlace
import com.example.kirana.utils.DistanceHelper
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun DetailScreen(
    navController: NavController,
    placeId: String?
) {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser

    // State untuk data tempat (diambil dari Firebase)
    var place by remember { mutableStateOf<TourismPlace?>(null) }
    var isLoadingData by remember { mutableStateOf(true) }

    // State untuk Lokasi User & Logika Check-in
    var userLat by remember { mutableStateOf(0.0) }
    var userLng by remember { mutableStateOf(0.0) }
    var isLocationFound by remember { mutableStateOf(false) }

    // State Dialog
    var showDialog by remember { mutableStateOf(false) }
    var isSuccess by remember { mutableStateOf(false) }
    var dialogMessage by remember { mutableStateOf("") }

    // 1. Ambil Data Detail dari Firestore saat halaman dibuka
    LaunchedEffect(placeId) {
        if (placeId != null) {
            db.collection("destinations").document(placeId).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        place = TourismPlace(
                            id = document.id,
                            name = document.getString("name") ?: "",
                            description = document.getString("description") ?: "",
                            latitude = document.getDouble("latitude") ?: 0.0,
                            longitude = document.getDouble("longitude") ?: 0.0,
                            photoUrl = document.getString("photoUrl") ?: "",
                            distanceInKm = 0.0
                        )
                    }
                    isLoadingData = false
                }
                .addOnFailureListener {
                    isLoadingData = false
                    Toast.makeText(context, "Gagal memuat data", Toast.LENGTH_SHORT).show()
                }
        }
    }

    // 2. Setup Izin Lokasi & GPS
    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)

    LaunchedEffect(Unit) {
        locationPermissionState.launchPermissionRequest()
        if (locationPermissionState.status.isGranted) {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            try {
                @SuppressLint("MissingPermission")
                val locationResult = fusedLocationClient.lastLocation
                locationResult.addOnSuccessListener { loc ->
                    if (loc != null) {
                        userLat = loc.latitude
                        userLng = loc.longitude
                        isLocationFound = true
                    }
                }
            } catch (e: Exception) { e.printStackTrace() }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Misi Wisata") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Loading Indicator
            if (isLoadingData) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            // Tampilan Data
            else if (place != null) {
                val currentPlace = place!!

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 80.dp)
                ) {
                    // Header Gambar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Place, contentDescription = null, modifier = Modifier.size(100.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    }

                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(currentPlace.name, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))

                        // Jarak Real-time
                        var distanceText = "Menghitung jarak..."
                        if (isLocationFound) {
                            val dist = DistanceHelper.calculateDistance(userLat, userLng, currentPlace.latitude, currentPlace.longitude)
                            distanceText = "${DistanceHelper.formatDistance(dist)} dari posisi Anda"
                        }
                        Text(distanceText, color = Color.Gray)

                        Spacer(modifier = Modifier.height(24.dp))
                        Text("Deskripsi Sejarah", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(currentPlace.description, style = MaterialTheme.typography.bodyLarge)
                    }
                }

                // TOMBOL CHECK-IN
                Button(
                    onClick = {
                        if (isLocationFound && currentUser != null) {
                            val distanceKm = DistanceHelper.calculateDistance(userLat, userLng, currentPlace.latitude, currentPlace.longitude)
                            val distanceMeters = distanceKm * 1000

                            if (distanceMeters <= 100) {
                                // Simpan Stempel ke Firebase
                                val stampData = hashMapOf(
                                    "placeId" to currentPlace.id,
                                    "placeName" to currentPlace.name,
                                    "timestamp" to FieldValue.serverTimestamp()
                                )

                                db.collection("users").document(currentUser.uid)
                                    .collection("stamps").document(currentPlace.id)
                                    .set(stampData)
                                    .addOnSuccessListener {
                                        isSuccess = true
                                        dialogMessage = "Selamat! Stempel ${currentPlace.name} berhasil disimpan."
                                        showDialog = true
                                    }
                                    .addOnFailureListener {
                                        isSuccess = false
                                        dialogMessage = "Gagal menyimpan data ke server."
                                        showDialog = true
                                    }
                            } else {
                                isSuccess = false
                                dialogMessage = "Gagal! Terlalu jauh ($distanceMeters m). Harap mendekat (< 100m)."
                                showDialog = true
                            }
                        } else {
                            Toast.makeText(context, "Mencari GPS...", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp).height(56.dp),
                    enabled = isLocationFound
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("AMBIL STEMPEL (CHECK-IN)")
                }
            } else {
                Text("Data tidak ditemukan", modifier = Modifier.align(Alignment.Center))
            }

            // Dialog Pop-up
            if (showDialog) {
                AlertDialog(
                    onDismissRequest = {
                        showDialog = false
                    },
                    icon = {
                        Icon(
                            if (isSuccess) Icons.Default.CheckCircle else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (isSuccess) Color.Green else Color.Red
                        )
                    },
                    title = { Text(if (isSuccess) "Misi Berhasil!" else "Jangkauan Terlalu Jauh") },
                    text = { Text(dialogMessage) },
                    confirmButton = {
                        TextButton(onClick = {
                            showDialog = false
                            // >>> PERUBAHAN: Jika sukses, kembali ke Dashboard <<<
                            if (isSuccess) {
                                navController.popBackStack()
                            }
                        }) {
                            Text("OK")
                        }
                    }
                )
            }
        }
    }
}