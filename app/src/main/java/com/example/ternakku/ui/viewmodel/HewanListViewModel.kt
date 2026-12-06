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

enum class StatusFilter(val label: String) {
    SEMUA("Semua"),
    TERSEDIA("Tersedia"),
    TERJUAL("Terjual")
}

data class HewanListUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val items: List<HewanDto> = emptyList(),
    val query: String = "",
    val filter: StatusFilter = StatusFilter.SEMUA,
    val sessionExpired: Boolean = false
) {
    val filteredItems: List<HewanDto>
        get() = items.filter { hewan ->
            val matchQuery = query.isBlank() ||
                hewan.nama.contains(query, ignoreCase = true) ||
                hewan.jenis.contains(query, ignoreCase = true)
            val matchFilter = when (filter) {
                StatusFilter.SEMUA -> true
                StatusFilter.TERSEDIA -> hewan.status.equals("tersedia", ignoreCase = true)
                StatusFilter.TERJUAL -> hewan.status.equals("terjual", ignoreCase = true)
            }
            matchQuery && matchFilter
        }
}

class HewanListViewModel(
    private val repository: HewanRepository = ServiceLocator.hewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanListUiState())
    val uiState: StateFlow<HewanListUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load(isRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = !isRefresh, isRefreshing = isRefresh, errorMessage = null)
            }
            when (val result = repository.getAll()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        items = result.data,
                        sessionExpired = false
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = result.message,
                        sessionExpired = result.isUnauthorized
                    )
                }
            }
        }
    }

    fun onQueryChange(value: String) {
        _uiState.update { it.copy(query = value) }
    }

    fun onFilterChange(filter: StatusFilter) {
        _uiState.update { it.copy(filter = filter) }
    }
}
