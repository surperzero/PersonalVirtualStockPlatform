package com.example.managefinances.repository

import com.example.managefinances.common.ApiResponse
import com.example.managefinances.model.PositionItem
import com.example.managefinances.model.StockRanking
import com.example.managefinances.model.UserRanking

/**
 * 排行榜数据仓库接口
 */
interface RankingRepository {
    
    // ========== 用户排行榜 ==========
    
    suspend fun getProfitRanking(limit: Int = 50): Result<ApiResponse<List<UserRanking>>>
    
    suspend fun getWeekProfitRanking(limit: Int = 50): Result<ApiResponse<List<UserRanking>>>
    
    suspend fun getMonthProfitRanking(limit: Int = 50): Result<ApiResponse<List<UserRanking>>>
    
    suspend fun getMyRanking(): Result<ApiResponse<UserRanking>>
    
    suspend fun getUserPositions(userId: Long): Result<ApiResponse<List<PositionItem>>>
    
    // ========== 股票排行榜 ==========
    
    suspend fun getGainersRanking(limit: Int = 20): Result<ApiResponse<List<StockRanking>>>
    
    suspend fun getLosersRanking(limit: Int = 20): Result<ApiResponse<List<StockRanking>>>
    
    suspend fun getVolumeRanking(limit: Int = 20): Result<ApiResponse<List<StockRanking>>>
    
    suspend fun getTurnoverRanking(limit: Int = 20): Result<ApiResponse<List<StockRanking>>>
}



