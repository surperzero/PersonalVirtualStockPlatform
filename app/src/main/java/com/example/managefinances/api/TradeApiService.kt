package com.example.managefinances.api

import com.example.managefinances.common.ApiResponse
import com.example.managefinances.model.EntrustOrder
import com.example.managefinances.model.request.BuyRequest
import com.example.managefinances.model.request.SellRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface TradeApiService {
    @POST("api/trade/buy")
    suspend fun buy(@Body request: BuyRequest): ApiResponse<EntrustOrder>

    @POST("api/trade/sell")
    suspend fun sell(@Body request: SellRequest): ApiResponse<EntrustOrder>

    @GET("api/trade/orders")
    suspend fun getOrders(@Query("status") status: String): ApiResponse<List<EntrustOrder>> // status: "current", "history"

    @DELETE("api/trade/orders/{id}")
    suspend fun cancelOrder(@Path("id") orderId: Long): ApiResponse<Unit>
}