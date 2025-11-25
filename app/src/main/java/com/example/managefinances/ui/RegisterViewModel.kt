package com.example.managefinances.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.managefinances.model.User
import com.example.managefinances.model.request.RegisterRequest
import com.example.managefinances.repository.UserRepository
import com.example.managefinances.ui.state.AuthResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _registerResult = MutableLiveData<AuthResult<User>>()
    val registerResult: LiveData<AuthResult<User>> = _registerResult

    fun register(username: String, email: String, password: String) {
        viewModelScope.launch {
            _registerResult.value = AuthResult.Loading
            val request = RegisterRequest(username, password, email)
            val result = userRepository.register(request)
            result.onSuccess { response ->
                if (response.code == 200 && response.data != null) {
                    _registerResult.value = AuthResult.Success(response.data)
                } else {
                    _registerResult.value = AuthResult.Error(response.message)
                }
            }.onFailure {
                _registerResult.value = AuthResult.Error(it.message ?: "An unknown error occurred")
            }
        }
    }
}
