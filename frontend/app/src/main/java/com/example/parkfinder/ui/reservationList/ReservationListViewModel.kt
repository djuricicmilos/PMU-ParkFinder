package com.example.parkfinder.ui.reservationList

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.data.DTO.requests.car.GetCarByUserIdRequest
import com.example.parkfinder.data.DTO.requests.reservation.ReservationsByUserIdRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.car.GetCarByUserIdResponse
import com.example.parkfinder.data.DTO.responses.reservation.ReservationsByUserIdResponse
import com.example.parkfinder.data.repository.CarRepository
import com.example.parkfinder.data.repository.ReservationRepository
import kotlinx.coroutines.launch

class ReservationListViewModel(application: Application) : AndroidViewModel(application) {
    val reservationRepository = ReservationRepository()
    val reservationResult: MutableLiveData<BaseResponse<ReservationsByUserIdResponse>> = MutableLiveData()

    fun reservationAll(id: Long) {
        reservationResult.value = BaseResponse.Loading() // Ensure parentheses here

        viewModelScope.launch {
            try {
                val resRequest = ReservationsByUserIdRequest(Id = id)

                val response = reservationRepository.GetReservationsByUserId(request = resRequest)
                Log.d("BODY",id.toString())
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
                val carRequest = ReservationsByUserIdRequest(Id = id)

                val response = reservationRepository.DeleteReservationById(request = carRequest)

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