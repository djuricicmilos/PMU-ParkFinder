package com.example.parkfinder.data.DTO.responses.user

data class ProfileResponse(
    val name: String,
    val lastName: String,
    val email: String,
    val phoneNumber: String,
    val imageUrl: String
)