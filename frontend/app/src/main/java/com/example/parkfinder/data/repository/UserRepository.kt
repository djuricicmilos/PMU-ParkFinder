package com.example.parkfinder.data.repository

import android.util.Log
import com.example.parkfinder.data.DTO.requests.user.ProfileRequest
import com.example.parkfinder.data.DTO.requests.user.UpdateProfileRequest
import com.example.parkfinder.data.DTO.requests.user.VerifyPasswordRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.user.ProfileResponse
import com.example.parkfinder.data.DTO.responses.user.UpdateProfileResponse
import com.example.parkfinder.data.DTO.responses.user.VerifyPasswordRespone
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
    suspend fun UpdateUserPassword(updateProfileRequest: UpdateProfileRequest): Response<BaseApiResponse<UpdateProfileResponse>>? {
        Log.d("Request", updateProfileRequest.id.toString())
        return UserApi.getApi()?.updateUserPassword(updateProfileRequest)

    }
    suspend fun VerifyPassword(verifyPasswordRequest: VerifyPasswordRequest): Response<BaseApiResponse<VerifyPasswordRespone>>? {
        Log.d("Request", verifyPasswordRequest.id.toString())
        return UserApi.getApi()?.VerifyPassword(verifyPasswordRequest)

    }

}