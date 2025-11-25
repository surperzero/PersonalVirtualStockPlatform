package com.example.managefinances.model

import java.util.Date

data class StockPrice(
    val priceId: Long,
    val stockId: Long,
    val currentPrice: Double,
    val openPrice: Double,
    val highPrice: Double,
    val lowPrice: Double,
    val volume: Long,
    val turnover: Double,
    val priceTime: Date,
    val changeRate: Double
)