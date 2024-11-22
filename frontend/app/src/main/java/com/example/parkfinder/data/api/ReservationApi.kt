package com.example.parkfinder.data.api

import com.example.parkfinder.data.DTO.requests.auth.RegisterRequest
import com.example.parkfinder.data.DTO.requests.reservation.AddReservationRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingResponse
import com.example.parkfinder.data.models.Reservation
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Query

interface ReservationApi {
    @GET("Reservation/addReservation")
    suspend fun doReservation(
        @Body addReservationRequest: AddReservationRequest
    ) : Response<BaseApiResponse<Reservation>>

    companion object {
        fun getApi(): ReservationApi? {
            return ApiClient.client?.create(ReservationApi::class.java)
        }
    }
}