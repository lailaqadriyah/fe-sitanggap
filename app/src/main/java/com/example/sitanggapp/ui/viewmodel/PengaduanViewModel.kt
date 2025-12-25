package com.example.sitanggapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import okhttp3.MultipartBody
import kotlinx.coroutines.launch
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.example.sitanggapp.data.remote.response.PengaduanResponse
import com.example.sitanggapp.data.repository.PengaduanRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.RequestBody
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sitanggapp.data.repository.UserRepository
import kotlinx.coroutines.launch

class PengaduanViewModel(private val repository: PengaduanRepository) : ViewModel() {

    private val _listPengaduan = MutableLiveData<List<PengaduanResponse>>()
    val listPengaduan: LiveData<List<PengaduanResponse>> = _listPengaduan

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _uploadResult = MutableLiveData<Result<PengaduanResponse>>()
    val uploadResult: LiveData<Result<PengaduanResponse>> = _uploadResult

    private val _updateResult = MutableLiveData<Result<PengaduanResponse>>()
    val updateResult: LiveData<Result<PengaduanResponse>> = _updateResult

    // Fungsi mengambil data pengaduan
    fun getPengaduan() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.getAllPengaduan()
                _listPengaduan.value = response
            } catch (e: Exception) {
                // Handle error, misalnya tampilkan toast
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Fungsi kirim pengaduan
    fun uploadPengaduan(
        judul: String,
        deskripsi: String,
        latitude: String?= null,
        longitude: String?= null,
        foto: MultipartBody.Part?,
        navController: NavController? = null,
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.addPengaduan(judul, deskripsi, latitude, longitude, foto)
                _uploadResult.value = Result.success(response)
                getPengaduan() // Refresh list setelah upload
                navController?.navigate("pengaduan") {
                    launchSingleTop = true
                    popUpTo("pengaduan") { inclusive = false }
                }
            } catch (e: Exception) {
                _uploadResult.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Fungsi untuk menghapus pengaduan
    fun deletePengaduan(id: Int, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                repository.deletePengaduan(id)
                onSuccess()
                // Di sini sebaiknya panggil ulang fungsi fetchPengaduan() agar list diperbarui otomatis
            } catch (e: Exception) {
                onError(e.message ?: "Gagal menghapus pengaduan")
            }
        }
    }

    // Fungsi untuk mengedit pengaduan
    fun updatePengaduan(
        id: Int,
        judul: String,
        deskripsi: String,
        latitude: String?,
        longitude: String?,
        foto: MultipartBody.Part?
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.updatePengaduan(id, judul, deskripsi, latitude, longitude, foto)
                _updateResult.value = Result.success(response)
                getPengaduan()
            } catch (e: Exception) {
                _updateResult.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }
}