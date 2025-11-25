package com.example.managefinances.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.managefinances.model.User
import com.example.managefinances.repository.UserRepository
import com.example.managefinances.ui.state.DataState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 个人中心 ViewModel
 */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _userProfile = MutableLiveData<DataState<User>>()
    val userProfile: LiveData<DataState<User>> = _userProfile

    /**
     * 加载用户信息
     */
    fun loadUserProfile() {
        viewModelScope.launch {
            android.util.Log.d("ProfileViewModel", "开始加载用户信息")
            _userProfile.value = DataState.Loading
            
            try {
                val result = userRepository.getProfile()
                result.onSuccess { response ->
                    android.util.Log.d("ProfileViewModel", "API 响应码: ${response.code}")
                    android.util.Log.d("ProfileViewModel", "API 消息: ${response.message}")
                    android.util.Log.d("ProfileViewModel", "数据是否为空: ${response.data == null}")
                    
                    if (response.code == 200 && response.data != null) {
                        android.util.Log.d("ProfileViewModel", "用户数据: username=${response.data.username}, email=${response.data.email}")
                        _userProfile.value = DataState.Success(response.data)
                    } else {
                        android.util.Log.e("ProfileViewModel", "API 返回错误: ${response.message}")
                        _userProfile.value = DataState.Error("API 错误: ${response.message} (code=${response.code})")
                    }
                }.onFailure { e ->
                    android.util.Log.e("ProfileViewModel", "网络请求失败", e)
                    _userProfile.value = DataState.Error("网络错误: ${e.message}")
                }
            } catch (e: Exception) {
                android.util.Log.e("ProfileViewModel", "加载用户信息异常", e)
                _userProfile.value = DataState.Error("异常: ${e.message}")
            }
        }
    }
}

