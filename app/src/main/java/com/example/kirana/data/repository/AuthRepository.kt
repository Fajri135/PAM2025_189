package com.example.kirana.data.repository

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth
) {
    // Fungsi Login (Yang tadi error karena belum ada)
    suspend fun login(email: String, pass: String): Result<Boolean> {
        return try {
            auth.signInWithEmailAndPassword(email, pass).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Fungsi Register (Untuk jaga-jaga jika belum ada)
    suspend fun register(name: String, email: String, pass: String): Result<Boolean> {
        return try {
            // 1. Buat Akun di Authentication
            val authResult = auth.createUserWithEmailAndPassword(email, pass).await()
            val userId = authResult.user?.uid

            // 2. Jika sukses, kita return true
            if (userId != null) {
                // (Opsional: Di sini biasanya kita simpan nama ke Firestore,
                // tapi untuk Auth dasar, return sukses dulu cukup)
                Result.success(true)
            } else {
                Result.failure(Exception("Gagal mendapatkan User ID"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Fungsi Logout
    fun logout() {
        auth.signOut()
    }

    // Fungsi Cek User Login (Opsional, buat helper)
    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }
}