package com.example.parkfinder.data.api

import com.example.parkfinder.data.DTO.requests.parkingPlace.UpdateRateParkingPlace
import com.example.parkfinder.data.DTO.requests.reservation.AddReservationRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.parkingPlace.ParkingPlaceResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ParkingPlaceApi {

    @GET("ParkingPlace/getParkingPlace")
    suspend fun getParkingPlace(
        @Query("id") id: Long
    ) : Response<BaseApiResponse<ParkingPlaceResponse>>

    @POST("ParkingPlace/updateRateParkingPlace")
    suspend fun updateRateParkingPlace(
        @Body updateRateParkingPlace: UpdateRateParkingPlace
    ) : Response<BaseApiResponse<ParkingPlaceResponse>>

    companion object {
        fun getApi(): ParkingPlaceApi? {
            return ApiClient.client?.create(ParkingPlaceApi::class.java)
        }
    }
}