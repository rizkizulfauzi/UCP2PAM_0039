package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.ternakku.di.ServiceLocator

class ProfileViewModel : ViewModel() {

    val username: String
        get() = ServiceLocator.session.username ?: "Pengguna"

    val userId: String
        get() = ServiceLocator.session.userId ?: "-"

    fun logout() {
        ServiceLocator.authRepository.logout()
    }
}
