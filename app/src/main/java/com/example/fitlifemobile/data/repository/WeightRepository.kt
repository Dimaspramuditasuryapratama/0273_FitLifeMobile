package com.example.fitlifemobile.data.repository

import com.example.fitlifemobile.data.model.WeightLogDto
import com.example.fitlifemobile.data.model.WeightLogRequest
import com.example.fitlifemobile.data.remote.ApiService

class WeightRepository(
    private val apiService: ApiService
) {
    suspend fun getWeightLogs(): Result<List<WeightLogDto>> {
        return try {
            val response = apiService.getWeightLogs()
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Result.success(body.data ?: emptyList())
            } else {
                Result.failure(Exception(body?.message ?: "Gagal memuat riwayat berat badan"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun saveWeightLog(weightKg: Double, logDate: String): Result<WeightLogDto> {
        return try {
            val response = apiService.createWeightLog(
                WeightLogRequest(weightKg = weightKg, logDate = logDate)
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(body?.message ?: "Gagal menyimpan berat badan"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteWeightLog(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteWeightLog(id)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(body?.message ?: "Gagal menghapus catatan berat"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }
}