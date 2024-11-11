package com.example.parkfinder.ui.addNewCar

import android.app.Application;
import android.util.Log
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.data.DTO.requests.car.AddCarRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.car.CarResponse
import com.example.parkfinder.data.repository.CarRepository
import kotlinx.coroutines.launch

class AddNewCarViewModel(application: Application) : AndroidViewModel(application) {
    val carRepository = CarRepository()
    val addCarResult: MutableLiveData<BaseResponse<CarResponse>> = MutableLiveData()

    fun addCar(userId: Long, plateNumber: String, brand: String, imageUrl: String) {

        addCarResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val addCarRequest = AddCarRequest(
                    userId = userId,
                    plateNumber = plateNumber,
                    brand = brand,
                    imageUrl = imageUrl
                )

                val response = carRepository.addCar(addCarRequest = addCarRequest)

                if (response?.body()!!.isSuccess) {
                    addCarResult.value = BaseResponse.Content<CarResponse> (
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()!!.data
                    )

                    Log.d("response.body()?.isSuccess", addCarResult.value.toString())
                } else {
                    addCarResult.value = BaseResponse.Error(response.body()?.message)
                }

            } catch (ex: Exception) {
                addCarResult.value = BaseResponse.Error(ex.message)
            }
        }
    }
}