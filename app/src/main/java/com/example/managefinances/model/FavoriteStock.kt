package com.example.managefinances.model

import com.google.gson.annotations.SerializedName

/**
 * 自選股數據模型
 */
data class FavoriteStock(
    @SerializedName("favoriteId")
    val favoriteId: Long,
    
    @SerializedName("stockCode")
    val stockCode: String,
    
    @SerializedName("stockName")
    val stockName: String,
    
    @SerializedName("currentPrice")
    val currentPrice: Float,
    
    @SerializedName("changeRate")
    val changeRate: Float,
    
    @SerializedName("createdTime")
    val createdTime: String
)



