package com.example.parkfinder.data.repository

import android.util.Log
import com.example.parkfinder.data.DTO.requests.googleMaps.GeocodingRequest
import com.example.parkfinder.data.DTO.responses.googleMaps.GeocodingResponse
import com.example.parkfinder.data.api.GoogleMapsApi
import retrofit2.Response

class GoogleMapsRepository{

    suspend fun getLocationByAddress(geocodingRequest: GeocodingRequest): Response<GeocodingResponse>? {
        Log.d("Request", geocodingRequest.address)
        return GoogleMapsApi.getApi()?.getLocationByAddress(geocodingRequest.address, geocodingRequest.apiKey)

    }
}
