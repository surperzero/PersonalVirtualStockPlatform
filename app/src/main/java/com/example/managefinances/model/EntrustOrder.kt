package com.example.managefinances.model

import java.util.Date

data class EntrustOrder(
    val orderId: Long,
    val userId: Long,
    val stockId: Long,
    val orderType: String,
    val entrustPrice: Double,
    val entrustQuantity: Int,
    val dealQuantity: Int,
    val status: String,
    val createdTime: Date,
    val updateTime: Date
)