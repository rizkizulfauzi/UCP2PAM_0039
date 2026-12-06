package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

data class HewanDto(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia",
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

/** GET /hewan -> { success, message, data: [ ... ] } */
data class HewanListResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val data: List<HewanDto> = emptyList()
)

/** GET/POST/PUT /hewan -> { success, message, data: { ... } } */
data class HewanItemResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val data: HewanDto? = null
)

data class MessageResponse(
    val success: Boolean? = null,
    val message: String? = null
)
