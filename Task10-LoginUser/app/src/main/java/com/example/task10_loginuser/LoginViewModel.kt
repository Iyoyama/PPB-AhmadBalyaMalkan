package com.example.task10_loginuser

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: UserRepository
) : ViewModel() {

    var username by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var pesan by mutableStateOf("")
        private set

    var berhasil by mutableStateOf(false)
        private set

    var loading by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            repository.buatUserDummy()
        }
    }

    fun updateUsername(value: String) {
        username = value
        pesan = ""
    }

    fun updatePassword(value: String) {
        password = value
        pesan = ""
    }

    fun login() {
        if (loading) return

        if (username.isBlank() || password.isBlank()) {
            berhasil = false
            pesan = "Username dan password wajib diisi!"
            return
        }

        loading = true
        viewModelScope.launch {
            try {
                berhasil = repository.login(
                    username.trim(),
                    password
                )

                pesan = if (berhasil) {
                    "Login Berhasil! Selamat datang, ${username.trim()}!"
                } else {
                    "Username atau Password Salah. Coba lagi!"
                }
            } catch (e: Exception) {
                berhasil = false
                pesan = "Terjadi kesalahan saat login."
            } finally {
                loading = false
            }
        }
    }
}
