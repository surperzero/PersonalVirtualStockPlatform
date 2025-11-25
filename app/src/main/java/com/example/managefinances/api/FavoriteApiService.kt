package com.example.managefinances.api

import com.example.managefinances.common.ApiResponse
import com.example.managefinances.model.FavoriteStock
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * 自选股 API 服务
 */
interface FavoriteApiService {
    
    /**
     * 添加自选股
     */
    @POST("api/favorites/add/{stockCode}")
    suspend fun addFavorite(
        @Path("stockCode") stockCode: String
    ): ApiResponse<String>
    
    /**
     * 移除自选股
     */
    @DELETE("api/favorites/remove/{stockCode}")
    suspend fun removeFavorite(
        @Path("stockCode") stockCode: String
    ): ApiResponse<String>
    
    /**
     * 获取自选股列表
     */
    @GET("api/favorites/list")
    suspend fun getFavoriteList(): ApiResponse<List<FavoriteStock>>
    
    /**
     * 检查是否已添加自选股
     */
    @GET("api/favorites/check/{stockCode}")
    suspend fun checkFavorite(
        @Path("stockCode") stockCode: String
    ): ApiResponse<Boolean>
}



