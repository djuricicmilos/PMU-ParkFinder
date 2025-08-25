package com.example.parkfinder.data.DTO.responses.car

data class CarResponse(
    val id: Long,
    val plateNumber: String,
    val brand: String,
    val imageUrl: String
)