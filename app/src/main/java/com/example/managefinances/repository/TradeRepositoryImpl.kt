package com.example.managefinances.repository

import com.example.managefinances.api.TradeApiService
import com.example.managefinances.common.ApiResponse
import com.example.managefinances.model.EntrustOrder
import com.example.managefinances.model.request.BuyRequest
import com.example.managefinances.model.request.SellRequest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TradeRepositoryImpl @Inject constructor(
    private val tradeApiService: TradeApiService
) : TradeRepository {

    override suspend fun buy(request: BuyRequest): Result<ApiResponse<EntrustOrder>> {
        return try {
            Result.success(tradeApiService.buy(request))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun sell(request: SellRequest): Result<ApiResponse<EntrustOrder>> {
        return try {
            Result.success(tradeApiService.sell(request))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getOrders(status: String): Result<ApiResponse<List<EntrustOrder>>> {
        return try {
            Result.success(tradeApiService.getOrders(status))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun cancelOrder(orderId: Long): Result<ApiResponse<Unit>> {
        return try {
            Result.success(tradeApiService.cancelOrder(orderId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
