package com.example.parkfinder.data.DTO.responses.reservation

data class ReservationDTO(
    val reservationId: Long,
    val parkingAdress: String,
    val parkingName: String,
    val imageUrl: String,
    val numOfFreePlaces: Long,
    val startTime:String,
    val endTime:String,
    var isActive:Boolean,
    var parkingId:Long,
    var parkingPlaceId:Long
)
