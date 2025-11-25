package com.example.managefinances.model

import com.google.gson.annotations.SerializedName

/**
 * 持倉分析數據模型
 */
data class PositionAnalysis(
    @SerializedName("stockDistribution")
    val stockDistribution: List<StockDistribution>,
    
    @SerializedName("industryDistribution")
    val industryDistribution: List<IndustryDistribution>
)

data class StockDistribution(
    @SerializedName("stockCode")
    val stockCode: String,
    
    @SerializedName("stockName")
    val stockName: String,
    
    @SerializedName("marketValue")
    val marketValue: Double,
    
    @SerializedName("percentage")
    val percentage: Float,
    
    @SerializedName("profitLoss")
    val profitLoss: Double
)

data class IndustryDistribution(
    @SerializedName("industry")
    val industry: String,
    
    @SerializedName("marketValue")
    val marketValue: Double,
    
    @SerializedName("percentage")
    val percentage: Float,
    
    @SerializedName("stockCount")
    val stockCount: Int
)



