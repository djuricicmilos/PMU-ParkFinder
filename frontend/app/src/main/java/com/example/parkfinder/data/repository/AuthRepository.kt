package com.example.parkfinder.data.repository
import android.util.Log
import com.example.parkfinder.data.DTO.requests.auth.LoginRequest
import com.example.parkfinder.data.DTO.responses.auth.LoginResponse
import com.example.parkfinder.data.api.RetrofitInstance
import retrofit2.Response

class AuthRepository {

    suspend fun login(): Response<LoginResponse>{
        val request = LoginRequest("pavleopric10@gmail.com", "password")
        Log.d("Response", request.email)
        return RetrofitInstance.authApi.login(request)
    }

}