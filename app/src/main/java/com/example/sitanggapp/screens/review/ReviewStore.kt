package com.example.sitanggapp.screens.review

import androidx.compose.runtime.mutableStateListOf
import java.util.concurrent.atomic.AtomicInteger

data class ReviewItem(
    val id: Int,
    val facilityName: String,
    val facilityAddress: String,
    val rating: Int,
    val comment: String
)

object ReviewStore {
    private val nextId = AtomicInteger(1)

    val reviews = mutableStateListOf<ReviewItem>()

    fun create(
        facilityName: String,
        facilityAddress: String,
        rating: Int,
        comment: String
    ): ReviewItem {
        val item = ReviewItem(
            id = nextId.getAndIncrement(),
            facilityName = facilityName,
            facilityAddress = facilityAddress,
            rating = rating,
            comment = comment
        )
        reviews.add(0, item)
        return item
    }

    fun update(
        id: Int,
        facilityName: String,
        facilityAddress: String,
        rating: Int,
        comment: String
    ) {
        val index = reviews.indexOfFirst { it.id == id }
        if (index >= 0) {
            reviews[index] = ReviewItem(
                id = id,
                facilityName = facilityName,
                facilityAddress = facilityAddress,
                rating = rating,
                comment = comment
            )
        }
    }

    fun delete(id: Int) {
        reviews.removeAll { it.id == id }
    }

    fun find(id: Int): ReviewItem? = reviews.firstOrNull { it.id == id }
}
