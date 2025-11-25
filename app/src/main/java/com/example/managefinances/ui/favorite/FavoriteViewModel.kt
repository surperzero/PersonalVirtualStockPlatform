package com.example.managefinances.ui.favorite

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.managefinances.model.FavoriteStock
import com.example.managefinances.repository.FavoriteRepository
import com.example.managefinances.ui.state.DataState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 自選股 ViewModel
 */
@HiltViewModel
class FavoriteViewModel @Inject constructor(
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {

    // 自選股列表
    private val _favoriteList = MutableLiveData<DataState<List<FavoriteStock>>>()
    val favoriteList: LiveData<DataState<List<FavoriteStock>>> = _favoriteList

    // 添加/移除結果
    private val _operationResult = MutableLiveData<DataState<String>>()
    val operationResult: LiveData<DataState<String>> = _operationResult

    // 收藏狀態
    private val _isFavorite = MutableLiveData<Boolean>()
    val isFavorite: LiveData<Boolean> = _isFavorite

    /**
     * 加載自選股列表
     */
    fun loadFavoriteList() {
        viewModelScope.launch {
            _favoriteList.value = DataState.Loading

            val result = favoriteRepository.getFavoriteList()
            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    _favoriteList.value = DataState.Success(response.data)
                } else {
                    _favoriteList.value = DataState.Error(response.message ?: "加載失敗")
                }
            }.onFailure { e ->
                _favoriteList.value = DataState.Error(e.message ?: "網絡錯誤")
            }
        }
    }

    /**
     * 添加自選股
     */
    fun addFavorite(stockCode: String) {
        viewModelScope.launch {
            _operationResult.value = DataState.Loading

            val result = favoriteRepository.addFavorite(stockCode)
            result.onSuccess { response ->
                if (response.code == 200) {
                    _operationResult.value = DataState.Success("添加成功")
                    _isFavorite.value = true
                } else {
                    _operationResult.value = DataState.Error(response.message ?: "添加失敗")
                }
            }.onFailure { e ->
                _operationResult.value = DataState.Error(e.message ?: "網絡錯誤")
            }
        }
    }

    /**
     * 移除自選股
     */
    fun removeFavorite(stockCode: String) {
        viewModelScope.launch {
            _operationResult.value = DataState.Loading

            val result = favoriteRepository.removeFavorite(stockCode)
            result.onSuccess { response ->
                if (response.code == 200) {
                    _operationResult.value = DataState.Success("移除成功")
                    _isFavorite.value = false
                } else {
                    _operationResult.value = DataState.Error(response.message ?: "移除失敗")
                }
            }.onFailure { e ->
                _operationResult.value = DataState.Error(e.message ?: "網絡錯誤")
            }
        }
    }

    /**
     * 切換收藏狀態
     */
    fun toggleFavorite(stockCode: String) {
        if (_isFavorite.value == true) {
            removeFavorite(stockCode)
        } else {
            addFavorite(stockCode)
        }
    }

    /**
     * 檢查是否已收藏
     */
    fun checkFavorite(stockCode: String) {
        viewModelScope.launch {
            val result = favoriteRepository.checkFavorite(stockCode)
            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    _isFavorite.value = response.data
                } else {
                    _isFavorite.value = false
                }
            }.onFailure {
                _isFavorite.value = false
            }
        }
    }
}



