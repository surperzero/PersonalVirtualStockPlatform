package com.example.managefinances.model

import com.google.gson.annotations.SerializedName

/**
 * K线数据模型
 * 用于表示股票K线图数据（开盘价、收盘价、最高价、最低价、成交量等）
 */
data class KLineData(
    /**
     * 开盘价
     */
    @SerializedName("open")
    val open: Float,
    
    /**
     * 收盘价
     */
    @SerializedName("close")
    val close: Float,
    
    /**
     * 最高价
     */
    @SerializedName("high")
    val high: Float,
    
    /**
     * 最低价
     */
    @SerializedName("low")
    val low: Float,
    
    /**
     * 成交量
     */
    @SerializedName("volume")
    val volume: Long,
    
    /**
     * 时间戳（格式：yyyy-MM-dd HH:mm:ss）
     */
    @SerializedName("timestamp")
    val timestamp: String,
    
    /**
     * 涨跌幅（百分比）
     */
    @SerializedName("changeRate")
    val changeRate: Float = 0f
)


