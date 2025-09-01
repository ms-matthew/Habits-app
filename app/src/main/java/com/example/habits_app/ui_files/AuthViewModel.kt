package com.example.habits_app.ui_files

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AuthUiState(
    val login: String = "",
    val password: String = "",
    val error: String? = null,
    val isLoggedIn: Boolean = false,
    val isLoading: Boolean = false
)

class AuthViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val TEST_LOGIN = "test"
    private val TEST_PASSWORD = "test"

    fun onLoginChanged(login: String) {
        _uiState.value = _uiState.value.copy(
            login = login,
            error = null
        )
    }

    fun onPasswordChanged(password: String) {
        _uiState.value = _uiState.value.copy(
            password = password,
            error = null
        )
    }

    fun login() {
        val currentState = _uiState.value

        _uiState.value = currentState.copy(isLoading = true, error = null)

        if (currentState.login.isBlank()) {
            _uiState.value = currentState.copy(
                isLoading = false,
                error = "Login cannot be empty"
            )
            return
        }

        if (currentState.password.isBlank()) {
            _uiState.value = currentState.copy(
                isLoading = false,
                error = "Password cannot be empty"
            )
            return
        }

        if (currentState.login == TEST_LOGIN && currentState.password == TEST_PASSWORD) {
            _uiState.value = currentState.copy(
                isLoading = false,
                isLoggedIn = true,
                error = null
            )
        } else {
            _uiState.value = currentState.copy(
                isLoading = false,
                error = "Invalid credentials. Use test/test"
            )
        }
    }

    fun logout() {
        _uiState.value = AuthUiState()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}