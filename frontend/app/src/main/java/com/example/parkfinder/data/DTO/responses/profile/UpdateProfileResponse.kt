package com.example.parkfinder.data.DTO.responses.profile

data class UpdateProfileResponse(
    val name: String,
    val lastName: String,
    val password: String,
    val phoneNumber: String,
    val imageUrl: String
)