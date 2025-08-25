package com.example.parkfinder.data.repository

import android.util.Log
import com.example.parkfinder.data.DTO.requests.car.AddCarRequest
import com.example.parkfinder.data.DTO.requests.car.GetCarByUserIdRequest
import com.example.parkfinder.data.DTO.requests.reservation.AddReservationRequest
import com.example.parkfinder.data.DTO.requests.reservation.ReservationByIdRequest
import com.example.parkfinder.data.DTO.requests.reservation.ReservationsByUserIdRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.car.CarResponse
import com.example.parkfinder.data.DTO.responses.car.GetCarByUserIdResponse
import com.example.parkfinder.data.DTO.responses.reservation.ReservationDTO
import com.example.parkfinder.data.DTO.responses.reservation.ReservationsByUserIdResponse
import com.example.parkfinder.data.api.CarApi
import com.example.parkfinder.data.api.ReservationApi
import com.example.parkfinder.data.models.Reservation
import retrofit2.Response

class ReservationRepository {
    suspend fun GetReservationsByUserId(request: ReservationsByUserIdRequest): Response<BaseApiResponse<ReservationsByUserIdResponse>>? {
        Log.d("Request", request.toString())
        return ReservationApi.getApi()?.getReservationsByUserId(Id = request.Id)
    }
    
    suspend fun DeleteReservationById(request: ReservationsByUserIdRequest): Response<BaseApiResponse<ReservationsByUserIdResponse>>? {
        Log.d("DeleteRequest", request.toString())
        return ReservationApi.getApi()?.DeleteReservationById(Id = request.Id)
    }

    suspend fun doReservation(addReservationRequest: AddReservationRequest): Response<BaseApiResponse<Reservation>>? {
        Log.d("Request", addReservationRequest.userId.toString())
        return ReservationApi.getApi()?.doReservation(addReservationRequest = addReservationRequest)
    }

    suspend fun GetReservationById(request: ReservationByIdRequest): Response<BaseApiResponse<ReservationDTO>>? {
        Log.d("Request", request.toString())
        return ReservationApi.getApi()?.getReservationById(Id = request.Id)
    }
}