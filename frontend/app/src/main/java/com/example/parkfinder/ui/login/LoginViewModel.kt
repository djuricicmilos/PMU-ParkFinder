package com.example.parkfinder.ui.login

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.data.DTO.requests.auth.LoginRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.auth.LoginResponse
import com.example.parkfinder.data.repository.AuthRepository
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    val authRepository = AuthRepository()
    val loginResult: MutableLiveData<BaseResponse<BaseApiResponse<LoginResponse>>> = MutableLiveData()

    fun login(email: String, password: String) {

        loginResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val loginRequest = LoginRequest(
                    password = password,
                    email = email
                )

                val response = authRepository.login(loginRequest = loginRequest)

                if (response?.code() == 200) {

                    if(response.body()?.isSuccess == true) {
                        loginResult.value = BaseResponse.Success(response.body())
                    }
                    else {
                        loginResult.value = BaseResponse.Error(response.body()?.message)
                    }

                    Log.d("response?.code() == 200", loginResult.value.toString())
                } else {
                    loginResult.value = BaseResponse.Error(response?.message())
                }

            } catch (ex: Exception) {
                loginResult.value = BaseResponse.Error(ex.message)
            }
        }
    }
}