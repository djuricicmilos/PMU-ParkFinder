package com.example.parkfinder.data.DTO.responses.parking

import java.util.Date

data class FrequentlyVisitedParkingsResponse(
    val count: Long,
    val parking: ParkingResponse
)