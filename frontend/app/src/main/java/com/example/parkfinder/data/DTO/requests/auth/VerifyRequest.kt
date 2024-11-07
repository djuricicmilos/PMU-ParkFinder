package com.example.parkfinder.data.DTO.requests.auth

data class VerifyRequest (
    val email: String,
    val verificationCode: String
)