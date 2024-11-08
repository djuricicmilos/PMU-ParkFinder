package com.example.parkfinder.data.api

import com.example.parkfinder.data.DTO.requests.auth.LoginRequest
import com.example.parkfinder.data.DTO.requests.auth.RegisterRequest
import com.example.parkfinder.data.DTO.requests.auth.VerifyRequest
import com.example.parkfinder.data.DTO.requests.profile.ProfileRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.profile.ProfileResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface UserApi {
    @POST("User/getUser")
    suspend fun getUserInfo(
        @Body profileRequest: ProfileRequest
    ) : Response<BaseApiResponse<ProfileResponse>>

    companion object {
        fun getApi(): UserApi? {
            return ApiClient.client?.create(UserApi::class.java)
        }
    }

}