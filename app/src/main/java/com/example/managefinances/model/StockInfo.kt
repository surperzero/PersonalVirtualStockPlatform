package com.example.managefinances.model

import java.util.Date

data class StockInfo(
    val stockId: Long,
    val stockCode: String,
    val stockName: String,
    val marketType: String,
    val industry: String,
    val listingDate: Date?,
    val status: Int,
    val createdTime: String
)