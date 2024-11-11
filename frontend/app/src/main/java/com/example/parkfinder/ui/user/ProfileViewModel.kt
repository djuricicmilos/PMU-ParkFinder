package com.example.parkfinder.ui.user

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.data.DTO.requests.user.ProfileRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.user.ProfileResponse
import com.example.parkfinder.data.repository.UserRepository
import com.example.parkfinder.util.SessionManager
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
                val token = SessionManager.getToken(getApplication()) // Retrieve the token
                val response = userRepository.GetUserInfo(profileRequest = profileRequest,authHeader = "Bearer $token")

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