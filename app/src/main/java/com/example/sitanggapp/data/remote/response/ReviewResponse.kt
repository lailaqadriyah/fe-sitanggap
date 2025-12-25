package com.example.sitanggapp.data.remote.response

import com.google.gson.annotations.SerializedName

data class ReviewResponse(
    @field:SerializedName("id")
    val id: Int? = null,

    @field:SerializedName(value = "user_id", alternate = ["userId"])
    val userId: Int? = null,

    @field:SerializedName(value = "facility_name", alternate = ["facilityName"])
    val facilityName: String? = null,

    @field:SerializedName(value = "facility_address", alternate = ["facilityAddress"])
    val facilityAddress: String? = null,

    @field:SerializedName("rating")
    val rating: Int? = null,

    @field:SerializedName("comment")
    val comment: String? = null,

    @field:SerializedName(value = "created_at", alternate = ["createdAt"])
    val createdAt: String? = null,

    @field:SerializedName(value = "updated_at", alternate = ["updatedAt"])
    val updatedAt: String? = null
)
