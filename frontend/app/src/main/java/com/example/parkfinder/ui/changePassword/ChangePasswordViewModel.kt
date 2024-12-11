package com.example.parkfinder.ui.changePassword

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.data.DTO.requests.user.UpdateProfileRequest
import com.example.parkfinder.data.DTO.requests.user.VerifyPasswordRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.user.UpdateProfileResponse
import com.example.parkfinder.data.DTO.responses.user.VerifyPasswordRespone
import com.example.parkfinder.data.repository.UserRepository
import kotlinx.coroutines.launch

class ChangePasswordViewModel(application: Application) : AndroidViewModel(application) {

    val userRepository = UserRepository()
    val updateResult: MutableLiveData<BaseResponse<UpdateProfileResponse>> = MutableLiveData()
    val verifyResult: MutableLiveData<BaseResponse<VerifyPasswordRespone>> = MutableLiveData()

    fun UpdateUserPassword(id: Long, name: String, lastName: String, password: String, phoneNumber:String) {

        updateResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val updateProfileRequest = UpdateProfileRequest(
                    id = id,
                    name = name,
                    lastName = lastName,
                    password = password,
                    phoneNumber = phoneNumber
                )

                val response = userRepository.UpdateUserPassword(updateProfileRequest = updateProfileRequest)
                Log.d("Lozinka",password)
                if (response?.body()!!.isSuccess) {
                    updateResult.value = BaseResponse.Content<UpdateProfileResponse> (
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

    fun verifyPassword(id:Long, password: String){

        verifyResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val verifyPasswordRequest = VerifyPasswordRequest(
                    id = id,
                    password = password
                )

                val response = userRepository.VerifyPassword(verifyPasswordRequest = verifyPasswordRequest)

                if (response?.body()!!.isSuccess) {
                    verifyResult.value = BaseResponse.Content<VerifyPasswordRespone> (
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()!!.data
                    )

                    Log.d("response.body()?.isSuccess", verifyResult.value.toString())
                } else {
                    verifyResult.value = BaseResponse.Error(response.body()?.message)
                }

            } catch (ex: Exception) {
                verifyResult.value = BaseResponse.Error(ex.message)
            }
        }
    }
}