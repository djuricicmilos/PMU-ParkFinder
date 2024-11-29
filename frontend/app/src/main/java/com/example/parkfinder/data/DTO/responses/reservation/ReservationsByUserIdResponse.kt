package com.example.parkfinder.data.DTO.responses.reservation

data class ReservationsByUserIdResponse(
    val reservationId:Long,

    val parkingPlaceId:Long,
    val parkingPlaceName:String,
    val floorNumber:Int,
    val rate:Double,
    val userCarId:Long,

    val parkingId:Long,
    val parkingAdress:String,
    val parkingName:String,
    val imageUrl:String,

    val numOfFreePlaces:Long
)