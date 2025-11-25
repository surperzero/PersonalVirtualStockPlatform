package com.example.managefinances.ui.history

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.managefinances.model.TradeRecord
import com.example.managefinances.repository.AssetRepository
import com.example.managefinances.repository.StockRepository
import com.example.managefinances.ui.state.DataState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 交易历史 ViewModel
 */
@HiltViewModel
class TradeHistoryViewModel @Inject constructor(
    private val assetRepository: AssetRepository,
    private val stockRepository: StockRepository
) : ViewModel() {

    private val _tradeHistory = MutableLiveData<DataState<List<TradeRecord>>>()
    val tradeHistory: LiveData<DataState<List<TradeRecord>>> = _tradeHistory

    /**
     * 加载交易历史
     */
    fun loadTradeHistory() {
        viewModelScope.launch {
            _tradeHistory.value = DataState.Loading
            
            // 首先获取股票信息映射
            val stockInfoMapResult = stockRepository.getStockInfoMap()
            stockInfoMapResult.onFailure {
                _tradeHistory.value = DataState.Error("获取股票信息失败: ${it.message}")
                return@launch
            }
            val stockInfoMap = stockInfoMapResult.getOrThrow()
            
            // 然后获取交易记录
            val result = assetRepository.getTradeHistory()
            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    // 填充股票代码和名称
                    val records = response.data.map { record ->
                        stockInfoMap[record.stockId]?.let { stockInfo ->
                            record.copy(
                                stockCode = stockInfo.stockCode,
                                stockName = stockInfo.stockName
                            )
                        } ?: record
                    }
                    _tradeHistory.value = DataState.Success(records)
                } else {
                    _tradeHistory.value = DataState.Error(response.message)
                }
            }.onFailure { e ->
                _tradeHistory.value = DataState.Error(e.message ?: "加载交易历史失败")
            }
        }
    }
}



