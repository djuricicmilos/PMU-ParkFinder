package com.example.parkfinder.data.DTO.responses.parkingPlace

import com.example.parkfinder.data.DTO.responses.parkingPlaceStatus.ParkingPlaceStatusResponse

data class ParkingPlaceResponse(
    val id: Long,
    val name: String,
    val floorNumber: Number,
    val rate: Double,
    val status: ParkingPlaceStatusResponse
)
