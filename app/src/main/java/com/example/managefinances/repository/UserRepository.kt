package com.example.managefinances.repository

import com.example.managefinances.common.ApiResponse
import com.example.managefinances.model.User
import com.example.managefinances.model.request.LoginRequest
import com.example.managefinances.model.request.RegisterRequest
import com.example.managefinances.model.request.UpdatePasswordRequest

interface UserRepository {
    suspend fun login(request: LoginRequest): Result<ApiResponse<String>>
    suspend fun register(request: RegisterRequest): Result<ApiResponse<User>>
    suspend fun getProfile(): Result<ApiResponse<User>>
    suspend fun updatePassword(request: UpdatePasswordRequest): Result<ApiResponse<Unit>>
}