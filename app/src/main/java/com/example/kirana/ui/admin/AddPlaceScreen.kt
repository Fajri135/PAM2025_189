package com.example.kirana.ui.admin

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack // Menggunakan AutoMirrored sesuai saran
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlaceScreen(navController: NavController) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var latStr by remember { mutableStateOf("") }
    var lngStr by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tambah Lokasi Wisata") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        // Perbaikan Icon Deprecated
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Tempat") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Deskripsi Singkat") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(value = latStr, onValueChange = { latStr = it }, label = { Text("Latitude (Contoh: -6.175)") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(value = lngStr, onValueChange = { lngStr = it }, label = { Text("Longitude (Contoh: 106.827)") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (name.isNotEmpty() && latStr.isNotEmpty() && lngStr.isNotEmpty()) {
                        isLoading = true

                        // >>> PERBAIKAN UTAMA DI SINI <<<
                        // Tambahkan <String, Any> agar bisa simpan String DAN Double sekaligus
                        val placeData = hashMapOf<String, Any>(
                            "name" to name,
                            "description" to description,
                            "latitude" to (latStr.toDoubleOrNull() ?: 0.0),
                            "longitude" to (lngStr.toDoubleOrNull() ?: 0.0),
                            "photoUrl" to ""
                        )

                        db.collection("destinations").add(placeData)
                            .addOnSuccessListener {
                                isLoading = false
                                Toast.makeText(context, "Berhasil disimpan!", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            }
                            .addOnFailureListener {
                                isLoading = false
                                Toast.makeText(context, "Gagal: ${it.message}", Toast.LENGTH_SHORT).show()
                            }
                    } else {
                        Toast.makeText(context, "Mohon lengkapi data", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                Text(if (isLoading) "Menyimpan..." else "SIMPAN LOKASI")
            }
        }
    }
}