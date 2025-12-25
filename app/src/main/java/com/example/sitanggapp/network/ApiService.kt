package com.example.sitanggapp.network

import com.example.sitanggapp.model.PushRequest
import com.example.sitanggapp.model.PushResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @GET("/")
    suspend fun ping(): Response<Map<String, String>>

    @POST("api/notifications/push")
    suspend fun sendPush(@Body body: PushRequest): Response<PushResponse>
}
