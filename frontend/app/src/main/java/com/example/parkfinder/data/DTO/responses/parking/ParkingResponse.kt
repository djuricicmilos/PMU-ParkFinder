package com.example.parkfinder.data.DTO.responses.parking

import java.util.Date

data class ParkingResponse(
    val id: Long,
    val numberOfFloors: Number,
    val address: String,
    val openingTime: Date,
    val closingTime: Date,
    val name: String,
    val imageUrl: String,
    val latitude: Double,
    val longitude: Double,
    var numOfFreeParkingPlaces: Int? = 0
)
