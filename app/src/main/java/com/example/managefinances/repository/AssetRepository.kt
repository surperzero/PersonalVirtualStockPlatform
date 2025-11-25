package com.example.managefinances.repository

import com.example.managefinances.common.ApiResponse
import com.example.managefinances.model.*

interface AssetRepository {
    suspend fun getPortfolio(): Result<ApiResponse<List<UserPosition>>>
    suspend fun getBalance(): Result<ApiResponse<Balance>>
    suspend fun getTradeHistory(): Result<ApiResponse<List<TradeRecord>>>
    
    // 资产统计分析
    suspend fun getStatistics(): Result<ApiResponse<AssetStatistics>>
    suspend fun getPositionAnalysis(): Result<ApiResponse<PositionAnalysis>>
    suspend fun getProfitCurve(days: Int = 30): Result<ApiResponse<ProfitCurve>>
    suspend fun updateProfit(): Result<ApiResponse<String>>
}
