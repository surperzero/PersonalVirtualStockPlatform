package com.example.managefinances.model

import com.google.gson.annotations.SerializedName

/**
 * 收益曲線數據模型
 */
data class ProfitCurve(
    @SerializedName("dataPoints")
    val dataPoints: List<ProfitDataPoint>,
    
    @SerializedName("maxProfit")
    val maxProfit: Double,
    
    @SerializedName("maxProfitRate")
    val maxProfitRate: Float,
    
    @SerializedName("maxDrawdown")
    val maxDrawdown: Float
)

data class ProfitDataPoint(
    @SerializedName("date")
    val date: String,
    
    @SerializedName("totalAssets")
    val totalAssets: Double,
    
    @SerializedName("profit")
    val profit: Double,
    
    @SerializedName("profitRate")
    val profitRate: Float
)



