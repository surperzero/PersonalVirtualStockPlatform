package com.example.managefinances.model

/**
 * 持仓与实时价格组合模型
 */
data class PositionWithPrice(
    val position: UserPosition,
    val currentPrice: Double?
) {
    // 股票代码和名称
    val stockCode: String get() = position.stockCode
    val stockName: String get() = position.stockName
    
    // 持有数量
    val holdQuantity: Int get() = position.holdQuantity
    
    // 成本价
    val avgCost: Double get() = position.avgCost
    
    // 当前价格（优先使用实时价格，否则使用成本价）
    val realCurrentPrice: Double
        get() = currentPrice ?: avgCost
    
    // 市值 = 当前价格 × 持有数量
    val marketValue: Double
        get() = realCurrentPrice * holdQuantity
    
    // 成本 = 成本价 × 持有数量
    val totalCost: Double
        get() = avgCost * holdQuantity
    
    // 盈亏金额 = 市值 - 成本
    val profitLoss: Double
        get() = marketValue - totalCost
    
    // 盈亏率 = 盈亏金额 / 成本
    val profitLossRate: Double
        get() = if (totalCost > 0) (profitLoss / totalCost) * 100 else 0.0
    
    // 是否盈利
    val isProfit: Boolean
        get() = profitLoss > 0
    
    // 是否亏损
    val isLoss: Boolean
        get() = profitLoss < 0
}

