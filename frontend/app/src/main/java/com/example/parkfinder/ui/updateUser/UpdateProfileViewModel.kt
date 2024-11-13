package com.example.parkfinder.ui.updateUser

import android.app.Application
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.data.DTO.requests.user.UpdateProfileRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.image.ImageResponse
import com.example.parkfinder.data.DTO.responses.user.UpdateProfileResponse
import com.example.parkfinder.data.repository.ImageRepository
import com.example.parkfinder.data.repository.UserRepository
import com.example.parkfinder.util.SessionManager
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody

class UpdateProfileViewModel (application: Application) : AndroidViewModel(application) {

    val userRepository = UserRepository()
    val updateResult: MutableLiveData<BaseResponse<UpdateProfileResponse>> = MutableLiveData()
    val imageRepository = ImageRepository();
    val imageResult: MutableLiveData<BaseResponse<ImageResponse>> = MutableLiveData()


    fun updateImage(id: Long, fileUri: Uri?, context: Context) {
        updateResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {
                val response = imageRepository.UpdateImage(id, fileUri, context)
            } catch (e: Exception) {
                Log.e("UpdateProfile------------", "Image update failed", e)
            }
        }
    }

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

    fun UpdateUserPassword(id: Long,name: String,lastName: String,password: String, phoneNumber:String) {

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