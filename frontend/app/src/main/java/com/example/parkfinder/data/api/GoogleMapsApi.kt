package com.example.parkfinder.data.api

import com.example.parkfinder.data.DTO.responses.googleMaps.GeocodingResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface GoogleMapsApi {

    @GET("geocode/json")
    suspend fun getLocationByAddress(
        @Query("address") address: String,
        @Query("key") apiKey: String
    ): Response<GeocodingResponse>

    companion object {
        fun getApi(): GoogleMapsApi? {
            return ApiClient.mapsClient?.create(GoogleMapsApi::class.java)
        }
    }
}