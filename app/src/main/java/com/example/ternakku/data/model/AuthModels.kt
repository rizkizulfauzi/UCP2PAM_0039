package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class UserDto(
    val id: String,
    val username: String
)

data class LoginResponse(
    val message: String? = null,
    val token: String,
    val user: UserDto
)

data class RegisterResponse(
    val message: String? = null,
    val data: UserDto? = null
)

/** Body error standar dari backend: { "message": "..." } */
data class ErrorResponse(
    val success: Boolean? = null,
    val message: String? = null
)
