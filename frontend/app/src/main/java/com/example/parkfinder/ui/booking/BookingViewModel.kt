package com.example.parkfinder.ui.booking

import android.app.Application
import android.location.Location
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.data.DTO.requests.parking.ParkingRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingFullResponse
import kotlinx.coroutines.launch

class BookingViewModel (application: Application) : AndroidViewModel(application)
{
    //val googleMapsRepositoryRepository = GoogleMapsRepository()
    //val parkingPlaceRepository = ParkingPlaceRepository()
    //val reservationRepository = ReservationRepository()
    //val carRepository = CarRepository()

    //val googleMapsResult: MutableLiveData<BaseResponse<>> = MutableLiveData()
    //val parkingPlaceResult: MutableLiveData<BaseResponse<>> = MutableLiveData()
    //val reservationResult: MutableLiveData<BaseResponse<>> = MutableLiveData()
    //val carResult: MutableLiveData<BaseResponse<>> = MutableLiveData()

//    fun getDistanceAndTime(parkingId: Long, currentLocationLat: Long, currentLocationLng: Long) {
//
//        googleMapsResult.value = BaseResponse.Loading()
//        viewModelScope.launch {
//            try {
//
//                val parkingRequest = ParkingRequest(
//                    id = parkingId
//                )
//
//                val response =
//                    googleMapsRepository.getFullDataAboutParking(parkingRequest = parkingRequest)
//                Log.d("AAAAAAAAAAAAAAAAAAAAAAA", response?.body().toString())
//                if (response?.body()!!.isSuccess) {
//                    googleMapsRepository.value = BaseResponse.Content<ParkingFullResponse>(
//                        isSuccess = response.body()!!.isSuccess,
//                        message = response.body()!!.message,
//                        data = response.body()!!.data
//                    )
//
//                    Log.d(
//                        "response.body()?.isSuccess",
//                        getFullDataAboutParkingResult.value.toString()
//                    )
//                } else {
//                    getFullDataAboutParkingResult.value =
//                        BaseResponse.Error(response.body()?.message)
//                }
//
//            } catch (ex: Exception) {
//                getFullDataAboutParkingResult.value = BaseResponse.Error(ex.message)
//            }
//        }
//    }
}