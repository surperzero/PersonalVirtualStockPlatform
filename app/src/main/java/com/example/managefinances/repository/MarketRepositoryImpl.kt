package com.example.managefinances.repository

import com.example.managefinances.api.MarketApiService
import com.example.managefinances.common.ApiResponse
import com.example.managefinances.model.MarketIndex
import javax.inject.Inject

/**
 * 市场指数数据仓库实现
 */
class MarketRepositoryImpl @Inject constructor(
    private val marketApiService: MarketApiService
) : MarketRepository {
    
    override suspend fun getAllIndices(): Result<ApiResponse<List<MarketIndex>>> {
        return try {
            val response = marketApiService.getAllIndices()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getIndexByCode(indexCode: String): Result<ApiResponse<MarketIndex>> {
        return try {
            val response = marketApiService.getIndexByCode(indexCode)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun updateIndices(): Result<ApiResponse<String>> {
        return try {
            val response = marketApiService.updateIndices()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}



