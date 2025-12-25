package com.example.sitanggapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sitanggapp.data.remote.response.ReviewResponse
import com.example.sitanggapp.data.repository.ReviewRepository
import kotlinx.coroutines.launch

class ReviewViewModel(private val repository: ReviewRepository) : ViewModel() {

    private val _listReview = MutableLiveData<List<ReviewResponse>>()
    val listReview: LiveData<List<ReviewResponse>> = _listReview

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _submitResult = MutableLiveData<Result<ReviewResponse>>()
    val submitResult: LiveData<Result<ReviewResponse>> = _submitResult

    private val _detail = MutableLiveData<Result<ReviewResponse>>()
    val detail: LiveData<Result<ReviewResponse>> = _detail

    fun getMyReviews() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _listReview.value = repository.getMyReviews()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun getReview(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _detail.value = Result.success(repository.getReview(id))
            } catch (e: Exception) {
                _detail.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createReview(facilityName: String, facilityAddress: String?, rating: Int, comment: String?) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.createReview(facilityName, facilityAddress, rating, comment)
                _submitResult.value = Result.success(res)
            } catch (e: Exception) {
                _submitResult.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateReview(id: Int, facilityName: String, facilityAddress: String?, rating: Int, comment: String?) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.updateReview(id, facilityName, facilityAddress, rating, comment)
                _submitResult.value = Result.success(res)
            } catch (e: Exception) {
                _submitResult.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteReview(id: Int, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                repository.deleteReview(id)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Gagal menghapus review")
            }
        }
    }
}
