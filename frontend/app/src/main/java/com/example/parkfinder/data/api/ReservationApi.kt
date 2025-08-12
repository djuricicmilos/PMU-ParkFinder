package com.example.parkfinder.data.api

import com.example.parkfinder.data.DTO.requests.reservation.AddReservationRequest
import com.example.parkfinder.data.DTO.requests.reservation.ReservationsByUserIdRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingFullResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingResponse
import com.example.parkfinder.data.DTO.responses.reservation.ReservationDTO
import com.example.parkfinder.data.DTO.responses.reservation.ReservationsByUserIdResponse
import com.example.parkfinder.data.models.Reservation
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ReservationApi {
    @GET("Reservation/GetReservationsByUserId")
    suspend fun getReservationsByUserId(
        @Query("Id") Id: Long
    ) : Response<BaseApiResponse<ReservationsByUserIdResponse>>

    @DELETE("Reservation/DeleteReservationsByUserId")
    suspend fun DeleteReservationById(
        @Query("Id") Id: Long
    ) : Response<BaseApiResponse<ReservationsByUserIdResponse>>

    @POST("Reservation/addReservation")
    suspend fun doReservation(
        @Body addReservationRequest: AddReservationRequest
    ) : Response<BaseApiResponse<Reservation>>

    @GET("Reservation/GetReservationById")
    suspend fun getReservationById(
        @Query("Id") Id: Long
    ) : Response<BaseApiResponse<ReservationDTO>>

    companion object {
        fun getApi(): ReservationApi? {
            return ApiClient.client?.create(ReservationApi::class.java)
        }
    }
}