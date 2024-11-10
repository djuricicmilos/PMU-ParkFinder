package com.example.parkfinder.data.repository

import android.util.Log
import com.example.parkfinder.data.DTO.requests.auth.LoginRequest
import com.example.parkfinder.data.DTO.requests.auth.RegisterRequest
import com.example.parkfinder.data.DTO.requests.auth.VerifyRequest
import com.example.parkfinder.data.DTO.requests.profile.ProfileRequest
import com.example.parkfinder.data.DTO.requests.profile.UpdateProfileRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.auth.LoginResponse
import com.example.parkfinder.data.DTO.responses.auth.RegisterResponse
import com.example.parkfinder.data.DTO.responses.profile.ProfileResponse
import com.example.parkfinder.data.DTO.responses.profile.UpdateProfileResponse
import com.example.parkfinder.data.api.AuthApi
import com.example.parkfinder.data.api.UserApi
import retrofit2.Response

class UserRepository {
    suspend fun GetUserInfo(profileRequest: ProfileRequest): Response<BaseApiResponse<ProfileResponse>>? {
        Log.d("Request", profileRequest.id.toString())
        return UserApi.getApi()?.getUserInfo(profileRequest.id)

    }
    suspend fun UpdateUserInfo(updateProfileRequest: UpdateProfileRequest): Response<BaseApiResponse<UpdateProfileResponse>>? {
        Log.d("Request", updateProfileRequest.id.toString())
        return UserApi.getApi()?.updateUserInfo(updateProfileRequest)

    }

}