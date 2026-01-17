package com.example.kirana.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.kirana.model.TourismPlace
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassportScreen(navController: NavController) {
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()

    // State: Daftar ID stempel yang SUDAH dimiliki user
    val collectedStampIds = remember { mutableStateListOf<String>() }
    // State: Daftar SEMUA tempat wisata dari Database (Master Data)
    val allPlaces = remember { mutableStateListOf<TourismPlace>() }

    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val uid = auth.currentUser?.uid
        if (uid != null) {
            // 1. Ambil Data Stempel User
            db.collection("users").document(uid).collection("stamps")
                .get()
                .addOnSuccessListener { result ->
                    for (doc in result) {
                        collectedStampIds.add(doc.id) // ID dokumen = ID Tempat
                    }

                    // 2. Setelah itu, Ambil Data Master Tempat Wisata
                    db.collection("destinations").get()
                        .addOnSuccessListener { placeResult ->
                            for (doc in placeResult) {
                                allPlaces.add(
                                    TourismPlace(
                                        id = doc.id,
                                        name = doc.getString("name") ?: "Tanpa Nama",
                                        description = "",
                                        latitude = 0.0,
                                        longitude = 0.0,
                                        photoUrl = "",
                                        distanceInKm = 0.0
                                    )
                                )
                            }
                            isLoading = false
                        }
                }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Paspor Digital") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                Text(
                    "Koleksi Stempel Anda",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Total Terkumpul: ${collectedStampIds.size} / ${allPlaces.size}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(16.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(allPlaces) { place ->
                        // Cek apakah ID tempat ini ada di daftar stempel user
                        val isCollected = collectedStampIds.contains(place.id)

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCollected) Color(0xFFFFD700) else Color.LightGray // Emas vs Abu
                            ),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                    tint = if (isCollected) Color.White else Color.DarkGray
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = place.name,
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isCollected) "TERKLAIM" else "TERKUNCI",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCollected) Color.Black else Color.Red
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}