package com.example.managefinances.model

import com.google.gson.annotations.SerializedName

/**
 * 资产统计数据模型
 */
data class AssetStatistics(
    @SerializedName("totalAssets")
    val totalAssets: Double,
    
    @SerializedName("availableFunds")
    val availableFunds: Double,
    
    @SerializedName("frozenFunds")
    val frozenFunds: Double,
    
    @SerializedName("positionValue")
    val positionValue: Double,
    
    @SerializedName("totalProfit")
    val totalProfit: Double,
    
    @SerializedName("totalProfitRate")
    val totalProfitRate: Float,
    
    @SerializedName("positionProfit")
    val positionProfit: Double,
    
    @SerializedName("positionProfitRate")
    val positionProfitRate: Float,
    
    @SerializedName("stockCount")
    val stockCount: Int,
    
    @SerializedName("tradeCount")
    val tradeCount: Int,
    
    @SerializedName("winTradeCount")
    val winTradeCount: Int,
    
    @SerializedName("winRate")
    val winRate: Float
)



