package com.example.parkfinder.data.models

data class ParkingPlace(
    val id: Long,
    val name: String,
    val floorNumber: Number,
    val rate: Double,
    val parkingId: Long,
    val statusId: Long
)
