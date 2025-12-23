package com.example.smartpay.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartpay.data.AppwriteClient
import com.example.smartpay.data.AuthRepository
import io.appwrite.models.User
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AuthRepository()

    var user by mutableStateOf<User<Map<String, Any>>?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)

    // Default null. Akan diisi File atau String URL.
    var avatarData by mutableStateOf<Any?>(null)
        private set

    init {
        checkSession()
    }

    fun checkSession() {
        viewModelScope.launch {
            isLoading = true
            try {
                user = repository.getUser()
                if (user != null) {
                    loadUserProfile()
                }
            } catch (e: Exception) {
                Log.e("AuthVM", "Session Error", e)
            }
            isLoading = false
        }
    }

    fun loadUserProfile() {
        val context = getApplication<Application>().applicationContext

        viewModelScope.launch {
            try {
                // 1. Ambil ID langsung dari server (Fresh)
                val prefs = AppwriteClient.account.getPrefs()
                val avatarId = prefs.data["avatarId"] as? String

                Log.d("AuthVM", "Cek ID di Server: $avatarId")

                if (!avatarId.isNullOrEmpty()) {
                    // KASUS A: ID Ditemukan -> Download/Cache
                    val result = repository.downloadAvatar(context, avatarId)

                    if (result.isSuccess) {
                        avatarData = result.getOrNull()
                        Log.d("AuthVM", "Foto berhasil diload dari file")
                    } else {
                        // Gagal download? Paksa Fallback UI Avatar
                        setFallbackAvatar()
                    }
                } else {
                    // KASUS B: ID Kosong (Foto Hilang) -> Paksa Fallback UI Avatar
                    // JANGAN BIARKAN KOSONG
                    Log.w("AuthVM", "ID Kosong. Menggunakan Fallback.")
                    setFallbackAvatar()
                }
            } catch (e: Exception) {
                Log.e("AuthVM", "Error Load Profile", e)
                setFallbackAvatar()
            }
        }
    }

    private fun setFallbackAvatar() {
        val name = user?.name ?: "User"
        val safeName = name.replace(" ", "+")
        // Generate URL UI Avatar
        avatarData = "https://ui-avatars.com/api/?name=$safeName&background=random&color=fff&size=200&bold=true"
    }

    fun updateAvatar(context: Context, uri: Uri) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            avatarData = uri // Preview instan

            val result = repository.uploadProfilePicture(context, uri)

            if (result.isSuccess) {
                val fileId = result.getOrNull()
                // Sukses Upload -> Download balik untuk memastikan cache
                if (fileId != null) {
                    val dl = repository.downloadAvatar(context, fileId)
                    if (dl.isSuccess) avatarData = dl.getOrNull()

                    Toast.makeText(context, "Foto tersimpan permanen!", Toast.LENGTH_SHORT).show()
                }
            } else {
                errorMessage = "Gagal upload: ${result.exceptionOrNull()?.message}"
                loadUserProfile() // Reset
            }
            isLoading = false
        }
    }

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null // Reset error
            val result = repository.login(email, pass)

            if (result.isSuccess) {
                user = repository.getUser()
                loadUserProfile()
            } else {
                errorMessage = "Login Gagal: ${result.exceptionOrNull()?.message}"
            }
            isLoading = false
        }
    }

    fun register(email: String, pass: String, name: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null // Reset error
            val result = repository.registerUser(email, pass, name)

            if (result.isSuccess) {
                user = repository.getUser()
                loadUserProfile()
            } else {
                errorMessage = "Gagal: ${result.exceptionOrNull()?.message}"
            }
            isLoading = false
        }
    }

    fun logout() {
        user = null
        avatarData = null
        errorMessage = null // Pastikan error bersih saat logout
        viewModelScope.launch { repository.logout() }
    }
}