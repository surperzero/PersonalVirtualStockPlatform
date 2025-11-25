package com.example.managefinances.model.request

data class BuyRequest(
    val stockCode: String,
    val quantity: Int,
    val price: Double?, // 限价单价格
    val orderType: String // "market" or "limit"
)