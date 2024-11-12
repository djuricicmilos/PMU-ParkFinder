package com.example.parkfinder.data.api

import com.example.parkfinder.data.DTO.requests.parking.ParkingRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ParkingApi {
    @GET("Parking/getParking")
    suspend fun getParking(
        @Query("id") parkingRequest: Long
    ) : Response<BaseApiResponse<ParkingResponse>>

    companion object {
        fun getApi(): ParkingApi? {
            return ApiClient.client?.create(ParkingApi::class.java)
        }
    }
}