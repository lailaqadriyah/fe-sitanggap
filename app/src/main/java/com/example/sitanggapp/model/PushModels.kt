package com.example.sitanggapp.model

data class PushRequest(
    val token: String,
    val title: String? = null,
    val body: String? = null
)

data class PushResponse(
    val message: String,
    val messageId: String? = null
)
