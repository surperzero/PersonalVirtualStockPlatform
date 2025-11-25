package com.example.managefinances.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.managefinances.model.request.UpdatePasswordRequest
import com.example.managefinances.repository.UserRepository
import com.example.managefinances.ui.state.DataState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 修改密碼 ViewModel
 */
@HiltViewModel
class ChangePasswordViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _changePasswordResult = MutableLiveData<DataState<Unit>>()
    val changePasswordResult: LiveData<DataState<Unit>> = _changePasswordResult

    /**
     * 修改密碼
     */
    fun changePassword(oldPassword: String, newPassword: String) {
        viewModelScope.launch {
            _changePasswordResult.value = DataState.Loading
            val request = UpdatePasswordRequest(oldPassword, newPassword)
            val result = userRepository.updatePassword(request)
            result.onSuccess { response ->
                if (response.code == 200) {
                    _changePasswordResult.value = DataState.Success(Unit)
                } else {
                    _changePasswordResult.value = DataState.Error(response.message)
                }
            }.onFailure { e ->
                _changePasswordResult.value = DataState.Error(e.message ?: "修改密碼失敗")
            }
        }
    }
}



