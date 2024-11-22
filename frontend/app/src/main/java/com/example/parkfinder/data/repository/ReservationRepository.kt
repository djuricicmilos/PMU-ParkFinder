package com.example.parkfinder.data.repository

import android.util.Log
import com.example.parkfinder.data.DTO.requests.parking.NearestParkingsRequest
import com.example.parkfinder.data.DTO.requests.reservation.AddReservationRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingResponse
import com.example.parkfinder.data.api.ParkingApi
import com.example.parkfinder.data.api.ReservationApi
import com.example.parkfinder.data.models.Reservation
import retrofit2.Response

class ReservationRepository {
    suspend fun doReservation(addReservationRequest: AddReservationRequest): Response<BaseApiResponse<Reservation>>? {
        Log.d("Request", addReservationRequest.userId.toString())
        return ReservationApi.getApi()?.doReservation(addReservationRequest = addReservationRequest)
    }
}