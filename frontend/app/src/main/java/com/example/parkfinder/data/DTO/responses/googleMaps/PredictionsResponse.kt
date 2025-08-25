package com.example.parkfinder.data.DTO.responses.googleMaps

data class PredictionsResponse(
    val predictions: ArrayList<Prediction>
)

data class PredictionTerm(
    val offset: Int,
    val value: String
)

data class Prediction(
    val description: String,
    val terms: List<PredictionTerm>
)