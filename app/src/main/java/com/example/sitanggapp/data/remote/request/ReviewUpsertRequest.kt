package com.example.sitanggapp.data.remote.request

import com.google.gson.annotations.SerializedName

data class ReviewUpsertRequest(
    @SerializedName(value = "facilityName", alternate = ["facility_name"])
    val facilityName: String,

    @SerializedName(value = "facilityAddress", alternate = ["facility_address"])
    val facilityAddress: String? = null,

    @SerializedName("rating")
    val rating: Int,

    @SerializedName("comment")
    val comment: String? = null
)
