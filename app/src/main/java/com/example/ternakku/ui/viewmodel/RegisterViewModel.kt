package com.example.ternakku.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.ApiResult
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.di.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val usernameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class RegisterViewModel(
    private val repository: AuthRepository = ServiceLocator.authRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, usernameError = null, errorMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, errorMessage = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, confirmPasswordError = null) }
    }

    fun submit() {
        val state = _uiState.value
        val usernameError = when {
            state.username.isBlank() -> "Username wajib diisi"
            state.username.length < 3 -> "Username minimal 3 karakter"
            state.username.contains(" ") -> "Username tidak boleh mengandung spasi"
            else -> null
        }
        val emailError = when {
            state.email.isBlank() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(state.email.trim()).matches() -> "Format email tidak valid"
            else -> null
        }
        val passwordError = when {
            state.password.isBlank() -> "Password wajib diisi"
            state.password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }
        val confirmError = when {
            state.confirmPassword.isBlank() -> "Konfirmasi password wajib diisi"
            state.confirmPassword != state.password -> "Konfirmasi password tidak sama"
            else -> null
        }

        if (usernameError != null || emailError != null || passwordError != null || confirmError != null) {
            _uiState.update {
                it.copy(
                    usernameError = usernameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            when (val result = repository.register(state.username, state.email, state.password)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, successMessage = result.data)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun onSuccessHandled() {
        _uiState.update { it.copy(successMessage = null) }
    }
}
