package com.example.parkfinder.ui.home

import android.app.Application
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.BuildConfig
import com.example.parkfinder.data.DTO.requests.car.GetCarByUserIdRequest
import com.example.parkfinder.data.DTO.requests.googleMaps.GeocodingReverseRequest
import com.example.parkfinder.data.DTO.requests.reservation.ReservationsByUserIdRequest
import com.example.parkfinder.data.DTO.requests.user.ProfileRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.car.GetCarByUserIdResponse
import com.example.parkfinder.data.DTO.responses.googleMaps.DistanceMatrix
import com.example.parkfinder.data.DTO.responses.googleMaps.GeocodingReverseResult
import com.example.parkfinder.data.DTO.responses.parking.FrequentlyVisitedParkingsResponse
import com.example.parkfinder.data.DTO.responses.parkingPlace.ParkingPlaceResponse
import com.example.parkfinder.data.DTO.responses.reservation.ReservationsByUserIdResponse
import com.example.parkfinder.data.DTO.responses.user.ProfileResponse
import com.example.parkfinder.data.repository.CarRepository
import com.example.parkfinder.data.repository.ParkingRepository
import com.example.parkfinder.data.repository.ReservationRepository
import com.example.parkfinder.data.repository.UserRepository
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    val reservationRepository = ReservationRepository()
    val userRepository = UserRepository()
    val parkingRepository = ParkingRepository()

    val reservationResult: MutableLiveData<BaseResponse<ReservationsByUserIdResponse>> = MutableLiveData()
    val profileResult: MutableLiveData<BaseResponse<ProfileResponse>> = MutableLiveData()
    val frequentlyVisitedParkingsResult: MutableLiveData<BaseResponse<FrequentlyVisitedParkingsResponse>> = MutableLiveData()

    fun getReservationList(userId: Long)
    {
        reservationResult.value = BaseResponse.Loading() // Ensure parentheses here

        viewModelScope.launch {
            try {
                val resRequest = ReservationsByUserIdRequest(Id = userId)

                val response = reservationRepository.GetReservationsByUserId(request = resRequest)
                Log.d("BODY", userId.toString())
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

    fun getFrequentlyVisitedParkings(userId: Long)
    {
        frequentlyVisitedParkingsResult.value = BaseResponse.Loading()

        viewModelScope.launch {
            try {
                val profileRequest = ProfileRequest(id = userId)

                val response = parkingRepository.getFrequentlyVisitedParkings(profileRequest = profileRequest)

                if (response?.body()?.isSuccess == true) {
                    frequentlyVisitedParkingsResult.value = BaseResponse.Content(
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()?.data ?: emptyList()
                    )
                } else {
                    frequentlyVisitedParkingsResult.value = BaseResponse.Error("poruka greske")
                }
            } catch (ex: Exception) {
                frequentlyVisitedParkingsResult.value = BaseResponse.Error(ex.message)
            }
        }
    }

    fun getUser(userId: Long)
    {
        profileResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val profileRequest = ProfileRequest(
                    id = userId,
                )

                val response = userRepository.GetUserInfo(profileRequest = profileRequest)

                if (response?.body()!!.isSuccess) {
                    profileResult.value = BaseResponse.Content<ProfileResponse> (
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()!!.data
                    )

                    Log.d("response.body()?.isSuccess", profileResult.value.toString())
                } else {
                    profileResult.value = BaseResponse.Error(response.body()?.message)
                }

            } catch (ex: Exception) {
                profileResult.value = BaseResponse.Error(ex.message)
            }
        }
    }
}