package com.example.managefinances.ui.market

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.managefinances.model.MarketIndex
import com.example.managefinances.repository.MarketRepository
import com.example.managefinances.ui.state.DataState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 大盘指数 ViewModel
 */
@HiltViewModel
class MarketViewModel @Inject constructor(
    private val marketRepository: MarketRepository
) : ViewModel() {

    private val _indices = MutableLiveData<DataState<List<MarketIndex>>>()
    val indices: LiveData<DataState<List<MarketIndex>>> = _indices

    /**
     * 加载所有大盘指数
     */
    fun loadAllIndices() {
        viewModelScope.launch {
            _indices.value = DataState.Loading

            val result = marketRepository.getAllIndices()
            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    _indices.value = DataState.Success(response.data)
                } else {
                    _indices.value = DataState.Error(response.message ?: "加载失败")
                }
            }.onFailure { e ->
                _indices.value = DataState.Error(e.message ?: "网络错误")
            }
        }
    }
}



