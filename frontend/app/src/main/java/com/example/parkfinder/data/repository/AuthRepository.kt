package com.example.parkfinder.data.repository
import android.util.Log
import com.example.parkfinder.data.DTO.requests.auth.LoginRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.auth.LoginResponse
import com.example.parkfinder.data.api.AuthApi
import retrofit2.Response

class AuthRepository {

    suspend fun login(loginRequest:LoginRequest): Response<BaseApiResponse<LoginResponse>>? {
        Log.d("Request", loginRequest.email)
        return AuthApi.getApi()?.login(loginRequest = loginRequest)
    }

}