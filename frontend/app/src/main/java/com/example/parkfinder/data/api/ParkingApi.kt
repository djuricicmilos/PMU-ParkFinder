package com.example.parkfinder.data.api

import com.example.parkfinder.data.DTO.requests.parking.ParkingRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.parking.FrequentlyVisitedParkingsResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingFullResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ParkingApi {
    @GET("Parking/getParking")
    suspend fun getFullDataAboutParking(
        @Query("id") parkingRequest: Long
    ) : Response<BaseApiResponse<ParkingFullResponse>>

    @GET("Parking/getNearestParkings")
    suspend fun getNearestParkings(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double
    ) : Response<BaseApiResponse<ParkingResponse>>

    @GET("Parking/getParking")
    suspend fun getParkingById(
        @Query("id") parkingRequest: Long
    ) : Response<BaseApiResponse<ParkingResponse>>

    @GET("Parking/getFrequentlyVisitedParkings")
    suspend fun getFrequentlyVisitedParkings(
        @Query("userId") userId: Long
    ) : Response<BaseApiResponse<FrequentlyVisitedParkingsResponse>>

    companion object {
        fun getApi(): ParkingApi? {
            return ApiClient.client?.create(ParkingApi::class.java)
        }
    }
}