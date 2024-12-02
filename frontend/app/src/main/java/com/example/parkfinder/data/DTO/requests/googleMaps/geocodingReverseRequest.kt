package com.example.parkfinder.data.DTO.requests.googleMaps

data class GeocodingReverseRequest(
    val latlng : String,
    val apiKey : String
)