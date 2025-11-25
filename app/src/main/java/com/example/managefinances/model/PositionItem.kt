package com.example.managefinances.model

import com.google.gson.annotations.SerializedName

/**
 * 持倉項目（用於查看高手持倉）
 */
data class PositionItem(
    @SerializedName("stockCode")
    val stockCode: String,
    
    @SerializedName("stockName")
    val stockName: String,
    
    @SerializedName("holdQuantity")
    val holdQuantity: Int,
    
    @SerializedName("avgCost")
    val avgCost: Float,
    
    @SerializedName("currentValue")
    val currentValue: Double,
    
    @SerializedName("profitLoss")
    val profitLoss: Double,
    
    @SerializedName("profitRate")
    val profitRate: Float
)



