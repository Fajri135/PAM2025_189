package com.example.kirana.ui.home

import android.Manifest
import android.preference.PreferenceManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.kirana.model.TourismPlace
import com.example.kirana.utils.DistanceHelper
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    // Konfigurasi wajib untuk OSMDroid agar peta bisa loading
    LaunchedEffect(Unit) {
        Configuration.getInstance().load(context, PreferenceManager.getDefaultSharedPreferences(context))
        Configuration.getInstance().userAgentValue = context.packageName
    }

    val locationPermissionState = rememberPermissionState(
        permission = Manifest.permission.ACCESS_FINE_LOCATION
    )

    // Data dari ViewModel (yang ambil dari Firebase)
    val currentLocation by viewModel.currentLocation.collectAsState()
    val places by viewModel.places.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // State untuk kontrol peta OSM
    var mapViewState by remember { mutableStateOf<MapView?>(null) }

    // Efek: Jika lokasi user ketemu, pindahkan kamera peta ke sana
    LaunchedEffect(currentLocation) {
        if (currentLocation != null && mapViewState != null) {
            val mapController = mapViewState!!.controller
            val userPoint = GeoPoint(currentLocation!!.latitude, currentLocation!!.longitude)
            mapController.setCenter(userPoint)
            mapController.setZoom(15.0)
        }
    }

    LaunchedEffect(Unit) {
        locationPermissionState.launchPermissionRequest()
    }

    LaunchedEffect(locationPermissionState.status.isGranted) {
        if (locationPermissionState.status.isGranted) {
            viewModel.getUserLocation()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("KIRANA", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = { navController.navigate("passport") }) {
                        Icon(Icons.Default.Star, contentDescription = "Paspor Digital")
                    }
                    IconButton(onClick = { navController.navigate("profile") }) {
                        Icon(Icons.Default.Person, contentDescription = "Profil")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // === BAGIAN 1: INFO LOKASI ===
            Box(modifier = Modifier.padding(16.dp)) {
                if (currentLocation != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Lokasi Anda:", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    "${currentLocation?.latitude}, ${currentLocation?.longitude}",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                } else {
                    Text("Sedang mencari lokasi...", style = MaterialTheme.typography.bodySmall)
                }
            }

            // === BAGIAN 2: PETA OPEN STREET MAP (OSM) ===
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.LightGray)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                } else {
                    AndroidView(
                        factory = { ctx ->
                            MapView(ctx).apply {
                                setTileSource(TileSourceFactory.MAPNIK)
                                setMultiTouchControls(true)
                                controller.setZoom(12.0)
                                controller.setCenter(GeoPoint(-6.175392, 106.827153)) // Default Monas
                                mapViewState = this
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                        update = { mapView ->
                            mapView.overlays.clear()

                            // 1. Marker User
                            if (currentLocation != null) {
                                val userMarker = Marker(mapView)
                                userMarker.position = GeoPoint(currentLocation!!.latitude, currentLocation!!.longitude)
                                userMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                userMarker.title = "Saya"
                                // Opsional: Beri icon berbeda untuk user jika mau
                                mapView.overlays.add(userMarker)
                            }

                            // 2. Marker Wisata (Looping dari Data Firebase)
                            places.forEach { place ->
                                val placeMarker = Marker(mapView)
                                placeMarker.position = GeoPoint(place.latitude, place.longitude)
                                placeMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                placeMarker.title = place.name
                                placeMarker.snippet = "Jarak: ${DistanceHelper.formatDistance(place.distanceInKm)}"

                                // Klik Marker untuk ke Detail
                                placeMarker.setOnMarkerClickListener { marker, mapView ->
                                    marker.showInfoWindow()
                                    navController.navigate("detail/${place.id}")
                                    true
                                }
                                mapView.overlays.add(placeMarker)
                            }
                            mapView.invalidate() // Refresh gambar peta
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // === BAGIAN 3: LIST WISATA ===
            Text(
                "Rekomendasi Terdekat",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(places) { place ->
                    TourismPlaceItem(place) {
                        navController.navigate("detail/${place.id}")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TourismPlaceItem(place: TourismPlace, onItemClick: () -> Unit) {
    Card(
        onClick = onItemClick,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Place, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(place.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${DistanceHelper.formatDistance(place.distanceInKm)}", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}