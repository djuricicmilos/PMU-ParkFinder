package com.example.parkfinder.data.api

import com.example.parkfinder.data.DTO.requests.auth.LoginRequest
import com.example.parkfinder.data.DTO.requests.auth.RegisterRequest
import com.example.parkfinder.data.DTO.requests.auth.VerifyRequest
import com.example.parkfinder.data.DTO.requests.profile.ProfileRequest
import com.example.parkfinder.data.DTO.requests.profile.UpdateProfileRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.profile.ProfileResponse
import com.example.parkfinder.data.DTO.responses.profile.UpdateProfileResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface UserApi {
    @GET("User/getUser")
    suspend fun getUserInfo(
        @Query("Id") profileRequest: Long, // Pass the ID as a query parameter
    ) : Response<BaseApiResponse<ProfileResponse>>

    @PUT("User/updateUser")
    suspend fun updateUserInfo(
        @Body updateProfileRequest: UpdateProfileRequest
    ) : Response<BaseApiResponse<UpdateProfileResponse>>


    companion object {
        fun getApi(): UserApi? {
            return ApiClient.client?.create(UserApi::class.java)
        }
    }


}