package com.example.parkfinder.data.DTO.requests.auth

data class RegisterRequest(
    val name: String,
    val lastName: String,
    val email: String,
    val password: String,
    val phoneNumber: String
)
