package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.ApiResult
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.di.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class HewanFormUiState(
    val hewanId: Int? = null,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia",
    val namaError: String? = null,
    val jenisError: String? = null,
    val tanggalError: String? = null,
    val hargaError: String? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false
) {
    val isEditMode: Boolean get() = hewanId != null
    val title: String get() = if (isEditMode) "Ubah Data Ternak" else "Tambah Ternak"
}

class HewanFormViewModel(
    private val repository: HewanRepository = ServiceLocator.hewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanFormUiState())
    val uiState: StateFlow<HewanFormUiState> = _uiState.asStateFlow()

    private var initialized = false

    /** Dipanggil sekali dari screen; hewanId null berarti mode tambah. */
    fun prepare(hewanId: Int?) {
        if (initialized) return
        initialized = true
        if (hewanId == null) return

        _uiState.update { it.copy(hewanId = hewanId, isLoading = true) }
        viewModelScope.launch {
            when (val result = repository.getById(hewanId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        nama = result.data.nama,
                        jenis = result.data.jenis,
                        tanggalLahir = result.data.tanggalLahir.orEmpty(),
                        harga = result.data.harga.toString(),
                        status = result.data.status
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun onNamaChange(value: String) {
        _uiState.update { it.copy(nama = value, namaError = null, errorMessage = null) }
    }

    fun onJenisChange(value: String) {
        _uiState.update { it.copy(jenis = value, jenisError = null, errorMessage = null) }
    }

    fun onTanggalChange(value: String) {
        _uiState.update { it.copy(tanggalLahir = value, tanggalError = null, errorMessage = null) }
    }

    fun onHargaChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }
        _uiState.update { it.copy(harga = digitsOnly, hargaError = null, errorMessage = null) }
    }

    fun onStatusChange(value: String) {
        _uiState.update { it.copy(status = value) }
    }

    fun save() {
        val state = _uiState.value
        val namaError = if (state.nama.isBlank()) "Nama ternak wajib diisi" else null
        val jenisError = if (state.jenis.isBlank()) "Jenis ternak wajib diisi" else null
        val hariIni = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val tanggalError = when {
            state.tanggalLahir.isBlank() -> "Tanggal lahir wajib dipilih"
            state.tanggalLahir > hariIni -> "Tanggal lahir tidak boleh melebihi hari ini"
            else -> null
        }
        val hargaValue = state.harga.toIntOrNull()
        val hargaError = when {
            state.harga.isBlank() -> "Harga wajib diisi"
            hargaValue == null || hargaValue <= 0 -> "Harga harus lebih dari 0"
            else -> null
        }

        if (namaError != null || jenisError != null || tanggalError != null || hargaError != null) {
            _uiState.update {
                it.copy(
                    namaError = namaError,
                    jenisError = jenisError,
                    tanggalError = tanggalError,
                    hargaError = hargaError
                )
            }
            return
        }

        val request = HewanRequest(
            nama = state.nama.trim(),
            jenis = state.jenis.trim(),
            tanggalLahir = state.tanggalLahir,
            harga = hargaValue ?: 0,
            status = state.status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val result = if (state.hewanId == null) {
                repository.create(request)
            } else {
                repository.update(state.hewanId, request)
            }
            when (result) {
                is ApiResult.Success -> _uiState.update { it.copy(isSaving = false, isSaved = true) }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSaving = false, errorMessage = result.message)
                }
            }
        }
    }
}
