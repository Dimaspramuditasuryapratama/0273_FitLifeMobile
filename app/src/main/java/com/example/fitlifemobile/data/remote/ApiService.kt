package com.example.fitlifemobile.data.remote

import com.example.fitlifemobile.data.model.ApiResponse
import com.example.fitlifemobile.data.model.AuthData
import com.example.fitlifemobile.data.model.FoodLogDto
import com.example.fitlifemobile.data.model.FoodLogRequest
import com.example.fitlifemobile.data.model.LoginRequest
import com.example.fitlifemobile.data.model.ProfileDto
import com.example.fitlifemobile.data.model.ProfileRequest
import com.example.fitlifemobile.data.model.RegisterRequest
import com.example.fitlifemobile.data.model.UserDto
import com.example.fitlifemobile.data.model.WeightLogDto
import com.example.fitlifemobile.data.model.WeightLogRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<AuthData>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<AuthData>>

    @GET("auth/me")
    suspend fun getMe(): Response<ApiResponse<UserDto>>

    @GET("profile")
    suspend fun getProfile(): Response<ApiResponse<ProfileDto>>

    @PUT("profile")
    suspend fun updateProfile(@Body request: ProfileRequest): Response<ApiResponse<ProfileDto>>

    @GET("food-logs")
    suspend fun getFoodLogs(@Query("date") date: String? = null): Response<ApiResponse<List<FoodLogDto>>>

    @POST("food-logs")
    suspend fun createFoodLog(@Body request: FoodLogRequest): Response<ApiResponse<FoodLogDto>>

    @PUT("food-logs/{id}")
    suspend fun updateFoodLog(
        @Path("id") id: Int,
        @Body request: FoodLogRequest
    ): Response<ApiResponse<FoodLogDto>>

    @DELETE("food-logs/{id}")
    suspend fun deleteFoodLog(@Path("id") id: Int): Response<ApiResponse<Unit>>

    @GET("weight-logs")
    suspend fun getWeightLogs(): Response<ApiResponse<List<WeightLogDto>>>

    @POST("weight-logs")
    suspend fun createWeightLog(@Body request: WeightLogRequest): Response<ApiResponse<WeightLogDto>>

    @DELETE("weight-logs/{id}")
    suspend fun deleteWeightLog(@Path("id") id: Int): Response<ApiResponse<Unit>>
}