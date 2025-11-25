package com.example.managefinances.repository

import com.example.managefinances.common.ApiResponse
import com.example.managefinances.model.KLineData
import com.example.managefinances.model.StockInfo
import com.example.managefinances.model.StockPrice

interface StockRepository {
    suspend fun getStockList(page: Int, size: Int): Result<ApiResponse<List<StockInfo>>>
    suspend fun getStockDetails(stockCode: String): Result<ApiResponse<StockInfo>>
    suspend fun getStockPrices(stockCode: String, period: String): Result<ApiResponse<List<StockPrice>>>
    suspend fun searchStocks(keyword: String): Result<ApiResponse<List<StockInfo>>>
    suspend fun getStockInfoMap(): Result<Map<Long, StockInfo>>
    suspend fun getKLineData(stockCode: String, period: String, limit: Int): Result<ApiResponse<List<KLineData>>>
    
    /**
     * 获取股票最新价格（单个）
     */
    suspend fun getLatestPrice(stockCode: String): Result<StockPrice?>
}
