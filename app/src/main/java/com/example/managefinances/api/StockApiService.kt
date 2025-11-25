package com.example.managefinances.api

import com.example.managefinances.common.ApiResponse
import com.example.managefinances.model.KLineData
import com.example.managefinances.model.StockInfo
import com.example.managefinances.model.StockPrice
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface StockApiService {
    @GET("api/stocks/list")
    suspend fun getStockList(@Query("page") page: Int, @Query("size") size: Int): ApiResponse<List<StockInfo>>

    @GET("api/stocks/{code}")
    suspend fun getStockDetails(@Path("code") stockCode: String): ApiResponse<StockInfo>

    @GET("api/stocks/{code}/prices")
    suspend fun getStockPrices(@Path("code") stockCode: String, @Query("period") period: String): ApiResponse<List<StockPrice>> // period: "daily", "weekly", "monthly"

    @GET("api/stocks/search")
    suspend fun searchStocks(@Query("keyword") keyword: String): ApiResponse<List<StockInfo>>

    /**
     * 获取K线数据
     * @param code 股票代码
     * @param period 周期类型：day(日K)、week(周K)、month(月K)
     * @param limit 返回条数，默认60条
     */
    @GET("api/stocks/{code}/kline")
    suspend fun getKLineData(
        @Path("code") code: String,
        @Query("period") period: String = "day",
        @Query("limit") limit: Int = 60
    ): ApiResponse<List<KLineData>>
}