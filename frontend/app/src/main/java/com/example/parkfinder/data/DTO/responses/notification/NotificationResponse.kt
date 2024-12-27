package com.example.parkfinder.data.DTO.responses.notification

import org.joda.time.DateTime

data class NotificationResponse(
    val parkingPlaceId: Long,
    val userId: Long,
    val createdAt: DateTime
)
