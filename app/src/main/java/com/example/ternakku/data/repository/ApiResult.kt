package com.example.ternakku.data.repository

import com.example.ternakku.data.model.ErrorResponse
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException

sealed interface ApiResult<out T> {

    data class Success<T>(val data: T) : ApiResult<T>

    data class Error(
        val message: String,
        val code: Int? = null
    ) : ApiResult<Nothing> {
        val isUnauthorized: Boolean get() = code == 401 || code == 403
    }
}

/** Ambil pesan error dari body JSON backend, fallback ke pesan default. */
internal fun Response<*>.errorMessage(fallback: String): String {
    val raw = try {
        errorBody()?.string()
    } catch (e: IOException) {
        null
    }
    if (raw.isNullOrBlank()) return fallback
    return try {
        val parsed = Gson().fromJson(raw, ErrorResponse::class.java)
        parsed?.message?.takeIf { it.isNotBlank() } ?: fallback
    } catch (e: Exception) {
        fallback
    }
}

internal fun <T> Response<T>.toResult(fallbackError: String): ApiResult<T> {
    if (isSuccessful) {
        val body = body()
        return if (body != null) {
            ApiResult.Success(body)
        } else {
            ApiResult.Error(fallbackError, code())
        }
    }
    val message = when (code()) {
        401 -> "Sesi berakhir, silakan login kembali"
        else -> errorMessage(fallbackError)
    }
    return ApiResult.Error(message, code())
}

internal fun connectionError(e: Exception): ApiResult.Error {
    return ApiResult.Error(
        message = "Tidak dapat terhubung ke server. Pastikan backend berjalan di port 3000.",
        code = null
    )
}
