package com.example.fitlifemobile.data.repository

import com.example.fitlifemobile.data.local.TokenManager
import com.example.fitlifemobile.data.model.ApiResponse
import com.example.fitlifemobile.data.model.AuthData
import com.example.fitlifemobile.data.model.LoginRequest
import com.example.fitlifemobile.data.model.RegisterRequest
import com.example.fitlifemobile.data.model.UserDto
import com.example.fitlifemobile.data.remote.ApiService

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): Result<AuthData> {
        return try {
            val response = apiService.login(LoginRequest(email.trim(), password))
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                tokenManager.saveToken(body.data.token)
                Result.success(body.data)
            } else {
                val message = body?.message ?: "Email atau kata sandi salah"
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun register(name: String, email: String, password: String): Result<AuthData> {
        return try {
            val response = apiService.register(
                RegisterRequest(fullName = name.trim(), email = email.trim(), password = password)
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                tokenManager.saveToken(body.data.token)
                Result.success(body.data)
            } else {
                val message = body?.message ?: "Pendaftaran gagal, silakan coba lagi"
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun getMe(): Result<UserDto> {
        return try {
            val response: retrofit2.Response<ApiResponse<UserDto>> = apiService.getMe()
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(body?.message ?: "Sesi tidak valid"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat profil akun: ${e.localizedMessage}"))
        }
    }

    fun isLoggedIn(): Boolean = !tokenManager.getToken().isNullOrBlank()

    fun logout() {
        tokenManager.clearToken()
    }
}