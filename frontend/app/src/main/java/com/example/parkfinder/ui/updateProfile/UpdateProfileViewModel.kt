package com.example.parkfinder.ui.updateProfile

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.data.DTO.requests.profile.ProfileRequest
import com.example.parkfinder.data.DTO.requests.profile.UpdateProfileRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.profile.ProfileResponse
import com.example.parkfinder.data.DTO.responses.profile.UpdateProfileResponse
import com.example.parkfinder.data.repository.UserRepository
import kotlinx.coroutines.launch

class UpdateProfileViewModel (application: Application) : AndroidViewModel(application) {

    val userRepository = UserRepository()
    val updateResult: MutableLiveData<BaseResponse<UpdateProfileResponse>> = MutableLiveData()

    fun updateProfile(id: Long,name: String,lastName: String,password: String, phoneNumber:String) {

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

                val response = userRepository.UpdateUserInfo(updateProfileRequest = updateProfileRequest)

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


}