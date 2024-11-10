package com.example.parkfinder.data.DTO.requests.profile

data class UpdateProfileRequest (
    val id: Long,
    val name: String,
    val lastName: String,
    val password: String,
    val phoneNumber: String,
)