package com.example.parkfinder.data.DTO.requests.car

data class AddCarRequest(
    val userId: Long,
    val plateNumber: String,
    val brand: String,
    val imageUrl: String
)