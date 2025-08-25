package com.example.parkfinder.data.DTO.responses.googleMaps

data class GeocodingReverseResponse(
    val results: List<GeocodingReverseResult>
)

data class GeocodingReverseResult(
    val place_id: String
)