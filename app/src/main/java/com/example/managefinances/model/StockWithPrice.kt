package com.example.managefinances.model

/**
 * 股票信息与实时行情组合模型
 */
data class StockWithPrice(
    val stockInfo: StockInfo,
    val price: StockPrice?
) {
    val stockCode: String get() = stockInfo.stockCode
    val stockName: String get() = stockInfo.stockName
    val currentPrice: Double? get() = price?.currentPrice
    val changeRate: Double? get() = price?.changeRate
    val volume: Long? get() = price?.volume
    val turnover: Double? get() = price?.turnover
    
    /**
     * 判断是否上涨
     */
    val isUp: Boolean
        get() = (changeRate ?: 0.0) > 0
    
    /**
     * 判断是否下跌
     */
    val isDown: Boolean
        get() = (changeRate ?: 0.0) < 0
}


