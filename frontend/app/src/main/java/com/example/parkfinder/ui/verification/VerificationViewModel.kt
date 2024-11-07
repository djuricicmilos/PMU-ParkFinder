package com.example.parkfinder.ui.verification

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.data.DTO.requests.auth.RegisterRequest
import com.example.parkfinder.data.DTO.requests.auth.VerifyRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.auth.LoginResponse
import com.example.parkfinder.data.repository.AuthRepository
import kotlinx.coroutines.launch

class VerificationViewModel(application: Application) : AndroidViewModel(application) {
    val authRepository = AuthRepository()
    val verifyResult: MutableLiveData<BaseResponse<LoginResponse>> = MutableLiveData()

    fun verify(email: String, code: String) {

        verifyResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val verifyRequest = VerifyRequest(
                    email = email,
                    verificationCode = code
                )

                val response = authRepository.verify(verifyRequest = verifyRequest)

                if (response?.body()!!.isSuccess) {
                    verifyResult.value = BaseResponse.Content<LoginResponse> (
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