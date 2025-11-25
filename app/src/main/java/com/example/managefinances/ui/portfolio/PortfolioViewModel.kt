package com.example.managefinances.ui.portfolio

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.managefinances.model.PositionWithPrice
import com.example.managefinances.model.UserPosition
import com.example.managefinances.repository.AssetRepository
import com.example.managefinances.repository.StockRepository
import com.example.managefinances.ui.state.DataState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PortfolioViewModel @Inject constructor(
    private val assetRepository: AssetRepository,
    private val stockRepository: StockRepository
) : ViewModel() {

    private val _portfolio = MutableLiveData<DataState<List<UserPosition>>>()
    val portfolio: LiveData<DataState<List<UserPosition>>> = _portfolio

    private val _portfolioWithPrice = MutableLiveData<DataState<List<PositionWithPrice>>>()
    val portfolioWithPrice: LiveData<DataState<List<PositionWithPrice>>> = _portfolioWithPrice

    fun fetchPortfolio() {
        viewModelScope.launch {
            _portfolio.value = DataState.Loading

            // 首先获取股票信息映射
            val stockInfoMapResult = stockRepository.getStockInfoMap()
            stockInfoMapResult.onFailure {
                _portfolio.value = DataState.Error(it.message ?: "Failed to fetch stock info")
                return@launch
            }
            val stockInfoMap = stockInfoMapResult.getOrThrow()

            // 然后获取持仓信息
            val portfolioResult = assetRepository.getPortfolio()
            portfolioResult.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    val positions = response.data
                    // 将股票信息合并到持仓数据中
                    positions.forEach { position ->
                        stockInfoMap[position.stockId]?.let {
                            position.stockCode = it.stockCode
                            position.stockName = it.stockName
                        }
                    }
                    _portfolio.value = DataState.Success(positions)
                } else {
                    _portfolio.value = DataState.Error(response.message)
                }
            }.onFailure {
                _portfolio.value = DataState.Error(it.message ?: "An unknown error occurred")
            }
        }
    }

    /**
     * 获取持仓列表（带实时价格和计算的盈亏）
     */
    fun fetchPortfolioWithPrice() {
        viewModelScope.launch {
            _portfolioWithPrice.value = DataState.Loading

            // 首先获取股票信息映射
            val stockInfoMapResult = stockRepository.getStockInfoMap()
            stockInfoMapResult.onFailure {
                _portfolioWithPrice.value = DataState.Error(it.message ?: "获取股票信息失败")
                return@launch
            }
            val stockInfoMap = stockInfoMapResult.getOrThrow()

            // 然后获取持仓信息
            val portfolioResult = assetRepository.getPortfolio()
            portfolioResult.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    // 过滤掉持仓数量为 0 的记录
                    val positions = response.data.filter { it.holdQuantity > 0 }
                    
                    if (positions.isEmpty()) {
                        _portfolioWithPrice.value = DataState.Success(emptyList())
                        return@onSuccess
                    }
                    
                    // 将股票信息合并到持仓数据中，并获取实时价格
                    val positionsWithPrice = positions.map { position ->
                        async {
                            // 填充股票代码和名称
                            stockInfoMap[position.stockId]?.let {
                                position.stockCode = it.stockCode
                                position.stockName = it.stockName
                            }
                            
                            // 获取实时价格
                            val priceResult = stockRepository.getLatestPrice(position.stockCode)
                            val currentPrice = priceResult.getOrNull()?.currentPrice
                            
                            android.util.Log.d("PortfolioViewModel", """
                                获取价格 ${position.stockCode}:
                                实时价格: $currentPrice
                                成本价: ${position.avgCost}
                            """.trimIndent())
                            
                            PositionWithPrice(position, currentPrice)
                        }
                    }.map { it.await() }
                    
                    _portfolioWithPrice.value = DataState.Success(positionsWithPrice)
                } else {
                    _portfolioWithPrice.value = DataState.Error(response.message)
                }
            }.onFailure {
                _portfolioWithPrice.value = DataState.Error(it.message ?: "获取持仓失败")
            }
        }
    }
}
