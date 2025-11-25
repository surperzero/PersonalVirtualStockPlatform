package com.example.managefinances.api

import com.example.managefinances.common.ApiResponse
import com.example.managefinances.model.MarketIndex
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * 大盘指数 API 服务
 */
interface MarketApiService {
    
    /**
     * 获取所有大盘指数
     */
    @GET("api/market/indices")
    suspend fun getAllIndices(): ApiResponse<List<MarketIndex>>
    
    /**
     * 获取指定指数
     */
    @GET("api/market/indices/{code}")
    suspend fun getIndexByCode(
        @Path("code") indexCode: String
    ): ApiResponse<MarketIndex>
    
    /**
     * 更新指数数据（管理员功能）
     */
    @POST("api/market/indices/update")
    suspend fun updateIndices(): ApiResponse<String>
}



