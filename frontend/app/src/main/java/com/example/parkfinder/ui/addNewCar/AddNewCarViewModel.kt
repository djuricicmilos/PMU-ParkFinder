package com.example.parkfinder.ui.addNewCar

import android.app.Application;
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.data.DTO.requests.car.AddCarRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.car.CarResponse
import com.example.parkfinder.data.DTO.responses.user.UpdateProfileResponse
import com.example.parkfinder.data.repository.CarRepository
import com.example.parkfinder.data.repository.ImageRepository
import kotlinx.coroutines.launch

class AddNewCarViewModel(application: Application) : AndroidViewModel(application) {
    val carRepository = CarRepository()
    val addCarResult: MutableLiveData<BaseResponse<CarResponse>> = MutableLiveData()
    val updateResult: MutableLiveData<BaseResponse<UpdateProfileResponse>> = MutableLiveData()
    val imageRepository = ImageRepository();
    val navigationTrigger = MutableLiveData<Boolean>()
    var carAdded = false
    var imageUpdated = false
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
                    carAdded = true
                    checkIfAllDone()
                    Log.d("response.body()?.isSuccess", addCarResult.value.toString())
                } else {
                    addCarResult.value = BaseResponse.Error(response.body()?.message)
                }

            } catch (ex: Exception) {
                addCarResult.value = BaseResponse.Error(ex.message)
            }
        }
    }
    fun updateImage(id: Long, fileUri: Uri?, context: Context) {
        updateResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {
                val response = imageRepository.UpdateCarImage(id, fileUri, context)
                if (response?.body()?.isSuccess == true) {
                    imageUpdated = true
                    checkIfAllDone()
                }
            } catch (e: Exception) {
                Log.e("UpdateProfile------------", "Image update failed", e)
            }
        }
    }
    private fun checkIfAllDone() {
        if (this.carAdded && this.imageUpdated) {
            navigationTrigger.postValue(true)
        }
    }
}