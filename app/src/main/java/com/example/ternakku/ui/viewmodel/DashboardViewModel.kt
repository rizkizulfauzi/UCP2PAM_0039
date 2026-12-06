package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.repository.ApiResult
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.di.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val items: List<HewanDto> = emptyList(),
    val sessionExpired: Boolean = false
) {
    val totalTernak: Int get() = items.size
    val totalTersedia: Int get() = items.count { it.status.equals("tersedia", ignoreCase = true) }
    val totalTerjual: Int get() = items.count { it.status.equals("terjual", ignoreCase = true) }
    val nilaiTersedia: Int get() = items
        .filter { it.status.equals("tersedia", ignoreCase = true) }
        .sumOf { it.harga }
    val nilaiTotal: Int get() = items.sumOf { it.harga }
    val recentItems: List<HewanDto> get() = items.take(3)
}

class DashboardViewModel(
    private val repository: HewanRepository = ServiceLocator.hewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getAll()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, items = result.data, sessionExpired = false)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.message,
                        sessionExpired = result.isUnauthorized
                    )
                }
            }
        }
    }
}
