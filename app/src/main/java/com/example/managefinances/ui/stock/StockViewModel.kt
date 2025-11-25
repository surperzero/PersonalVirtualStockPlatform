package com.example.managefinances.ui.stock

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.managefinances.model.StockInfo
import com.example.managefinances.model.StockWithPrice
import com.example.managefinances.repository.StockRepository
import com.example.managefinances.ui.state.DataState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StockViewModel @Inject constructor(
    private val stockRepository: StockRepository
) : ViewModel() {

    private val _stockList = MutableLiveData<DataState<List<StockInfo>>>()
    val stockList: LiveData<DataState<List<StockInfo>>> = _stockList

    private val _stockListWithPrice = MutableLiveData<DataState<List<StockWithPrice>>>()
    val stockListWithPrice: LiveData<DataState<List<StockWithPrice>>> = _stockListWithPrice

    fun fetchStockList(page: Int = 0, size: Int = 20) {
        viewModelScope.launch {
            _stockList.value = DataState.Loading
            val result = stockRepository.getStockList(page, size)
            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) { // Assuming 200 is success code
                    _stockList.value = DataState.Success(response.data)
                } else {
                    _stockList.value = DataState.Error(response.message)
                }
            }.onFailure {
                _stockList.value = DataState.Error(it.message ?: "An unknown error occurred")
            }
        }
    }

    /**
     * 获取股票列表（带实时价格）
     */
    fun fetchStockListWithPrice(page: Int = 0, size: Int = 20) {
        viewModelScope.launch {
            _stockListWithPrice.value = DataState.Loading
            val result = stockRepository.getStockList(page, size)
            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    // 批量获取价格（并发执行）
                    val stocksWithPrice = response.data.map { stock ->
                        async {
                            val priceResult = stockRepository.getLatestPrice(stock.stockCode)
                            val price = priceResult.getOrNull()
                            StockWithPrice(stock, price)
                        }
                    }.map { it.await() }
                    
                    _stockListWithPrice.value = DataState.Success(stocksWithPrice)
                } else {
                    _stockListWithPrice.value = DataState.Error(response.message)
                }
            }.onFailure {
                _stockListWithPrice.value = DataState.Error(it.message ?: "获取数据失败")
            }
        }
    }

    /**
     * 搜索股票
     */
    fun searchStocks(keyword: String) {
        viewModelScope.launch {
            _stockList.value = DataState.Loading
            val result = stockRepository.searchStocks(keyword)
            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    _stockList.value = DataState.Success(response.data)
                } else {
                    _stockList.value = DataState.Error(response.message)
                }
            }.onFailure {
                _stockList.value = DataState.Error(it.message ?: "搜索失败")
            }
        }
    }

    /**
     * 搜索股票（带实时价格）
     */
    fun searchStocksWithPrice(keyword: String) {
        viewModelScope.launch {
            _stockListWithPrice.value = DataState.Loading
            val result = stockRepository.searchStocks(keyword)
            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    // 批量获取价格
                    val stocksWithPrice = response.data.map { stock ->
                        async {
                            val priceResult = stockRepository.getLatestPrice(stock.stockCode)
                            val price = priceResult.getOrNull()
                            StockWithPrice(stock, price)
                        }
                    }.map { it.await() }
                    
                    _stockListWithPrice.value = DataState.Success(stocksWithPrice)
                } else {
                    _stockListWithPrice.value = DataState.Error(response.message)
                }
            }.onFailure {
                _stockListWithPrice.value = DataState.Error(it.message ?: "搜索失败")
            }
        }
    }
}
