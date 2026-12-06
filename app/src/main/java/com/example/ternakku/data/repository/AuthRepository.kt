package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenStorage
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.UserDto
import com.example.ternakku.data.remote.AuthApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository(
    private val api: AuthApi,
    private val tokenStorage: TokenStorage
) {

    val isLoggedIn: Boolean get() = tokenStorage.isLoggedIn
    val username: String get() = tokenStorage.username ?: "Pengguna"

    suspend fun login(email: String, password: String): ApiResult<UserDto> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.login(LoginRequest(email = email.trim(), password = password))
                when (val result = response.toResult("Email atau password salah")) {
                    is ApiResult.Success -> {
                        val body = result.data
                        tokenStorage.saveSession(
                            token = body.token,
                            userId = body.user.id,
                            username = body.user.username
                        )
                        ApiResult.Success(body.user)
                    }
                    is ApiResult.Error -> result
                }
            } catch (e: Exception) {
                connectionError(e)
            }
        }

    /** Registrasi hanya membuat akun; token baru didapat setelah login. */
    suspend fun register(username: String, email: String, password: String): ApiResult<String> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.register(
                    RegisterRequest(
                        username = username.trim(),
                        email = email.trim(),
                        password = password
                    )
                )
                when (val result = response.toResult("Registrasi gagal")) {
                    is ApiResult.Success -> ApiResult.Success(
                        result.data.message ?: "Registrasi berhasil"
                    )
                    is ApiResult.Error -> result
                }
            } catch (e: Exception) {
                connectionError(e)
            }
        }

    fun logout() = tokenStorage.clear()
}
