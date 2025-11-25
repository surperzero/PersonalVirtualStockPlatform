package com.example.managefinances.ui.stock

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.managefinances.model.KLineData
import com.example.managefinances.model.StockInfo
import com.example.managefinances.repository.StockRepository
import com.example.managefinances.ui.state.DataState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 股票详情 ViewModel
 */
@HiltViewModel
class StockDetailViewModel @Inject constructor(
    private val stockRepository: StockRepository
) : ViewModel() {

    // K线数据
    private val _klineData = MutableLiveData<DataState<List<KLineData>>>()
    val klineData: LiveData<DataState<List<KLineData>>> = _klineData

    // 股票基本信息
    private val _stockInfo = MutableLiveData<DataState<StockInfo>>()
    val stockInfo: LiveData<DataState<StockInfo>> = _stockInfo

    // 当前选择的周期
    private val _currentPeriod = MutableLiveData<String>()
    val currentPeriod: LiveData<String> = _currentPeriod

    init {
        _currentPeriod.value = "day"
    }

    /**
     * 加载股票基本信息
     */
    fun loadStockInfo(stockCode: String) {
        viewModelScope.launch {
            _stockInfo.value = DataState.Loading
            val result = stockRepository.getStockDetails(stockCode)
            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    _stockInfo.value = DataState.Success(response.data)
                } else {
                    _stockInfo.value = DataState.Error(response.message)
                }
            }.onFailure { e ->
                _stockInfo.value = DataState.Error(e.message ?: "加载股票信息失败")
            }
        }
    }

    /**
     * 加载K线数据
     */
    fun loadKLineData(stockCode: String, period: String = "day", limit: Int = 60) {
        viewModelScope.launch {
            _klineData.value = DataState.Loading
            _currentPeriod.value = period
            
            val result = stockRepository.getKLineData(stockCode, period, limit)
            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    _klineData.value = DataState.Success(response.data)
                } else {
                    _klineData.value = DataState.Error(response.message)
                }
            }.onFailure { e ->
                _klineData.value = DataState.Error(e.message ?: "加载K线数据失败")
            }
        }
    }

    /**
     * 切换周期并重新加载数据
     */
    fun switchPeriod(stockCode: String, period: String) {
        if (_currentPeriod.value != period) {
            loadKLineData(stockCode, period)
        }
    }
}
