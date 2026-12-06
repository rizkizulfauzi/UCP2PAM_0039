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

data class HewanDetailUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val hewan: HewanDto? = null,
    val isDeleting: Boolean = false,
    val deleteError: String? = null,
    val isDeleted: Boolean = false,
    val sessionExpired: Boolean = false
)

class HewanDetailViewModel(
    private val repository: HewanRepository = ServiceLocator.hewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanDetailUiState())
    val uiState: StateFlow<HewanDetailUiState> = _uiState.asStateFlow()

    private var loadedId: Int? = null

    fun load(id: Int, force: Boolean = false) {
        if (!force && loadedId == id && _uiState.value.hewan != null) return
        loadedId = id
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getById(id)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, hewan = result.data, sessionExpired = false)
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

    fun delete() {
        val hewan = _uiState.value.hewan ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, deleteError = null) }
            when (val result = repository.delete(hewan.id)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isDeleting = false, isDeleted = true)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isDeleting = false, deleteError = result.message)
                }
            }
        }
    }
}
