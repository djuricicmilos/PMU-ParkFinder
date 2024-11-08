package com.example.parkfinder.data.DTO.responses

sealed class BaseResponse<out T> {
    data class Content<out T>(
        val isSuccess: Boolean,
        val message: String?,
        val data: List<T>?
    ) : BaseResponse<T>()

    data class Loading(val nothing: Nothing?=null) : BaseResponse<Nothing>()
    data class Error(val message: String?=null) : BaseResponse<Nothing>()
}