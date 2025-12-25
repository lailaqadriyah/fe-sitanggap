package com.example.sitanggapp.data.remote.retrofit

import com.example.sitanggapp.data.remote.request.ReviewUpsertRequest
import com.example.sitanggapp.data.remote.response.ReviewResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ReviewApiService {
    @GET("api/reviews")
    suspend fun getMyReviews(): Response<List<ReviewResponse>>

    @GET("api/reviews/{id}")
    suspend fun getReview(@Path("id") id: Int): Response<ReviewResponse>

    @POST("api/reviews")
    suspend fun createReview(@Body body: ReviewUpsertRequest): Response<ReviewResponse>

    @PUT("api/reviews/{id}")
    suspend fun updateReview(
        @Path("id") id: Int,
        @Body body: ReviewUpsertRequest
    ): Response<ReviewResponse>

    @DELETE("api/reviews/{id}")
    suspend fun deleteReview(@Path("id") id: Int): Response<Map<String, String>>
}
