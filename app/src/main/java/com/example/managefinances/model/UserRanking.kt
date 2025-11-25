package com.example.managefinances.model

import com.google.gson.annotations.SerializedName

/**
 * 用戶排行榜數據模型
 */
data class UserRanking(
    @SerializedName("rank")
    val rank: Int,
    
    @SerializedName("userId")
    val userId: Long,
    
    @SerializedName("username")
    val username: String,
    
    @SerializedName("totalAssets")
    val totalAssets: Double,
    
    @SerializedName("totalProfit")
    val totalProfit: Double,
    
    @SerializedName("profitRate")
    val profitRate: Double
)



