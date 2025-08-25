package com.example.parkfinder.ui.confirmArrival

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.data.DTO.requests.parking.ParkingRequest
import com.example.parkfinder.data.DTO.requests.parkingPlace.UpdateRateParkingPlace
import com.example.parkfinder.data.DTO.requests.reservation.ReservationByIdRequest
import com.example.parkfinder.data.DTO.requests.reservation.ReservationsByUserIdRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingResponse
import com.example.parkfinder.data.DTO.responses.parkingPlace.ParkingPlaceResponse
import com.example.parkfinder.data.DTO.responses.reservation.ReservationDTO
import com.example.parkfinder.data.DTO.responses.reservation.ReservationsByUserIdResponse
import com.example.parkfinder.data.repository.ParkingPlaceRepository
import com.example.parkfinder.data.repository.ParkingRepository
import com.example.parkfinder.data.repository.ReservationRepository
import kotlinx.coroutines.launch

class ConfirmArrivalViewModel(application: Application) : AndroidViewModel(application) {
    val parkingRepository = ParkingRepository()
    val parkingPlaceRepository = ParkingPlaceRepository()
    val reservationRepository = ReservationRepository()

    val getParkingResult: MutableLiveData<BaseResponse<ParkingResponse>> = MutableLiveData()
    val getParkingPlaceResult: MutableLiveData<BaseResponse<ParkingPlaceResponse>> = MutableLiveData()
    val reservationResult: MutableLiveData<BaseResponse<ReservationDTO>> = MutableLiveData()
    val updateParkingPlaceRateResult: MutableLiveData<BaseResponse<ParkingPlaceResponse>> = MutableLiveData()

    fun updateParkingPlaceRate(parkingPlaceId: Long, rate: Float)
    {
        updateParkingPlaceRateResult.value = BaseResponse.Loading()

        viewModelScope.launch {
            try {
                val updateParkingPlaceRequest = UpdateRateParkingPlace(
                    parkingPlaceId = parkingPlaceId,
                    rate = rate
                )

                val response = parkingPlaceRepository.updateRateParkingPlace(updateParkingPlaceRequest)
                Log.d("BODY", parkingPlaceId.toString())
                if (response?.body()?.isSuccess == true) {
                    updateParkingPlaceRateResult.value = BaseResponse.Content(
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()?.data ?: emptyList()
                    )

                } else {
                    updateParkingPlaceRateResult.value = BaseResponse.Error("poruka greske")
                }
            } catch (ex: Exception) {
                updateParkingPlaceRateResult.value = BaseResponse.Error(ex.message)
            }
        }
    }

    fun getReservationById(reservationId: Long)
    {
        reservationResult.value = BaseResponse.Loading() // Ensure parentheses here

        viewModelScope.launch {
            try {
                val resRequest = ReservationByIdRequest(Id = reservationId)

                val response = reservationRepository.GetReservationById(request = resRequest)
                Log.d("BODY", reservationId.toString())
                if (response?.body()?.isSuccess == true) {
                    reservationResult.value = BaseResponse.Content(
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()?.data ?: emptyList()
                    )

                } else {
                    reservationResult.value = BaseResponse.Error("poruka greske")
                }
            } catch (ex: Exception) {
                reservationResult.value = BaseResponse.Error(ex.message)
            }
        }
    }

    fun getParking(parkingId: Long) {

        getParkingResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val parkingRequest = ParkingRequest(
                    id = parkingId
                )

                val response = parkingRepository.getParkingById(parkingRequest = parkingRequest)
                Log.d("AAAAAAAAAAAAAAAAAAAAAAA", response?.body().toString())
                if (response?.body()!!.isSuccess) {
                    getParkingResult.value = BaseResponse.Content<ParkingResponse> (
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()!!.data
                    )

                    Log.d("response.body()?.isSuccess", getParkingResult.value.toString())
                } else {
                    getParkingResult.value = BaseResponse.Error(response.body()?.message)
                }

            } catch (ex: Exception) {
                getParkingResult.value = BaseResponse.Error(ex.message)
            }
        }
    }

    fun getParkingPlace(parkingPlaceId: Long)
    {
        getParkingPlaceResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val response = parkingPlaceRepository.getParkingPlace(parkingPlaceId = parkingPlaceId)
                Log.d("AAAAAAAAAAAAAAAAAAAAAAA", response?.body().toString())
                if (response?.body()!!.isSuccess) {
                    getParkingPlaceResult.value = BaseResponse.Content<ParkingPlaceResponse>(
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()!!.data
                    )

                    Log.d(
                        "response.body()?.isSuccess",
                        getParkingPlaceResult.value.toString()
                    )
                } else {
                    getParkingPlaceResult.value =
                        BaseResponse.Error(response.body()?.message)
                }

            } catch (ex: Exception) {
                getParkingPlaceResult.value = BaseResponse.Error(ex.message)
            }
        }
    }
}