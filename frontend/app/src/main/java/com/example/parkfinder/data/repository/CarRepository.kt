package com.example.parkfinder.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.parkfinder.data.DTO.requests.car.AddCarRequest
import com.example.parkfinder.data.DTO.requests.car.GetCarByUserIdRequest
import com.example.parkfinder.data.DTO.requests.car.UpdateCarRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.car.CarResponse
import com.example.parkfinder.data.DTO.responses.car.GetCarByUserIdResponse
import com.example.parkfinder.data.api.CarApi
import com.example.parkfinder.data.api.ImageApi
import com.google.gson.JsonSyntaxException
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response

class CarRepository {

    suspend fun addCar(addCarRequest: AddCarRequest): Response<BaseApiResponse<CarResponse>>? {
        Log.d("Request", addCarRequest.toString())
        return CarApi.getApi()?.addCar(addCarRequest = addCarRequest)
    }
    suspend fun GetCarByUser(request: GetCarByUserIdRequest): Response<BaseApiResponse<GetCarByUserIdResponse>>? {
        return CarApi.getApi()?.GetCarByUserId(UserId = request.id)
    }
    suspend fun DeleteCar(request: GetCarByUserIdRequest): Response<BaseApiResponse<GetCarByUserIdResponse>>? {
        return CarApi.getApi()?.DeleteCarById(CarId = request.id)
    }
    suspend fun GetCar(request: GetCarByUserIdRequest): Response<BaseApiResponse<GetCarByUserIdResponse>>? {
        return CarApi.getApi()?.GetCarById(Id = request.id)
    }
    suspend fun updateCar(updateCarRequest: AddCarRequest): Response<BaseApiResponse<GetCarByUserIdResponse>>? {
        return CarApi.getApi()?.UpdateCar(updateCarRequest)
    }

    suspend fun updateCarWithImage(updateCarRequest: UpdateCarRequest, context: Context): Response<BaseApiResponse<GetCarByUserIdResponse>>? {
        val contentResolver = context.contentResolver
        val inputStream = contentResolver.openInputStream(updateCarRequest.imageUrl)
        val requestBody = inputStream?.readBytes()?.toRequestBody("image/*".toMediaTypeOrNull())
        val multipartBody = MultipartBody.Part.createFormData("file", "profile_image.jpg", requestBody!!)

        return CarApi.getApi()?.UpdateCarWithImage(carId = updateCarRequest.userId, plateNumber = updateCarRequest.plateNumber, brand = updateCarRequest.brand, file = multipartBody)
    }
}