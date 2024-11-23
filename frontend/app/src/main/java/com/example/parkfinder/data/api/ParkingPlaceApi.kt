package com.example.parkfinder.data.api

import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.parkingPlace.ParkingPlaceResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ParkingPlaceApi {

    @GET("ParkingPlace/getParkingPlace")
    suspend fun getParkingPlace(
        @Query("lat") id: Long
    ) : Response<BaseApiResponse<ParkingPlaceResponse>>

    companion object {
        fun getApi(): ParkingPlaceApi? {
            return ApiClient.client?.create(ParkingPlaceApi::class.java)
        }
    }
}