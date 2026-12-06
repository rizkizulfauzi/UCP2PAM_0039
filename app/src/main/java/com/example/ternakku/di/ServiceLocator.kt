package com.example.ternakku.di

import android.content.Context
import com.example.ternakku.data.local.TokenStorage
import com.example.ternakku.data.remote.ApiClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository

/**
 * Dependency container sederhana untuk satu aplikasi.
 * ViewModel mengambil repository dari sini tanpa perlu Context.
 */
object ServiceLocator {

    private lateinit var tokenStorage: TokenStorage
    private lateinit var apiClient: ApiClient

    lateinit var authRepository: AuthRepository
        private set
    lateinit var hewanRepository: HewanRepository
        private set

    val session: TokenStorage get() = tokenStorage

    fun init(context: Context) {
        if (::tokenStorage.isInitialized) return
        tokenStorage = TokenStorage(context.applicationContext)
        apiClient = ApiClient(tokenProvider = { tokenStorage.token })
        authRepository = AuthRepository(apiClient.authApi, tokenStorage)
        hewanRepository = HewanRepository(apiClient.hewanApi)
    }
}
