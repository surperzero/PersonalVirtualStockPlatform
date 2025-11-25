package com.example.managefinances.api

import com.example.managefinances.common.ApiResponse
import com.example.managefinances.model.*
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface AssetApiService {
    @GET("api/assets/portfolio")
    suspend fun getPortfolio(): ApiResponse<List<UserPosition>>

    @GET("api/assets/balance")
    suspend fun getBalance(): ApiResponse<Balance>

    @GET("api/assets/history")
    suspend fun getTradeHistory(): ApiResponse<List<TradeRecord>>
    
    /**
     * 获取资产统计
     */
    @GET("api/assets/statistics")
    suspend fun getStatistics(): ApiResponse<AssetStatistics>
    
    /**
     * 获取持仓分析
     */
    @GET("api/assets/position-analysis")
    suspend fun getPositionAnalysis(): ApiResponse<PositionAnalysis>
    
    /**
     * 获取收益曲线
     * @param days 天数，默认30天
     */
    @GET("api/assets/profit-curve")
    suspend fun getProfitCurve(
        @Query("days") days: Int = 30
    ): ApiResponse<ProfitCurve>
    
    /**
     * 更新持仓盈亏（手动刷新）
     */
    @POST("api/assets/update-profit")
    suspend fun updateProfit(): ApiResponse<String>
}