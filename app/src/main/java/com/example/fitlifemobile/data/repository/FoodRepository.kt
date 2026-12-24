package com.example.fitlifemobile.data.repository

import com.example.fitlifemobile.data.model.FoodLogDto
import com.example.fitlifemobile.data.model.FoodLogRequest
import com.example.fitlifemobile.data.remote.ApiService

class FoodRepository(
    private val apiService: ApiService
) {
    suspend fun getFoodLogs(date: String? = null): Result<List<FoodLogDto>> {
        return try {
            val response = apiService.getFoodLogs(date)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Result.success(body.data ?: emptyList())
            } else {
                Result.failure(Exception(body?.message ?: "Gagal memuat catatan makanan"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun addFoodLog(request: FoodLogRequest): Result<FoodLogDto> {
        return try {
            val response = apiService.createFoodLog(request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(body?.message ?: "Gagal menambah makanan"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun updateFoodLog(id: Int, request: FoodLogRequest): Result<FoodLogDto> {
        return try {
            val response = apiService.updateFoodLog(id, request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(body?.message ?: "Gagal memperbarui makanan"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteFoodLog(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteFoodLog(id)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(body?.message ?: "Gagal menghapus makanan"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }
}