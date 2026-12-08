package com.example.ucppam2.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucppam2.data.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Success(val message: String, val isRegister: Boolean = false) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel(private val repository: TernakRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Email dan password wajib diisi.")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            repository.login(email.trim(), password)
                .onSuccess { msg ->
                    _uiState.value = AuthUiState.Success(msg, isRegister = false)
                }
                .onFailure { err ->
                    _uiState.value = AuthUiState.Error(err.message ?: "Login gagal")
                }
        }
    }

    fun register(username: String, email: String, password: String) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Username, email, dan password wajib diisi.")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            repository.register(username.trim(), email.trim(), password)
                .onSuccess { msg ->
                    _uiState.value = AuthUiState.Success(msg, isRegister = true)
                }
                .onFailure { err ->
                    _uiState.value = AuthUiState.Error(err.message ?: "Registrasi gagal")
                }
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }

    fun isLoggedIn(): Boolean = repository.isLoggedIn()
    fun getUsername(): String = repository.getUsername()
    fun logout() = repository.logout()

    companion object {
        fun provideFactory(repository: TernakRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AuthViewModel(repository) as T
                }
            }
    }
}