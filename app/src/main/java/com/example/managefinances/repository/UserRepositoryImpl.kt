package com.example.managefinances.repository

import com.example.managefinances.api.UserApiService
import com.example.managefinances.common.ApiResponse
import com.example.managefinances.model.User
import com.example.managefinances.model.request.LoginRequest
import com.example.managefinances.model.request.RegisterRequest
import com.example.managefinances.model.request.UpdatePasswordRequest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userApiService: UserApiService
) : UserRepository {

    override suspend fun login(request: LoginRequest): Result<ApiResponse<String>> {
        return try {
            val response = userApiService.login(request)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun register(request: RegisterRequest): Result<ApiResponse<User>> {
        return try {
            val response = userApiService.register(request)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getProfile(): Result<ApiResponse<User>> {
        return try {
            val response = userApiService.getProfile()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updatePassword(request: UpdatePasswordRequest): Result<ApiResponse<Unit>> {
        return try {
            val response = userApiService.updatePassword(request)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}