package com.example.managefinances.model

import com.google.gson.annotations.SerializedName

/**
 * 股票排行榜數據模型
 */
data class StockRanking(
    @SerializedName("rank")
    val rank: Int,
    
    @SerializedName("stockCode")
    val stockCode: String,
    
    @SerializedName("stockName")
    val stockName: String,
    
    @SerializedName("currentPrice")
    val currentPrice: Float,
    
    @SerializedName("changeRate")
    val changeRate: Float,
    
    @SerializedName("volume")
    val volume: Long,
    
    @SerializedName("turnover")
    val turnover: Double
)



