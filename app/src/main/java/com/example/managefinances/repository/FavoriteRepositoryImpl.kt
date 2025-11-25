package com.example.managefinances.repository

import com.example.managefinances.api.FavoriteApiService
import com.example.managefinances.common.ApiResponse
import com.example.managefinances.model.FavoriteStock
import javax.inject.Inject

/**
 * 自选股数据仓库实现
 */
class FavoriteRepositoryImpl @Inject constructor(
    private val favoriteApiService: FavoriteApiService
) : FavoriteRepository {
    
    override suspend fun addFavorite(stockCode: String): Result<ApiResponse<String>> {
        return try {
            val response = favoriteApiService.addFavorite(stockCode)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun removeFavorite(stockCode: String): Result<ApiResponse<String>> {
        return try {
            val response = favoriteApiService.removeFavorite(stockCode)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getFavoriteList(): Result<ApiResponse<List<FavoriteStock>>> {
        return try {
            val response = favoriteApiService.getFavoriteList()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun checkFavorite(stockCode: String): Result<ApiResponse<Boolean>> {
        return try {
            val response = favoriteApiService.checkFavorite(stockCode)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}



