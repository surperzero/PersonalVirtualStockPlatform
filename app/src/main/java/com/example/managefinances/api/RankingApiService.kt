package com.example.managefinances.api

import com.example.managefinances.common.ApiResponse
import com.example.managefinances.model.PositionItem
import com.example.managefinances.model.StockRanking
import com.example.managefinances.model.UserRanking
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * 排行榜 API 服务
 */
interface RankingApiService {
    
    // ========== 用户排行榜 ==========
    
    /**
     * 获取总收益率排行榜
     */
    @GET("api/ranking/profit")
    suspend fun getProfitRanking(
        @Query("limit") limit: Int = 50
    ): ApiResponse<List<UserRanking>>
    
    /**
     * 获取周收益率排行榜
     */
    @GET("api/ranking/profit/week")
    suspend fun getWeekProfitRanking(
        @Query("limit") limit: Int = 50
    ): ApiResponse<List<UserRanking>>
    
    /**
     * 获取月收益率排行榜
     */
    @GET("api/ranking/profit/month")
    suspend fun getMonthProfitRanking(
        @Query("limit") limit: Int = 50
    ): ApiResponse<List<UserRanking>>
    
    /**
     * 获取我的排名
     */
    @GET("api/ranking/my")
    suspend fun getMyRanking(): ApiResponse<UserRanking>
    
    /**
     * 查看用户持仓（高手持仓）
     */
    @GET("api/ranking/positions/{userId}")
    suspend fun getUserPositions(
        @Path("userId") userId: Long
    ): ApiResponse<List<PositionItem>>
    
    // ========== 股票排行榜 ==========
    
    /**
     * 获取涨幅榜
     */
    @GET("api/ranking/stocks/gainers")
    suspend fun getGainersRanking(
        @Query("limit") limit: Int = 20
    ): ApiResponse<List<StockRanking>>
    
    /**
     * 获取跌幅榜
     */
    @GET("api/ranking/stocks/losers")
    suspend fun getLosersRanking(
        @Query("limit") limit: Int = 20
    ): ApiResponse<List<StockRanking>>
    
    /**
     * 获取成交量排行
     */
    @GET("api/ranking/stocks/volume")
    suspend fun getVolumeRanking(
        @Query("limit") limit: Int = 20
    ): ApiResponse<List<StockRanking>>
    
    /**
     * 获取成交额排行
     */
    @GET("api/ranking/stocks/turnover")
    suspend fun getTurnoverRanking(
        @Query("limit") limit: Int = 20
    ): ApiResponse<List<StockRanking>>
}



