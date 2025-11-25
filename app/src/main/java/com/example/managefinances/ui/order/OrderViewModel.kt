package com.example.managefinances.ui.order

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.managefinances.model.EntrustOrder
import com.example.managefinances.repository.TradeRepository
import com.example.managefinances.ui.state.DataState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 委托订单 ViewModel
 */
@HiltViewModel
class OrderViewModel @Inject constructor(
    private val tradeRepository: TradeRepository
) : ViewModel() {

    // 当前委托列表
    private val _currentOrders = MutableLiveData<DataState<List<EntrustOrder>>>()
    val currentOrders: LiveData<DataState<List<EntrustOrder>>> = _currentOrders

    // 历史委托列表
    private val _historyOrders = MutableLiveData<DataState<List<EntrustOrder>>>()
    val historyOrders: LiveData<DataState<List<EntrustOrder>>> = _historyOrders

    // 撤单结果
    private val _cancelResult = MutableLiveData<DataState<Unit>>()
    val cancelResult: LiveData<DataState<Unit>> = _cancelResult

    /**
     * 加载当前委托
     */
    fun loadCurrentOrders() {
        viewModelScope.launch {
            _currentOrders.value = DataState.Loading
            val result = tradeRepository.getOrders("current")
            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    _currentOrders.value = DataState.Success(response.data)
                } else {
                    _currentOrders.value = DataState.Error(response.message)
                }
            }.onFailure { e ->
                _currentOrders.value = DataState.Error(e.message ?: "加载当前委托失败")
            }
        }
    }

    /**
     * 加载历史委托
     */
    fun loadHistoryOrders() {
        viewModelScope.launch {
            _historyOrders.value = DataState.Loading
            val result = tradeRepository.getOrders("history")
            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    _historyOrders.value = DataState.Success(response.data)
                } else {
                    _historyOrders.value = DataState.Error(response.message)
                }
            }.onFailure { e ->
                _historyOrders.value = DataState.Error(e.message ?: "加载历史委托失败")
            }
        }
    }

    /**
     * 撤销委托
     */
    fun cancelOrder(orderId: Long) {
        viewModelScope.launch {
            _cancelResult.value = DataState.Loading
            val result = tradeRepository.cancelOrder(orderId)
            result.onSuccess { response ->
                if (response.code == 200) {
                    _cancelResult.value = DataState.Success(Unit)
                    // 撤单成功后重新加载当前委托
                    loadCurrentOrders()
                } else {
                    _cancelResult.value = DataState.Error(response.message)
                }
            }.onFailure { e ->
                _cancelResult.value = DataState.Error(e.message ?: "撤单失败")
            }
        }
    }

    /**
     * 重置撤单结果
     */
//    fun resetCancelResult() {
//        _cancelResult.value = null
//    }
}



