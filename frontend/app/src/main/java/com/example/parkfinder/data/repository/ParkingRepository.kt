package com.example.parkfinder.data.repository

import android.util.Log
import com.example.parkfinder.data.DTO.requests.parking.NearestParkingsRequest
import com.example.parkfinder.data.DTO.requests.parking.ParkingRequest
import com.example.parkfinder.data.DTO.requests.user.ProfileRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.parking.FrequentlyVisitedParkingsResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingFullResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingResponse
import com.example.parkfinder.data.api.ParkingApi
import retrofit2.Response

class ParkingRepository {
    suspend fun getFullDataAboutParking(parkingRequest: ParkingRequest): Response<BaseApiResponse<ParkingFullResponse>>? {
        Log.d("Request", parkingRequest.id.toString())
        return ParkingApi.getApi()?.getFullDataAboutParking(parkingRequest = parkingRequest.id)
    }

    suspend fun getNearestParkings(nearestParkingRequest: NearestParkingsRequest): Response<BaseApiResponse<ParkingResponse>>? {
        Log.d("Request", nearestParkingRequest.lat.toString())
        return ParkingApi.getApi()?.getNearestParkings(lat = nearestParkingRequest.lat, lng = nearestParkingRequest.lng)
    }

    suspend fun getParkingById(parkingRequest: ParkingRequest): Response<BaseApiResponse<ParkingResponse>>? {
        Log.d("Request", parkingRequest.toString())
        return ParkingApi.getApi()?.getParkingById(parkingRequest = parkingRequest.id)
    }

    suspend fun getFrequentlyVisitedParkings(profileRequest: ProfileRequest): Response<BaseApiResponse<FrequentlyVisitedParkingsResponse>>? {
        Log.d("Request", profileRequest.toString())
        return ParkingApi.getApi()?.getFrequentlyVisitedParkings(userId = profileRequest.id)
    }
}