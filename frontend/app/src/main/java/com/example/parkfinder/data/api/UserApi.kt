package com.example.parkfinder.data.api

import com.example.parkfinder.data.DTO.requests.user.UpdateProfileRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.user.ProfileResponse
import com.example.parkfinder.data.DTO.responses.user.UpdateProfileResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PUT
import retrofit2.http.Query

interface UserApi {
    @GET("User/getUser")
    suspend fun getUserInfo(
        @Query("Id") profileRequest: Long // Pass the ID as a query parameter
    ) : Response<BaseApiResponse<ProfileResponse>>

    @PUT("User/updateUser")
    suspend fun updateUserInfo(
        @Body updateProfileRequest: UpdateProfileRequest
    ) : Response<BaseApiResponse<UpdateProfileResponse>>

    @PUT("User/updateUserPassword")
    suspend fun updateUserPassword(
        @Body updateProfileRequest: UpdateProfileRequest
    ) : Response<BaseApiResponse<UpdateProfileResponse>>
    companion object {
        fun getApi(): UserApi? {
            return ApiClient.client?.create(UserApi::class.java)
        }
    }


}