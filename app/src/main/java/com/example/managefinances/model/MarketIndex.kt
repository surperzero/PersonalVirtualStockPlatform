package com.example.managefinances.model

import com.google.gson.annotations.SerializedName

/**
 * 大盘指数数据模型
 */
data class MarketIndex(
    @SerializedName("indexId")
    val indexId: Long? = null,
    
    @SerializedName("indexCode")
    val indexCode: String,
    
    @SerializedName("indexName")
    val indexName: String,
    
    @SerializedName("currentValue")
    val currentValue: Float,
    
    @SerializedName("openValue")
    val openValue: Float,
    
    @SerializedName("highValue")
    val highValue: Float,
    
    @SerializedName("lowValue")
    val lowValue: Float,
    
    @SerializedName("changeValue")
    val changeValue: Float,
    
    @SerializedName("changeRate")
    val changeRate: Float,
    
    @SerializedName("volume")
    val volume: Long,
    
    @SerializedName("turnover")
    val turnover: Double,
    
    @SerializedName("updateTime")
    val updateTime: String,
    
    @SerializedName("createdTime")
    val createdTime: String? = null
)



