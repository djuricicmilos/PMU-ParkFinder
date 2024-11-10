package com.example.parkfinder.data.repository

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.image.ImageResponse
import com.example.parkfinder.data.api.ImageApi
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response

class ImageRepository {
    suspend fun UpdateImage(id: Long, fileUri: Uri?, context: Context): Response<BaseApiResponse<ImageResponse>>? {
        fileUri?.let {
            val contentResolver = context.contentResolver
            val inputStream = contentResolver.openInputStream(fileUri)
            val requestBody = inputStream?.let { input ->
                input.readBytes().toRequestBody("image/*".toMediaTypeOrNull())
            }
            val part = requestBody?.let { body ->
                MultipartBody.Part.createFormData("image", "profile_image.jpg", body)
            }

            return part?.let { it1 -> ImageApi.getApi()?.UploadImage(id, it1) }
        }
        return null
    }
}
