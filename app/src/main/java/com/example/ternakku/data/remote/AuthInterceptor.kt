package com.example.ternakku.data.remote

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Menempelkan header Authorization: Bearer <token> pada setiap request
 * bila token tersedia. Token dibaca ulang tiap request supaya hasil login
 * langsung dipakai tanpa membuat ulang OkHttpClient.
 */
class AuthInterceptor(
    private val tokenProvider: () -> String?
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = tokenProvider()

        if (token.isNullOrBlank()) {
            return chain.proceed(original)
        }

        val authorized = original.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()

        return chain.proceed(authorized)
    }
}
