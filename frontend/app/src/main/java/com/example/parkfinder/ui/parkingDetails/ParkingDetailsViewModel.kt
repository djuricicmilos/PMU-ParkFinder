package com.example.parkfinder.ui.parkingDetails

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.data.DTO.requests.parking.ParkingRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingFullResponse
import com.example.parkfinder.data.repository.ParkingRepository
import kotlinx.coroutines.launch

class ParkingDetailsViewModel(application: Application) : AndroidViewModel(application) {
    val parkingRepository = ParkingRepository()

    val getFullDataAboutParkingResult: MutableLiveData<BaseResponse<ParkingFullResponse>> = MutableLiveData()

    fun getFullDataAboutParking(parkingId: Long) {

        getFullDataAboutParkingResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val parkingRequest = ParkingRequest(
                    id = parkingId
                )

                val response = parkingRepository.getFullDataAboutParking(parkingRequest = parkingRequest)
                Log.d("AAAAAAAAAAAAAAAAAAAAAAA", response?.body().toString())
                if (response?.body()!!.isSuccess) {
                    getFullDataAboutParkingResult.value = BaseResponse.Content<ParkingFullResponse> (
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()!!.data
                    )

                    Log.d("response.body()?.isSuccess", getFullDataAboutParkingResult.value.toString())
                } else {
                    getFullDataAboutParkingResult.value = BaseResponse.Error(response.body()?.message)
                }

            } catch (ex: Exception) {
                getFullDataAboutParkingResult.value = BaseResponse.Error(ex.message)
            }
        }
    }
}