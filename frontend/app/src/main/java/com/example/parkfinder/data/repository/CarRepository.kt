package com.example.parkfinder.data.repository

import android.util.Log
import com.example.parkfinder.data.DTO.requests.car.AddCarRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.car.CarResponse
import com.example.parkfinder.data.api.CarApi
import retrofit2.Response

class CarRepository {

    suspend fun addCar(addCarRequest: AddCarRequest): Response<BaseApiResponse<CarResponse>>? {
        Log.d("Request", addCarRequest.toString())
        return CarApi.getApi()?.addCar(addCarRequest = addCarRequest)
    }
}