package com.example.parkfinder.ui.updateCar

import android.app.Application
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.data.DTO.requests.car.AddCarRequest
import com.example.parkfinder.data.DTO.requests.car.GetCarByUserIdRequest
import com.example.parkfinder.data.DTO.requests.car.UpdateCarRequest
import com.example.parkfinder.data.DTO.requests.user.ProfileRequest
import com.example.parkfinder.data.DTO.requests.user.UpdateProfileRequest
import com.example.parkfinder.data.DTO.requests.user.VerifyPasswordRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.car.GetCarByUserIdResponse
import com.example.parkfinder.data.DTO.responses.image.ImageResponse
import com.example.parkfinder.data.DTO.responses.user.ProfileResponse
import com.example.parkfinder.data.DTO.responses.user.UpdateProfileResponse
import com.example.parkfinder.data.DTO.responses.user.VerifyPasswordRespone
import com.example.parkfinder.data.repository.CarRepository
import com.example.parkfinder.data.repository.ImageRepository
import com.example.parkfinder.data.repository.UserRepository
import kotlinx.coroutines.launch

class UpdateCarViewModel(application: Application) : AndroidViewModel(application)  {

    val carRepository = CarRepository()
    val carResult: MutableLiveData<BaseResponse<GetCarByUserIdResponse>> = MutableLiveData()
    val updateResult: MutableLiveData<BaseResponse<GetCarByUserIdResponse>> = MutableLiveData()

    fun getCar(id: Long) {

        carResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val getCarByUserIdRequest = GetCarByUserIdRequest(
                    id = id,
                )

                val response = carRepository.GetCar(getCarByUserIdRequest)

                if (response?.body()!!.isSuccess) {
                    carResult.value = BaseResponse.Content<GetCarByUserIdResponse> (
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()!!.data
                    )

                    Log.d("response.body()?.isSuccess", carResult.value.toString())
                } else {
                    carResult.value = BaseResponse.Error(response.body()?.message)
                }

            } catch (ex: Exception) {
                carResult.value = BaseResponse.Error(ex.message)
            }
        }
    }

    fun updateCar(id: Long, plateNumber: String, brand: String, imageUrl: String, context: Context) {

        updateResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val updateRequest = AddCarRequest(
                    userId = id,
                    plateNumber = plateNumber,
                    brand = brand,
                    imageUrl = imageUrl,
                )

                Log.d("UPDATE ZAHTEV", updateRequest.toString())

                val response = carRepository.updateCar(updateRequest)

                Log.d("POSLE UPDATE ZAHTEVA", response.toString())

                if (response?.body()!!.isSuccess) {
                    updateResult.value = BaseResponse.Content<GetCarByUserIdResponse> (
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()!!.data
                    )

                    Log.d("response.body()?.isSuccess", updateResult.value.toString())
                } else {
                    updateResult.value = BaseResponse.Error(response.body()?.message)

                    Log.d("FALSE?", response.body()?.message!!)
                }

            } catch (ex: Exception) {
                updateResult.value = BaseResponse.Error(ex.message)
                Log.d("AVAVAV", ex.stackTraceToString())
            }
        }
    }

    fun updateCarWithImage(id: Long, plateNumber: String, brand: String, imageUrl: Uri, context: Context) {

        updateResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val updateRequest = UpdateCarRequest(
                    userId = id,
                    plateNumber = plateNumber,
                    brand = brand,
                    imageUrl = imageUrl,
                )

                Log.d("UPDATE IMAGE ZAHTEV", updateRequest.toString())

                val response = carRepository.updateCarWithImage(updateRequest, context)

                Log.d("POSLE UPDATE IMAGE ZAHTEVA", response.toString())

                if (response?.body()!!.isSuccess) {
                    updateResult.value = BaseResponse.Content<GetCarByUserIdResponse> (
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()!!.data
                    )

                    Log.d("response.body()?.isSuccess", updateResult.value.toString())
                } else {
                    updateResult.value = BaseResponse.Error(response.body()?.message)
                }

            } catch (ex: Exception) {
                updateResult.value = BaseResponse.Error(ex.message)
            }
        }
    }
}