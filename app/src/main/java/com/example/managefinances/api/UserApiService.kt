package com.example.managefinances.api

import com.example.managefinances.common.ApiResponse
import com.example.managefinances.model.User
import com.example.managefinances.model.request.LoginRequest
import com.example.managefinances.model.request.RegisterRequest
import com.example.managefinances.model.request.UpdatePasswordRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

interface UserApiService {
    @POST("api/user/register")
    suspend fun register(@Body request: RegisterRequest): ApiResponse<User>

    @POST("api/user/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<String> // 假设返回Token

    @GET("api/user/profile")
    suspend fun getProfile(): ApiResponse<User>

    @PUT("api/user/password")
    suspend fun updatePassword(@Body request: UpdatePasswordRequest): ApiResponse<Unit>
}