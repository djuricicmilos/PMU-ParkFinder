package com.example.parkfinder.data.api

import com.example.parkfinder.data.DTO.responses.googleMaps.DistanceMatrixResponse
import com.example.parkfinder.data.DTO.responses.googleMaps.GeocodingResponse
import com.example.parkfinder.data.DTO.responses.googleMaps.GeocodingReverseResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface GoogleMapsApi {

    @GET("geocode/json")
    suspend fun getLocationByAddress(
        @Query("address") address: String,
        @Query("key") apiKey: String
    ): Response<GeocodingResponse>

    @GET("geocode/json")
    suspend fun getPlaceId(
        @Query("latlng") latlng: String,
        @Query("key") apiKey: String
    ): Response<GeocodingReverseResponse>

    @GET("distancematrix/json")
    suspend fun getDistanceByAddress(
        @Query("destinations") destination: String,
        @Query("origins") origin: String,
        @Query("units") unit: String,
        @Query("key") apiKey: String
    ): Response<DistanceMatrixResponse>

    companion object {
        fun getApi(): GoogleMapsApi? {
            return ApiClient.mapsClient?.create(GoogleMapsApi::class.java)
        }
    }
}