package com.example.parkfinder.data.repository

import android.util.Log
import com.example.parkfinder.data.DTO.requests.parkingPlace.UpdateRateParkingPlace
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.parkingPlace.ParkingPlaceResponse
import com.example.parkfinder.data.api.ParkingPlaceApi
import retrofit2.Response

class ParkingPlaceRepository {
    suspend fun getParkingPlace(parkingPlaceId: Long): Response<BaseApiResponse<ParkingPlaceResponse>>? {
        Log.d("Request", parkingPlaceId.toString())
        return ParkingPlaceApi.getApi()?.getParkingPlace(id = parkingPlaceId)
    }

    suspend fun updateRateParkingPlace(updateRateParkingPlace: UpdateRateParkingPlace): Response<BaseApiResponse<ParkingPlaceResponse>>? {
        Log.d("Request", updateRateParkingPlace.toString())
        return ParkingPlaceApi.getApi()?.updateRateParkingPlace(updateRateParkingPlace = updateRateParkingPlace)
    }
}