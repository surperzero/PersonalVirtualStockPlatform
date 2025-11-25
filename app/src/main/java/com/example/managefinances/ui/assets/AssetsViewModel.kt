package com.example.managefinances.ui.assets

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.managefinances.model.AssetStatistics
import com.example.managefinances.model.Balance
import com.example.managefinances.model.PositionAnalysis
import com.example.managefinances.model.ProfitCurve
import com.example.managefinances.repository.AssetRepository
import com.example.managefinances.ui.state.DataState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AssetsViewModel @Inject constructor(
    private val assetRepository: AssetRepository
) : ViewModel() {

    private val _balance = MutableLiveData<DataState<Balance>>()
    val balance: LiveData<DataState<Balance>> = _balance

    // 資產統計
    private val _statistics = MutableLiveData<DataState<AssetStatistics>>()
    val statistics: LiveData<DataState<AssetStatistics>> = _statistics

    // 持倉分析
    private val _positionAnalysis = MutableLiveData<DataState<PositionAnalysis>>()
    val positionAnalysis: LiveData<DataState<PositionAnalysis>> = _positionAnalysis

    // 收益曲線
    private val _profitCurve = MutableLiveData<DataState<ProfitCurve>>()
    val profitCurve: LiveData<DataState<ProfitCurve>> = _profitCurve

    fun fetchBalance() {
        viewModelScope.launch {
            _balance.value = DataState.Loading
            val result = assetRepository.getBalance()
            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    _balance.value = DataState.Success(response.data)
                } else {
                    _balance.value = DataState.Error(response.message)
                }
            }.onFailure {
                _balance.value = DataState.Error(it.message ?: "Failed to fetch balance")
            }
        }
    }

    /**
     * 加載資產統計
     */
    fun loadStatistics() {
        viewModelScope.launch {
            _statistics.value = DataState.Loading

            val result = assetRepository.getStatistics()
            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    _statistics.value = DataState.Success(response.data)
                } else {
                    _statistics.value = DataState.Error(response.message ?: "加載失敗")
                }
            }.onFailure { e ->
                _statistics.value = DataState.Error(e.message ?: "網絡錯誤")
            }
        }
    }

    /**
     * 加載持倉分析
     */
    fun loadPositionAnalysis() {
        viewModelScope.launch {
            _positionAnalysis.value = DataState.Loading

            val result = assetRepository.getPositionAnalysis()
            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    _positionAnalysis.value = DataState.Success(response.data)
                } else {
                    _positionAnalysis.value = DataState.Error(response.message ?: "加載失敗")
                }
            }.onFailure { e ->
                _positionAnalysis.value = DataState.Error(e.message ?: "網絡錯誤")
            }
        }
    }

    /**
     * 加载收益曲线
     */
    fun loadProfitCurve(days: Int = 30) {
        viewModelScope.launch {
            _profitCurve.value = DataState.Loading

            val result = assetRepository.getProfitCurve(days)
            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    _profitCurve.value = DataState.Success(response.data)
                } else {
                    _profitCurve.value = DataState.Error(response.message ?: "加载失败")
                }
            }.onFailure { e ->
                _profitCurve.value = DataState.Error(e.message ?: "网络错误")
            }
        }
    }

    /**
     * 更新持倉盈亏
     */
    fun updateProfit() {
        viewModelScope.launch {
            val result = assetRepository.updateProfit()
            result.onSuccess { response ->
                if (response.code == 200) {
                    // 刷新数据
                    loadStatistics()
                    loadPositionAnalysis()
                }
            }
        }
    }
}
