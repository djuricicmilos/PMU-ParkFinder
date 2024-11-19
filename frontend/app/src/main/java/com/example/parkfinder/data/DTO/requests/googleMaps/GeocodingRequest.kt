package com.example.parkfinder.data.DTO.requests.googleMaps

data class GeocodingRequest(
    val address : String,
    val apiKey : String
)