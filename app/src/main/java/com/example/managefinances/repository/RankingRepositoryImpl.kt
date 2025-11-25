package com.example.managefinances.repository

import com.example.managefinances.api.RankingApiService
import com.example.managefinances.common.ApiResponse
import com.example.managefinances.model.PositionItem
import com.example.managefinances.model.StockRanking
import com.example.managefinances.model.UserRanking
import javax.inject.Inject

/**
 * 排行榜数据仓库实现
 */
class RankingRepositoryImpl @Inject constructor(
    private val rankingApiService: RankingApiService
) : RankingRepository {
    
    override suspend fun getProfitRanking(limit: Int): Result<ApiResponse<List<UserRanking>>> {
        return try {
            val response = rankingApiService.getProfitRanking(limit)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getWeekProfitRanking(limit: Int): Result<ApiResponse<List<UserRanking>>> {
        return try {
            val response = rankingApiService.getWeekProfitRanking(limit)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getMonthProfitRanking(limit: Int): Result<ApiResponse<List<UserRanking>>> {
        return try {
            val response = rankingApiService.getMonthProfitRanking(limit)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getMyRanking(): Result<ApiResponse<UserRanking>> {
        return try {
            val response = rankingApiService.getMyRanking()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getUserPositions(userId: Long): Result<ApiResponse<List<PositionItem>>> {
        return try {
            val response = rankingApiService.getUserPositions(userId)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getGainersRanking(limit: Int): Result<ApiResponse<List<StockRanking>>> {
        return try {
            val response = rankingApiService.getGainersRanking(limit)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getLosersRanking(limit: Int): Result<ApiResponse<List<StockRanking>>> {
        return try {
            val response = rankingApiService.getLosersRanking(limit)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getVolumeRanking(limit: Int): Result<ApiResponse<List<StockRanking>>> {
        return try {
            val response = rankingApiService.getVolumeRanking(limit)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getTurnoverRanking(limit: Int): Result<ApiResponse<List<StockRanking>>> {
        return try {
            val response = rankingApiService.getTurnoverRanking(limit)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}



