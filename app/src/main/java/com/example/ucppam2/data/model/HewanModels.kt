package com.example.ucppam2.data.model

import com.google.gson.annotations.SerializedName

data class HewanDto(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

data class HewanListResponse(
    val success: Boolean,
    val message: String,
    val data: List<HewanDto> = emptyList()
)

data class HewanSingleResponse(
    val success: Boolean,
    val message: String,
    val data: HewanDto? = null
)

data class DeleteResponse(
    val success: Boolean,
    val message: String
)