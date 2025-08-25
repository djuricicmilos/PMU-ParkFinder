package com.example.parkfinder.data.DTO.requests.reservation

data class AddReservationRequest(
    val userId: Long,
    val parkingPlaceId: Long,
    val minutes: Long
)
