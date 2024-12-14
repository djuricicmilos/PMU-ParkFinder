package com.example.parkfinder.data.DTO.requests.car

import android.net.Uri

data class UpdateCarRequest(
    val userId: Long,
    val plateNumber: String,
    val brand: String,
    val imageUrl: Uri
)
