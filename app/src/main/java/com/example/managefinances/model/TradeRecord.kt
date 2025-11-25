package com.example.managefinances.model

import java.util.Date

data class TradeRecord(
    val tradeId: Long,
    val userId: Long,
    val stockId: Long,
    var stockCode: String = "", // 股票代码（如果后端返回）
    var stockName: String = "", // 股票名称（如果后端返回）
    val tradeType: String,
    val tradePrice: Double,
    val tradeQuantity: Int,
    val tradeAmount: Double,
    val fee: Double,
    val tradeTime: Date,
    val status: String
)