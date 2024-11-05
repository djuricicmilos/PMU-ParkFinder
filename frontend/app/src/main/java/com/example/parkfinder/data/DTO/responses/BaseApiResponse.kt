package com.example.parkfinder.data.DTO.responses

data class BaseApiResponse<T>(
    val isSuccess: Boolean,
    val message: String?,
    val data: List<T>?
)
