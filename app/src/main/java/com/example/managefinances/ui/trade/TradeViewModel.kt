package com.example.managefinances.ui.trade

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.managefinances.model.EntrustOrder
import com.example.managefinances.model.request.BuyRequest
import com.example.managefinances.model.request.SellRequest
import com.example.managefinances.repository.TradeRepository
import com.example.managefinances.ui.state.DataState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TradeViewModel @Inject constructor(
    private val tradeRepository: TradeRepository
) : ViewModel() {

    private val _tradeResult = MutableLiveData<DataState<EntrustOrder>>()
    val tradeResult: LiveData<DataState<EntrustOrder>> = _tradeResult

    fun buyStock(stockCode: String, quantity: Int, price: Double?, orderType: String) {
        viewModelScope.launch {
            _tradeResult.value = DataState.Loading
            val request = BuyRequest(stockCode, quantity, price, orderType)
            val result = tradeRepository.buy(request)
            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    _tradeResult.value = DataState.Success(response.data)
                } else {
                    _tradeResult.value = DataState.Error(response.message)
                }
            }.onFailure {
                _tradeResult.value = DataState.Error(it.message ?: "Trade failed")
            }
        }
    }

    fun sellStock(stockCode: String, quantity: Int, price: Double?, orderType: String) {
        viewModelScope.launch {
            _tradeResult.value = DataState.Loading
            val request = SellRequest(stockCode, quantity, price, orderType)
            val result = tradeRepository.sell(request)
            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    _tradeResult.value = DataState.Success(response.data)
                } else {
                    _tradeResult.value = DataState.Error(response.message)
                }
            }.onFailure {
                _tradeResult.value = DataState.Error(it.message ?: "Trade failed")
            }
        }
    }
}
