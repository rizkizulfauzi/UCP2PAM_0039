package com.example.ternakku.data.repository

import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.HewanApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HewanRepository(
    private val api: HewanApi
) {

    suspend fun getAll(): ApiResult<List<HewanDto>> = withContext(Dispatchers.IO) {
        try {
            when (val result = api.getAll().toResult("Gagal mengambil data ternak")) {
                is ApiResult.Success -> ApiResult.Success(result.data.data)
                is ApiResult.Error -> result
            }
        } catch (e: Exception) {
            connectionError(e)
        }
    }

    suspend fun getById(id: Int): ApiResult<HewanDto> = withContext(Dispatchers.IO) {
        try {
            when (val result = api.getById(id).toResult("Data ternak tidak ditemukan")) {
                is ApiResult.Success -> {
                    val hewan = result.data.data
                    if (hewan != null) {
                        ApiResult.Success(hewan)
                    } else {
                        ApiResult.Error("Data ternak tidak ditemukan", 404)
                    }
                }
                is ApiResult.Error -> result
            }
        } catch (e: Exception) {
            connectionError(e)
        }
    }

    suspend fun create(request: HewanRequest): ApiResult<HewanDto> = withContext(Dispatchers.IO) {
        try {
            when (val result = api.create(request).toResult("Gagal menyimpan data ternak")) {
                is ApiResult.Success -> result.data.data
                    ?.let { ApiResult.Success(it) }
                    ?: ApiResult.Error("Respons server tidak valid")
                is ApiResult.Error -> result
            }
        } catch (e: Exception) {
            connectionError(e)
        }
    }

    suspend fun update(id: Int, request: HewanRequest): ApiResult<HewanDto> =
        withContext(Dispatchers.IO) {
            try {
                when (val result = api.update(id, request).toResult("Gagal memperbarui data ternak")) {
                    is ApiResult.Success -> result.data.data
                        ?.let { ApiResult.Success(it) }
                        ?: ApiResult.Error("Respons server tidak valid")
                    is ApiResult.Error -> result
                }
            } catch (e: Exception) {
                connectionError(e)
            }
        }

    suspend fun delete(id: Int): ApiResult<String> = withContext(Dispatchers.IO) {
        try {
            when (val result = api.delete(id).toResult("Gagal menghapus data ternak")) {
                is ApiResult.Success -> ApiResult.Success(
                    result.data.message ?: "Data ternak berhasil dihapus"
                )
                is ApiResult.Error -> result
            }
        } catch (e: Exception) {
            connectionError(e)
        }
    }
}
