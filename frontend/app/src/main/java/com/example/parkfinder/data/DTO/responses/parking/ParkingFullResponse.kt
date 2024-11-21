package com.example.parkfinder.data.DTO.responses.parking

import com.example.parkfinder.data.DTO.responses.parkingPlace.ParkingPlaceResponse
import java.util.Date

data class ParkingFullResponse(
    val numberOfFloors: Number,
    val address: String,
    val openingTime: Date,
    val closingTime: Date,
    val name: String,
    val imageUrl: String,
    val latitude: Double,
    val longitude: Double,
    val numberOfFreePlaces: Number,
    val parkingPlaces: List<ParkingPlaceResponse>
)
