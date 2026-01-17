package com.example.kirana.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.kirana.ui.auth.LoginScreen
import com.example.kirana.ui.auth.RegisterScreen
import com.example.kirana.ui.home.DetailScreen
import com.example.kirana.ui.home.HomeScreen
import com.example.kirana.ui.profile.ProfileScreen
import com.example.kirana.ui.profile.PassportScreen
import com.example.kirana.ui.admin.AddPlaceScreen // <-- Import ini (pastikan package sesuai)

@Composable
fun KiranaNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "login") {

        // Rute 1: Login
        composable("login") {
            LoginScreen(navController)
        }

        // Rute 2: Register
        composable("register") {
            RegisterScreen(navController)
        }

        // Rute 3: Home (Dashboard)
        composable("home") {
            HomeScreen(navController)
        }

        // Rute 4: Detail Wisata
        composable("detail/{placeId}") { backStackEntry ->
            val placeId = backStackEntry.arguments?.getString("placeId")
            DetailScreen(navController, placeId)
        }

        // Rute 5: Profil
        composable("profile") {
            ProfileScreen(navController)
        }

        // Rute 6: Paspor Digital
        composable("passport") {
            PassportScreen(navController)
        }

        // >>> RUTE 7: TAMBAH LOKASI (ADMIN) <<<
        composable("add_place") {
            AddPlaceScreen(navController)
        }
    }
}