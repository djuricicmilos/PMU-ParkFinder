package com.example.parkfinder.data.DTO.responses.parking

import com.example.parkfinder.data.DTO.responses.parkingPlace.ParkingPlaceResponse

data class ParkingFullResponse(
    val numberOfFloors: Number,
    val address: String,
    val openingTime: Number,
    val closingTime: Number,
    val name: String,
    val imageUrl: String,
    val latitude: Double,
    val longitude: Double,
    val numberOfFreePlaces: Number,
    val parkingPlaces: List<ParkingPlaceResponse>
)
