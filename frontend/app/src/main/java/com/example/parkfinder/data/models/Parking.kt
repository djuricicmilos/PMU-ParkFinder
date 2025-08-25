package com.example.parkfinder.data.models

data class Parking(
    val id: Long,
    val numberOfFloors: Number,
    val adress: String,
    val openingTime: Number,
    val closingTime: Number,
    val name: String,
    val imageUrl: String
)
