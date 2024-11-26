package com.example.parkfinder.data.api

import com.example.parkfinder.data.DTO.requests.reservation.AddReservationRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.models.Reservation
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ReservationApi {
    @POST("Reservation/addReservation")
    suspend fun doReservation(
        @Body addReservationRequest: AddReservationRequest
    ) : Response<BaseApiResponse<Reservation>>

    companion object {
        fun getApi(): ReservationApi? {
            return ApiClient.client?.create(ReservationApi::class.java)
        }
    }
}