package com.example.fitlifemobile.data.repository

import com.example.fitlifemobile.data.model.ProfileDto
import com.example.fitlifemobile.data.model.ProfileRequest
import com.example.fitlifemobile.data.remote.ApiService

class ProfileRepository(
    private val apiService: ApiService
) {
    suspend fun getProfile(): Result<ProfileDto> {
        return try {
            val response = apiService.getProfile()
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(body?.message ?: "Profil belum dilengkapi"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat profil: ${e.localizedMessage}"))
        }
    }

    suspend fun saveProfile(request: ProfileRequest): Result<ProfileDto> {
        return try {
            val response = apiService.updateProfile(request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(body?.message ?: "Gagal menyimpan profil"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }
}