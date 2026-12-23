package com.example.fitlifemobile.data.remote

import com.example.fitlifemobile.data.model.ApiResponse
import com.example.fitlifemobile.data.model.AuthData
import com.example.fitlifemobile.data.model.LoginRequest
import com.example.fitlifemobile.data.model.ProfileDto
import com.example.fitlifemobile.data.model.ProfileRequest
import com.example.fitlifemobile.data.model.RegisterRequest
import com.example.fitlifemobile.data.model.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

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
}