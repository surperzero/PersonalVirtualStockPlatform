package com.example.managefinances.ui.ranking

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.managefinances.model.PositionItem
import com.example.managefinances.model.StockRanking
import com.example.managefinances.model.UserRanking
import com.example.managefinances.repository.RankingRepository
import com.example.managefinances.ui.state.DataState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 排行榜 ViewModel
 */
@HiltViewModel
class RankingViewModel @Inject constructor(
    private val rankingRepository: RankingRepository
) : ViewModel() {

    // 用戶排行榜
    private val _userRanking = MutableLiveData<DataState<List<UserRanking>>>()
    val userRanking: LiveData<DataState<List<UserRanking>>> = _userRanking

    // 我的排名
    private val _myRanking = MutableLiveData<DataState<UserRanking>>()
    val myRanking: LiveData<DataState<UserRanking>> = _myRanking

    // 股票排行榜
    private val _stockRanking = MutableLiveData<DataState<List<StockRanking>>>()
    val stockRanking: LiveData<DataState<List<StockRanking>>> = _stockRanking

    // 用戶持倉
    private val _userPositions = MutableLiveData<DataState<List<PositionItem>>>()
    val userPositions: LiveData<DataState<List<PositionItem>>> = _userPositions

    /**
     * 加載用戶排行榜
     */
    fun loadUserRanking(type: RankingType = RankingType.TOTAL) {
        viewModelScope.launch {
            _userRanking.value = DataState.Loading

            val result = when (type) {
                RankingType.TOTAL -> rankingRepository.getProfitRanking(50)
                RankingType.WEEK -> rankingRepository.getWeekProfitRanking(50)
                RankingType.MONTH -> rankingRepository.getMonthProfitRanking(50)
            }

            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    _userRanking.value = DataState.Success(response.data)
                } else {
                    _userRanking.value = DataState.Error(response.message ?: "加載失敗")
                }
            }.onFailure { e ->
                _userRanking.value = DataState.Error(e.message ?: "網絡錯誤")
            }
        }
    }

    /**
     * 加載我的排名
     */
    fun loadMyRanking() {
        viewModelScope.launch {
            _myRanking.value = DataState.Loading

            val result = rankingRepository.getMyRanking()
            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    _myRanking.value = DataState.Success(response.data)
                } else {
                    _myRanking.value = DataState.Error(response.message ?: "加載失敗")
                }
            }.onFailure { e ->
                _myRanking.value = DataState.Error(e.message ?: "網絡錯誤")
            }
        }
    }

    /**
     * 加載股票排行榜
     */
    fun loadStockRanking(type: StockRankingType) {
        viewModelScope.launch {
            _stockRanking.value = DataState.Loading

            val result = when (type) {
                StockRankingType.GAINERS -> rankingRepository.getGainersRanking(20)
                StockRankingType.LOSERS -> rankingRepository.getLosersRanking(20)
                StockRankingType.VOLUME -> rankingRepository.getVolumeRanking(20)
                StockRankingType.TURNOVER -> rankingRepository.getTurnoverRanking(20)
            }

            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    _stockRanking.value = DataState.Success(response.data)
                } else {
                    _stockRanking.value = DataState.Error(response.message ?: "加載失敗")
                }
            }.onFailure { e ->
                _stockRanking.value = DataState.Error(e.message ?: "網絡錯誤")
            }
        }
    }

    /**
     * 查看用戶持倉
     */
    fun loadUserPositions(userId: Long) {
        viewModelScope.launch {
            _userPositions.value = DataState.Loading

            val result = rankingRepository.getUserPositions(userId)
            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    _userPositions.value = DataState.Success(response.data)
                } else {
                    _userPositions.value = DataState.Error(response.message ?: "加載失敗")
                }
            }.onFailure { e ->
                _userPositions.value = DataState.Error(e.message ?: "網絡錯誤")
            }
        }
    }
}

/**
 * 用戶排行榜類型
 */
enum class RankingType {
    TOTAL,   // 總收益
    WEEK,    // 周收益
    MONTH    // 月收益
}

/**
 * 股票排行榜類型
 */
enum class StockRankingType {
    GAINERS,   // 涨幅榜
    LOSERS,    // 跌幅榜
    VOLUME,    // 成交量
    TURNOVER   // 成交额
}



