package com.example.parkfinder.data.repository


import android.content.Context
import android.net.Uri
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.image.ImageResponse
import com.example.parkfinder.data.api.ImageApi
import com.google.gson.JsonSyntaxException
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response


class ImageRepository {
    suspend fun UpdateImage(id: Long, fileUri: Uri?, context: Context): Response<BaseApiResponse<ImageResponse>>? {
        fileUri?.let {
            val contentResolver = context.contentResolver
            val inputStream = contentResolver.openInputStream(fileUri)
            val requestBody = inputStream?.readBytes()?.toRequestBody("image/*".toMediaTypeOrNull())
            val multipartBody = MultipartBody.Part.createFormData("file", "profile_image.jpg", requestBody!!)
            try {
                ImageApi.getApi()?.UploadImage(id, multipartBody)
            }
            catch(e: JsonSyntaxException){

            }
            return null
        }
        return null
    }

    suspend fun UpdateCarImage(id: Long, fileUri: Uri?, context: Context): Response<BaseApiResponse<ImageResponse>>? {
        fileUri?.let {
            val contentResolver = context.contentResolver
            val inputStream = contentResolver.openInputStream(fileUri)
            val requestBody = inputStream?.readBytes()?.toRequestBody("image/*".toMediaTypeOrNull())
            val multipartBody = MultipartBody.Part.createFormData("file", "profile_image.jpg", requestBody!!)
            try {
                ImageApi.getApi()?.UploadCarImage(id, multipartBody)
            }
            catch(e: JsonSyntaxException){

            }
            return null
        }
        return null
    }
}
