package com.example.kirana.di

import android.app.Application // <-- Tambahan import
import com.google.android.gms.location.FusedLocationProviderClient // <-- Tambahan import
import com.google.android.gms.location.LocationServices // <-- Tambahan import
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // --- FITUR AUTH & DATABASE (Phase 1) ---
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    // --- FITUR LOKASI / GPS (Phase 2 - Tambahan Baru) ---
    @Provides
    @Singleton
    fun provideFusedLocationProviderClient(app: Application): FusedLocationProviderClient {
        // Kita butuh 'app' context untuk mengakses layanan sistem lokasi
        return LocationServices.getFusedLocationProviderClient(app)
    }
}