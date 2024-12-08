package com.example.parkfinder.data.repository

import android.util.Log
import com.example.parkfinder.data.DTO.requests.car.AddCarRequest
import com.example.parkfinder.data.DTO.requests.car.GetCarByUserIdRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.car.CarResponse
import com.example.parkfinder.data.DTO.responses.car.GetCarByUserIdResponse
import com.example.parkfinder.data.api.CarApi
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
    suspend fun updateCar(addCarRequest: AddCarRequest): Response<BaseApiResponse<GetCarByUserIdResponse>>? {
        Log.d("Request", addCarRequest.toString())
        return CarApi.getApi()?.UpdateCar(updateRequest = addCarRequest)
    }

}