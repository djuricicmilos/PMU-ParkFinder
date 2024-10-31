package com.example.parkfinder.ui.login

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.data.DTO.responses.auth.LoginResponse
import com.example.parkfinder.data.repository.AuthRepository
import kotlinx.coroutines.launch
import retrofit2.Response

class LoginViewModel(private val repository: AuthRepository) : ViewModel(){

    val myResponse: MutableLiveData<Response<LoginResponse>> = MutableLiveData()

    fun login(){
        viewModelScope.launch {
            val response = repository.login()
            myResponse.value = response
        }
    }

}