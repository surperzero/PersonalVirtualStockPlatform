package com.example.managefinances.repository

import com.example.managefinances.api.StockApiService
import com.example.managefinances.common.ApiResponse
import com.example.managefinances.model.KLineData
import com.example.managefinances.model.StockInfo
import com.example.managefinances.model.StockPrice
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StockRepositoryImpl @Inject constructor(
    private val stockApiService: StockApiService
) : StockRepository {

    private var stockInfoCache: Map<Long, StockInfo>? = null

    override suspend fun getStockList(page: Int, size: Int): Result<ApiResponse<List<StockInfo>>> {
        return try {
            Result.success(stockApiService.getStockList(page, size))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getStockDetails(stockCode: String): Result<ApiResponse<StockInfo>> {
        return try {
            Result.success(stockApiService.getStockDetails(stockCode))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getStockPrices(stockCode: String, period: String): Result<ApiResponse<List<StockPrice>>> {
        return try {
            Result.success(stockApiService.getStockPrices(stockCode, period))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun searchStocks(keyword: String): Result<ApiResponse<List<StockInfo>>> {
        return try {
            Result.success(stockApiService.searchStocks(keyword))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getStockInfoMap(): Result<Map<Long, StockInfo>> {
        if (stockInfoCache != null) {
            return Result.success(stockInfoCache!!)
        }
        return try {
            val response = stockApiService.getStockList(0, 1000) // 获取所有股票
            if (response.code == 200 && response.data != null) {
                val map = response.data.associateBy { it.stockId }
                stockInfoCache = map
                Result.success(map)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getKLineData(stockCode: String, period: String, limit: Int): Result<ApiResponse<List<KLineData>>> {
        return try {
            Result.success(stockApiService.getKLineData(stockCode, period, limit))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getLatestPrice(stockCode: String): Result<StockPrice?> {
        return try {
            val response = stockApiService.getStockPrices(stockCode, "daily")
            if (response.code == 200 && response.data != null && response.data.isNotEmpty()) {
                // 返回最新的价格数据（列表中的第一个）
                Result.success(response.data.first())
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
