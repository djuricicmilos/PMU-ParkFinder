package com.example.parkfinder.ui.profile

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.data.DTO.requests.auth.LoginRequest
import com.example.parkfinder.data.DTO.requests.profile.ProfileRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.auth.LoginResponse
import com.example.parkfinder.data.DTO.responses.profile.ProfileResponse
import com.example.parkfinder.data.repository.AuthRepository
import com.example.parkfinder.data.repository.UserRepository
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    val userRepository = UserRepository()
    val profileResult: MutableLiveData<BaseResponse<ProfileResponse>> = MutableLiveData()

    fun profile(id: Long) {

        profileResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val profileRequest = ProfileRequest(
                    id = id,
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