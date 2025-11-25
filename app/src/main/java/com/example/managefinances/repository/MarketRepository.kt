package com.example.managefinances.repository

import com.example.managefinances.common.ApiResponse
import com.example.managefinances.model.MarketIndex

/**
 * 市场指数数据仓库接口
 */
interface MarketRepository {
    
    suspend fun getAllIndices(): Result<ApiResponse<List<MarketIndex>>>
    
    suspend fun getIndexByCode(indexCode: String): Result<ApiResponse<MarketIndex>>
    
    suspend fun updateIndices(): Result<ApiResponse<String>>
}



