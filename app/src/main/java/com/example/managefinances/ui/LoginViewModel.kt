package com.example.managefinances.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.managefinances.model.request.LoginRequest
import com.example.managefinances.repository.UserRepository
import com.example.managefinances.ui.state.AuthResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _loginResult = MutableLiveData<AuthResult<String>>()
    val loginResult: LiveData<AuthResult<String>> = _loginResult

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _loginResult.value = AuthResult.Loading
            val request = LoginRequest(username, password)
            val result = userRepository.login(request)
            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    _loginResult.value = AuthResult.Success(response.data)
                } else {
                    _loginResult.value = AuthResult.Error(response.message)
                }
            }.onFailure {
                _loginResult.value = AuthResult.Error(it.message ?: "An unknown error occurred")
            }
        }
    }
}
