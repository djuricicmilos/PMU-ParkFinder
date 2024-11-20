package com.example.parkfinder.ui.reservationList

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.data.DTO.requests.car.GetCarByUserIdRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.car.GetCarByUserIdResponse
import com.example.parkfinder.data.repository.CarRepository
import kotlinx.coroutines.launch

class ReservationListViewModel(application: Application) : AndroidViewModel(application) {
    val reservationRepository = CarRepository()
    val reservationResult: MutableLiveData<BaseResponse<GetCarByUserIdResponse>> = MutableLiveData()

    fun reservationAll(id: Long) {
        reservationResult.value = BaseResponse.Loading() // Ensure parentheses here

        viewModelScope.launch {
            try {
                val carRequest = GetCarByUserIdRequest(id = id)

                val response = reservationRepository.GetCarByUser(request = carRequest)

                if (response?.body()?.isSuccess == true) {
                    reservationResult.value = BaseResponse.Content(
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()?.data ?: emptyList()
                    )
                } else {
                    reservationResult.value = BaseResponse.Error("poruka greska")
                }
            } catch (ex: Exception) {
                reservationResult.value = BaseResponse.Error(ex.message)
            }
        }
    }
    fun deleteReservation(id: Long) {
        reservationResult.value = BaseResponse.Loading() // Ensure parentheses here

        viewModelScope.launch {
            try {
                val carRequest = GetCarByUserIdRequest(id = id)

                val response = reservationRepository.DeleteCar(request = carRequest)

                if (response?.body()?.isSuccess == true) {
                    reservationResult.value = BaseResponse.Content(
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()?.data ?: emptyList()
                    )
                } else {
                    reservationResult.value = BaseResponse.Error("poruka greska")
                }
            } catch (ex: Exception) {
                reservationResult.value = BaseResponse.Error(ex.message)
            }
        }
    }
}