package com.example.parkfinder.ui.login

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.data.DTO.requests.auth.LoginRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.auth.LoginResponse
import com.example.parkfinder.data.repository.AuthRepository
import kotlinx.coroutines.launch

class LoginViewModel(savedStateHandle: SavedStateHandle) : ViewModel()  {

    val authRepository = AuthRepository()
    val _loginResult: MutableLiveData<BaseResponse<LoginResponse>> = MutableLiveData()

    fun login(email: String, password: String) {

        _loginResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val loginRequest = LoginRequest(
                    password = password,
                    email = email
                )

                val response = authRepository.login(loginRequest = loginRequest)

                if (response?.body()!!.isSuccess) {
                    _loginResult.value = BaseResponse.Content<LoginResponse> (
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()!!.data
                    )

                    Log.d("response.body()?.isSuccess", _loginResult.value.toString())
                } else {
                    _loginResult.value = BaseResponse.Error(response.body()?.message)
                }

            } catch (ex: Exception) {
                _loginResult.value = BaseResponse.Error(ex.message)
            }
        }
    }
}