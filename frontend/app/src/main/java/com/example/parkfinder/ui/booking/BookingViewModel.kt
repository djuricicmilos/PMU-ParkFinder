package com.example.parkfinder.ui.booking

import android.app.Application
import android.location.Location
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.data.DTO.requests.parking.ParkingRequest
import com.example.parkfinder.data.DTO.requests.reservation.AddReservationRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingFullResponse
import com.example.parkfinder.data.models.Reservation
import com.example.parkfinder.data.repository.ReservationRepository
import kotlinx.coroutines.launch

class BookingViewModel (application: Application) : AndroidViewModel(application)
{
    //val googleMapsRepositoryRepository = GoogleMapsRepository()
    //val parkingPlaceRepository = ParkingPlaceRepository()
    val reservationRepository = ReservationRepository()
    //val carRepository = CarRepository()

    //val googleMapsResult: MutableLiveData<BaseResponse<>> = MutableLiveData()
    //val parkingPlaceResult: MutableLiveData<BaseResponse<>> = MutableLiveData()
    val reservationResult: MutableLiveData<BaseResponse<Reservation>> = MutableLiveData()
    //val carResult: MutableLiveData<BaseResponse<>> = MutableLiveData()

    fun doReservation(userId: Long, parkingPlaceId: Long) {

        reservationResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val addReservationRequest = AddReservationRequest(
                    userId = userId,
                    parkingPlaceId = parkingPlaceId
                )

                val response = reservationRepository.doReservation(addReservationRequest = addReservationRequest)
                Log.d("AAAAAAAAAAAAAAAAAAAAAAA", response?.body().toString())
                if (response?.body()!!.isSuccess) {
                    reservationResult.value = BaseResponse.Content<Reservation>(
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()!!.data
                    )

                    Log.d(
                        "response.body()?.isSuccess",
                        reservationResult.value.toString()
                    )
                } else {
                    reservationResult.value =
                        BaseResponse.Error(response.body()?.message)
                }

            } catch (ex: Exception) {
                reservationResult.value = BaseResponse.Error(ex.message)
            }
        }
    }
}