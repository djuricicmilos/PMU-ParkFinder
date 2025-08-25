package com.example.parkfinder.data.DTO.requests.googleMaps

data class DistanceMatrixRequest (
    val destination: String,
    val origin: String,
    val unit: String,
    val apiKey : String
)