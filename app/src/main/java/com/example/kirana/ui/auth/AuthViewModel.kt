package com.example.kirana.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kirana.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    // State untuk Login
    private val _loginState = MutableStateFlow<Result<Boolean>?>(null)
    val loginState = _loginState.asStateFlow()

    // State untuk Register (BARU DITAMBAHKAN)
    private val _registerState = MutableStateFlow<Result<Boolean>?>(null)
    val registerState = _registerState.asStateFlow()

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) return
        viewModelScope.launch {
            val result = authRepository.login(email, pass)
            _loginState.value = result
        }
    }

    // Fungsi Register (BARU DITAMBAHKAN)
    fun register(name: String, email: String, pass: String) {
        if (email.isBlank() || pass.isBlank() || name.isBlank()) return
        viewModelScope.launch {
            val result = authRepository.register(name, email, pass)
            _registerState.value = result
        }
    }

    // Fungsi Reset State (Agar tidak loop navigasi)
    fun resetRegisterState() {
        _registerState.value = null
    }
}