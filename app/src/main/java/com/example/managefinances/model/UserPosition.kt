package com.example.managefinances.model

import java.util.Date

data class UserPosition(
    val positionId: Long,
    val userId: Long,
    val stockId: Long,
    var stockCode: String = "", // 新增，并提供默认值
    var stockName: String = "", // 新增，并提供默认值
    val holdQuantity: Int,
    val avgCost: Double,
    val currentValue: Double?,
    val profitLoss: Double?,
    val createdTime: String,
    val updateTime: String
)