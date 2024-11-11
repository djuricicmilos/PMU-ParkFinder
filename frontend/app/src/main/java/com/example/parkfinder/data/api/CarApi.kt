package com.example.parkfinder.data.api

import com.example.parkfinder.data.DTO.requests.car.AddCarRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.car.CarResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface CarApi {

    @POST("Car/addCar")
    suspend fun addCar(
        @Body addCarRequest: AddCarRequest
    ) : Response<BaseApiResponse<CarResponse>>

    companion object {
        fun getApi(): CarApi? {
            return ApiClient.client?.create(CarApi::class.java)
        }
    }
}