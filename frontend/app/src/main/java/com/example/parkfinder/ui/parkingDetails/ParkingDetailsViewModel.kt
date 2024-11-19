package com.example.parkfinder.ui.parkingDetails

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.data.DTO.requests.parking.ParkingRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingResponse
import com.example.parkfinder.data.repository.ParkingRepository
import kotlinx.coroutines.launch

class ParkingDetailsViewModel(application: Application) : AndroidViewModel(application) {
    val parkingRepository = ParkingRepository()
    val getParkingResult: MutableLiveData<BaseResponse<ParkingResponse>> = MutableLiveData()

    fun getParking() {

        getParkingResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val parkingRequest = ParkingRequest(
                    id = 1
                )

                val response = parkingRepository.getParking(parkingRequest = parkingRequest)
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
}