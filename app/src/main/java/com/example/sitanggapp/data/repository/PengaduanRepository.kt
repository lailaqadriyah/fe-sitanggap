package com.example.sitanggapp.data.repository

import com.example.sitanggapp.data.remote.response.PengaduanResponse
import com.example.sitanggapp.data.remote.retrofit.ApiService
import okhttp3.MultipartBody
import retrofit2.Response

class PengaduanRepository(private val apiService: ApiService) {

    suspend fun getAllPengaduan(): List<PengaduanResponse> {
        val response: Response<List<PengaduanResponse>> = apiService.getAllPengaduan()

        return if (response.isSuccessful) {
            response.body() ?: emptyList()
        } else {
            throw Exception("Failed to load pengaduan: ${response.message()}")
        }
    }

    suspend fun addPengaduan(
        judul: String,
        deskripsi: String,
        latitude: String? = null,
        longitude: String? = null,
        foto: MultipartBody.Part?
    ): PengaduanResponse {
        val response: Response<PengaduanResponse> =
            apiService.addPengaduan(judul, deskripsi, latitude, longitude, foto)

        return if (response.isSuccessful) {
            response.body() ?: throw Exception("Failed to add pengaduan: empty body")
        } else {
            val errorBody = response.errorBody()?.string()?.takeIf { it.isNotBlank() }
            val errorMessage = buildString {
                append("Failed to add pengaduan")
                append(": ")
                append(response.code())
                append(" ")
                append(response.message())
                if (errorBody != null) {
                    append(" - ")
                    append(errorBody)
                }
            }
            throw Exception(errorMessage)
        }
    }

    suspend fun deletePengaduan(id: Int): PengaduanResponse {
        val response: Response<PengaduanResponse> = apiService.deletePengaduan(id)

        return if (response.isSuccessful) {
            response.body() ?: throw Exception("Failed to delete pengaduan: empty body")
        } else {
            throw Exception("Failed to delete pengaduan: ${response.message()}")
        }
    }

    suspend fun updatePengaduan(
        id: Int,
        judul: String,
        deskripsi: String,
        latitude: String?,
        longitude: String?,
        foto: MultipartBody.Part?
    ): PengaduanResponse {
        val response: Response<PengaduanResponse> =
            apiService.updatePengaduan(id, judul, deskripsi, latitude, longitude, foto)

        return if (response.isSuccessful) {
            response.body() ?: throw Exception("Failed to update pengaduan: empty body")
        } else {
            throw Exception("Failed to update pengaduan: ${response.message()}")
        }
    }

    companion object {
        fun getInstance(apiService: ApiService): PengaduanRepository = PengaduanRepository(apiService)
    }
}
