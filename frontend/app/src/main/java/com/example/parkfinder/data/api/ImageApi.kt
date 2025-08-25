package com.example.parkfinder.data.api

import android.net.Uri
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.image.ImageResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ImageApi {
    @Multipart
    @POST("Image/upload-profile-image/{id}")
    suspend fun UploadImage(
        @Path("id") id: Long,
        @Part file: MultipartBody.Part
    ): Response<BaseApiResponse<ImageResponse>>

    @Multipart
    @POST("Image/upload-car-image/{id}")
    suspend fun UploadCarImage(
        @Path("id") id: Long,
        @Part file: MultipartBody.Part
    ): Response<BaseApiResponse<ImageResponse>>
    companion object {
        fun getApi(): ImageApi? {
            return ApiClient.client?.create(ImageApi::class.java)
        }
    }
}