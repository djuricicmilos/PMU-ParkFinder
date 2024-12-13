package com.example.parkfinder.data.repository

import android.util.Log
import com.example.parkfinder.data.DTO.requests.googleMaps.DistanceMatrixRequest
import com.example.parkfinder.data.DTO.requests.googleMaps.GeocodingRequest
import com.example.parkfinder.data.DTO.requests.googleMaps.GeocodingReverseRequest
import com.example.parkfinder.data.DTO.requests.googleMaps.PredictionsRequest
import com.example.parkfinder.data.DTO.responses.googleMaps.DistanceMatrixResponse
import com.example.parkfinder.data.DTO.responses.googleMaps.GeocodingResponse
import com.example.parkfinder.data.DTO.responses.googleMaps.GeocodingReverseResponse
import com.example.parkfinder.data.DTO.responses.googleMaps.PredictionsResponse
import com.example.parkfinder.data.api.GoogleMapsApi
import retrofit2.Response

class GoogleMapsRepository{

    suspend fun getLocationByAddress(geocodingRequest: GeocodingRequest): Response<GeocodingResponse>? {
        Log.d("Request", geocodingRequest.address)
        return GoogleMapsApi.getApi()?.getLocationByAddress(geocodingRequest.address, geocodingRequest.apiKey)
    }

    suspend fun getDistanceByAddress(distanceMatrixRequest: DistanceMatrixRequest): Response<DistanceMatrixResponse>? {
        Log.d("Request", distanceMatrixRequest.destination)
        return GoogleMapsApi.getApi()?.getDistanceByAddress(distanceMatrixRequest.destination, distanceMatrixRequest.origin, distanceMatrixRequest.unit, distanceMatrixRequest.apiKey)
    }

    suspend fun getPlaceId(geocodingReverseRequest: GeocodingReverseRequest): Response<GeocodingReverseResponse>? {
        Log.d("Request", geocodingReverseRequest.latlng)
        return GoogleMapsApi.getApi()?.getPlaceId(geocodingReverseRequest.latlng, geocodingReverseRequest.apiKey)
    }

    suspend fun getPredictions(predictionsRequest: PredictionsRequest): Response<PredictionsResponse>? {
        Log.d("Request", predictionsRequest.input)
        return GoogleMapsApi.getApi()?.getPredictions(apiKey = predictionsRequest.apiKey, input = predictionsRequest.input)
    }
}
