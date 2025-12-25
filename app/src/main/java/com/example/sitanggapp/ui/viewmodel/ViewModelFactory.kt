package com.example.sitanggapp.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.sitanggapp.data.repository.PengaduanRepository
import com.example.sitanggapp.data.repository.ReviewRepository
import com.example.sitanggapp.data.repository.SaranRepository // Pastikan import ini
import com.example.sitanggapp.data.repository.UserRepository
import com.example.sitanggapp.di.Injection

// Update constructor untuk menerima SaranRepository juga
class ViewModelFactory(
    private val userRepository: UserRepository,
    private val saranRepository: SaranRepository,
    private val pengaduanRepository: PengaduanRepository,
    private val reviewRepository: ReviewRepository
) : ViewModelProvider.NewInstanceFactory() {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(userRepository) as T
            }
            // Tambahkan case untuk SaranViewModel
            modelClass.isAssignableFrom(SaranViewModel::class.java) -> {
                SaranViewModel(saranRepository) as T
            }
            modelClass.isAssignableFrom(PengaduanViewModel::class.java) -> {
                PengaduanViewModel(pengaduanRepository) as T
            }
            modelClass.isAssignableFrom(ReviewViewModel::class.java) -> {
                ReviewViewModel(reviewRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    companion object {
        @JvmStatic
        fun getInstance(context: Context): ViewModelFactory {
            return ViewModelFactory(
                Injection.provideRepository(context),
                Injection.provideSaranRepository(context),
                Injection.providePengaduanRepository(context),
                Injection.provideReviewRepository(context)
            )
        }
    }
}