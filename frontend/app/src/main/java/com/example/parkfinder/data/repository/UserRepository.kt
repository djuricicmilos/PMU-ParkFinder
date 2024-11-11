package com.example.parkfinder.data.repository

import android.util.Log
import com.example.parkfinder.data.DTO.requests.user.ProfileRequest
import com.example.parkfinder.data.DTO.requests.user.UpdateProfileRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.user.ProfileResponse
import com.example.parkfinder.data.DTO.responses.user.UpdateProfileResponse
import com.example.parkfinder.data.api.UserApi
import retrofit2.Response

class UserRepository {
    suspend fun GetUserInfo(profileRequest: ProfileRequest,authHeader: String): Response<BaseApiResponse<ProfileResponse>>? {
        Log.d("Request", profileRequest.id.toString())
        return UserApi.getApi()?.getUserInfo(profileRequest.id,authHeader)

    }
    suspend fun UpdateUserInfo(updateProfileRequest: UpdateProfileRequest,authHeader: String): Response<BaseApiResponse<UpdateProfileResponse>>? {
        Log.d("Request", updateProfileRequest.id.toString())
        return UserApi.getApi()?.updateUserInfo(updateProfileRequest,authHeader)

    }

}