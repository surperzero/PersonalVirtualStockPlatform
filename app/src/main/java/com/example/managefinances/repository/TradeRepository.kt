package com.example.managefinances.repository

import com.example.managefinances.common.ApiResponse
import com.example.managefinances.model.EntrustOrder
import com.example.managefinances.model.request.BuyRequest
import com.example.managefinances.model.request.SellRequest

interface TradeRepository {
    suspend fun buy(request: BuyRequest): Result<ApiResponse<EntrustOrder>>
    suspend fun sell(request: SellRequest): Result<ApiResponse<EntrustOrder>>
    suspend fun getOrders(status: String): Result<ApiResponse<List<EntrustOrder>>>
    suspend fun cancelOrder(orderId: Long): Result<ApiResponse<Unit>>
}
