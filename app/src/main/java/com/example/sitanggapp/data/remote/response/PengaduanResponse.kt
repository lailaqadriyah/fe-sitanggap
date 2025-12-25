package com.example.sitanggapp.data.remote.response

import com.google.gson.annotations.SerializedName

data class PengaduanResponse(
    @field:SerializedName("id_pengaduan")
    val idPengaduan: Int? = null,

    @field:SerializedName("judul")
    val judul: String? = null,

    @field:SerializedName("deskripsi")
    val deskripsi: String? = null,

    @field:SerializedName("foto")
    val foto: String? = null,

    @field:SerializedName("latitude")
    val latitude: Double? = null,

    @field:SerializedName("longitude")
    val longitude: Double? = null,

    @field:SerializedName(value = "createdAt", alternate = ["created_at"])
    val createdAt: String? = null,

    @field:SerializedName(value = "updatedAt", alternate = ["updated_at"])
    val updatedAt: String? = null
)
