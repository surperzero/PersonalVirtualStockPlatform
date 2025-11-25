package com.example.managefinances.repository

import com.example.managefinances.common.ApiResponse
import com.example.managefinances.model.FavoriteStock

/**
 * 自选股数据仓库接口
 */
interface FavoriteRepository {
    
    suspend fun addFavorite(stockCode: String): Result<ApiResponse<String>>
    
    suspend fun removeFavorite(stockCode: String): Result<ApiResponse<String>>
    
    suspend fun getFavoriteList(): Result<ApiResponse<List<FavoriteStock>>>
    
    suspend fun checkFavorite(stockCode: String): Result<ApiResponse<Boolean>>
}



