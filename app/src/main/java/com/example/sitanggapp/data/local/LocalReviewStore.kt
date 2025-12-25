package com.example.sitanggapp.data.local

import android.content.Context
import com.example.sitanggapp.data.remote.response.ReviewResponse
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LocalReviewStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getAll(): List<ReviewResponse> {
        val json = prefs.getString(KEY_REVIEWS, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<ReviewResponse>>() {}.type
            gson.fromJson<List<ReviewResponse>>(json, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun getById(id: Int): ReviewResponse? {
        return getAll().firstOrNull { it.id == id }
    }

    fun create(
        facilityName: String,
        facilityAddress: String?,
        rating: Int,
        comment: String?
    ): ReviewResponse {
        val now = nowString()
        val newId = nextId()

        val review = ReviewResponse(
            id = newId,
            userId = null,
            facilityName = facilityName,
            facilityAddress = facilityAddress,
            rating = rating,
            comment = comment,
            createdAt = now,
            updatedAt = now
        )

        val list = getAll().toMutableList()
        list.add(0, review)
        saveAll(list)
        return review
    }

    fun update(
        id: Int,
        facilityName: String,
        facilityAddress: String?,
        rating: Int,
        comment: String?
    ): ReviewResponse? {
        val list = getAll().toMutableList()
        val idx = list.indexOfFirst { it.id == id }
        if (idx < 0) return null

        val old = list[idx]
        val updated = old.copy(
            facilityName = facilityName,
            facilityAddress = facilityAddress,
            rating = rating,
            comment = comment,
            updatedAt = nowString()
        )

        list[idx] = updated
        saveAll(list)
        return updated
    }

    fun delete(id: Int): Boolean {
        val list = getAll().toMutableList()
        val removed = list.removeAll { it.id == id }
        if (removed) saveAll(list)
        return removed
    }

    private fun saveAll(list: List<ReviewResponse>) {
        prefs.edit().putString(KEY_REVIEWS, gson.toJson(list)).apply()
    }

    private fun nextId(): Int {
        val current = prefs.getInt(KEY_NEXT_ID, 1)
        prefs.edit().putInt(KEY_NEXT_ID, current + 1).apply()
        return current
    }

    private fun nowString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return sdf.format(Date())
    }

    private companion object {
        private const val PREF_NAME = "local_reviews"
        private const val KEY_REVIEWS = "reviews_json"
        private const val KEY_NEXT_ID = "next_id"
    }
}
