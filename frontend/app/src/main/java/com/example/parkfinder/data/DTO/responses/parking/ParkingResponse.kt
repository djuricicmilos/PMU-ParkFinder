package com.example.parkfinder.data.DTO.responses.parking

data class ParkingResponse(
    val id: Long,
    val numberOfFloors: Number,
    val adress: String,
    val openingTime: Number,
    val closingTime: Number,
    val name: String,
    val imageUrl: String,
    val latitude: Double,
    val longitude: Double
)
