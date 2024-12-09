package com.example.parkfinder.ui.carList

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.data.DTO.requests.car.GetCarByUserIdRequest
import com.example.parkfinder.data.DTO.requests.reservation.ReservationsByUserIdRequest
import com.example.parkfinder.data.DTO.requests.user.ProfileRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.car.GetCarByUserIdResponse
import com.example.parkfinder.data.DTO.responses.user.ProfileResponse
import com.example.parkfinder.data.repository.CarRepository
import com.example.parkfinder.data.repository.UserRepository
import kotlinx.coroutines.launch

class CarListViewModel(application: Application) : AndroidViewModel(application) {
    val carRepository = CarRepository()
    val carResult: MutableLiveData<BaseResponse<GetCarByUserIdResponse>> = MutableLiveData()

    fun carsAll(id: Long) {
        carResult.value = BaseResponse.Loading() // Ensure parentheses here

        viewModelScope.launch {
            try {
                val carRequest = GetCarByUserIdRequest(id = id)

                val response = carRepository.GetCarByUser(request = carRequest)

                if (response?.body()?.isSuccess == true) {
                    carResult.value = BaseResponse.Content(
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()?.data ?: emptyList()
                    )
                } else {
                    carResult.value = BaseResponse.Error("poruka greska")
                }
            } catch (ex: Exception) {
                carResult.value = BaseResponse.Error(ex.message)
            }
        }
    }

    fun deleteCar(id: Long) {
        carResult.value = BaseResponse.Loading() // Ensure parentheses here

        viewModelScope.launch {
            try {
                val carRequest = GetCarByUserIdRequest(id = id)

                val response = carRepository.DeleteCar(request = carRequest)

                if (response?.body()?.isSuccess == true) {
                    carResult.value = BaseResponse.Content(
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()?.data ?: emptyList()
                    )

                    Log.d("CarListViewModel", "Updated car list: " + response.body()?.data.toString())
                } else {
                    carResult.value = BaseResponse.Error("poruka greska")
                }
            } catch (ex: Exception) {
                carResult.value = BaseResponse.Error(ex.message)

            }
        }
    }

    //    suspend fun deleteCar(id: Long) {
//        carResult.value = BaseResponse.Loading() // Ensure parentheses here
//
//        return try {
//            val carRequest = GetCarByUserIdRequest(id = id)
//
//            val response = carRepository.DeleteCar(request = carRequest)
//
//            if (response?.body()?.isSuccess == true) {
//                carResult.value = BaseResponse.Content(
//                    isSuccess = response.body()!!.isSuccess,
//                    message = response.body()!!.message,
//                    data = response.body()?.data ?: emptyList()
//                )
//            } else {
//                carResult.value = BaseResponse.Error("poruka greska")
//            }
//        } catch (ex: Exception) {
//            carResult.value = BaseResponse.Error(ex.message)
//
//        }
//    }
}
