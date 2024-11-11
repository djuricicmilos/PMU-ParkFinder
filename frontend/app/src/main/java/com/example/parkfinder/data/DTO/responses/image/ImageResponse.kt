package com.example.parkfinder.data.DTO.responses.image

data class ImageResponse(
    val isSuccess: Boolean,
    val message: String?,
    val data: List<ImageData>?
)

data class ImageData(
    val data: ImageUrl?
)

data class ImageUrl(
    val display_url: String?
)