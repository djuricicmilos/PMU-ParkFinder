package com.example.parkfinder.data.models

data class Reservation(
    val id: Long,
    val userId: Long,
    val parkingPlaceId: Long,
    val name: String,
    val image: String
)
