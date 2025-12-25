package com.example.sitanggapp.data.repository

import com.example.sitanggapp.data.remote.request.ReviewUpsertRequest
import com.example.sitanggapp.data.remote.response.ReviewResponse
import com.example.sitanggapp.data.remote.retrofit.ReviewApiService
import retrofit2.Response

class ReviewRepository(private val api: ReviewApiService) {

    suspend fun getMyReviews(): List<ReviewResponse> {
        val response: Response<List<ReviewResponse>> = api.getMyReviews()
        return if (response.isSuccessful) {
            response.body() ?: emptyList()
        } else {
            val err = response.errorBody()?.string()?.takeIf { it.isNotBlank() }
            throw Exception("Failed to load reviews: ${response.code()} ${response.message()}${if (err != null) " - $err" else ""}")
        }
    }

    suspend fun getReview(id: Int): ReviewResponse {
        val response: Response<ReviewResponse> = api.getReview(id)
        return if (response.isSuccessful) {
            response.body() ?: throw Exception("Failed to load review: empty body")
        } else {
            val err = response.errorBody()?.string()?.takeIf { it.isNotBlank() }
            throw Exception("Failed to load review: ${response.code()} ${response.message()}${if (err != null) " - $err" else ""}")
        }
    }

    suspend fun createReview(
        facilityName: String,
        facilityAddress: String?,
        rating: Int,
        comment: String?
    ): ReviewResponse {
        val response: Response<ReviewResponse> = api.createReview(
            ReviewUpsertRequest(
                facilityName = facilityName,
                facilityAddress = facilityAddress,
                rating = rating,
                comment = comment
            )
        )

        return if (response.isSuccessful) {
            response.body() ?: throw Exception("Failed to create review: empty body")
        } else {
            val err = response.errorBody()?.string()?.takeIf { it.isNotBlank() }
            throw Exception("Failed to create review: ${response.code()} ${response.message()}${if (err != null) " - $err" else ""}")
        }
    }

    suspend fun updateReview(
        id: Int,
        facilityName: String,
        facilityAddress: String?,
        rating: Int,
        comment: String?
    ): ReviewResponse {
        val response: Response<ReviewResponse> = api.updateReview(
            id,
            ReviewUpsertRequest(
                facilityName = facilityName,
                facilityAddress = facilityAddress,
                rating = rating,
                comment = comment
            )
        )

        return if (response.isSuccessful) {
            response.body() ?: throw Exception("Failed to update review: empty body")
        } else {
            val err = response.errorBody()?.string()?.takeIf { it.isNotBlank() }
            throw Exception("Failed to update review: ${response.code()} ${response.message()}${if (err != null) " - $err" else ""}")
        }
    }

    suspend fun deleteReview(id: Int) {
        val response = api.deleteReview(id)
        if (!response.isSuccessful) {
            val err = response.errorBody()?.string()?.takeIf { it.isNotBlank() }
            throw Exception("Failed to delete review: ${response.code()} ${response.message()}${if (err != null) " - $err" else ""}")
        }
    }

    companion object {
        fun getInstance(api: ReviewApiService): ReviewRepository = ReviewRepository(api)
    }
}
