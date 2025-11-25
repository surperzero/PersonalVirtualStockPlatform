package com.example.managefinances.repository

import com.example.managefinances.api.AssetApiService
import com.example.managefinances.common.ApiResponse
import com.example.managefinances.model.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AssetRepositoryImpl @Inject constructor(
    private val assetApiService: AssetApiService
) : AssetRepository {

    override suspend fun getPortfolio(): Result<ApiResponse<List<UserPosition>>> {
        return try {
            Result.success(assetApiService.getPortfolio())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getBalance(): Result<ApiResponse<Balance>> {
        return try {
            Result.success(assetApiService.getBalance())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getTradeHistory(): Result<ApiResponse<List<TradeRecord>>> {
        return try {
            Result.success(assetApiService.getTradeHistory())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getStatistics(): Result<ApiResponse<AssetStatistics>> {
        return try {
            Result.success(assetApiService.getStatistics())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPositionAnalysis(): Result<ApiResponse<PositionAnalysis>> {
        return try {
            Result.success(assetApiService.getPositionAnalysis())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getProfitCurve(days: Int): Result<ApiResponse<ProfitCurve>> {
        return try {
            Result.success(assetApiService.getProfitCurve(days))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateProfit(): Result<ApiResponse<String>> {
        return try {
            Result.success(assetApiService.updateProfit())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
