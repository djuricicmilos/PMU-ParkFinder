package com.example.parkfinder.ui.updateUser

import android.app.Application
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.data.DTO.requests.user.ProfileRequest
import com.example.parkfinder.data.DTO.requests.user.UpdateProfileRequest
import com.example.parkfinder.data.DTO.requests.user.VerifyPasswordRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.image.ImageResponse
import com.example.parkfinder.data.DTO.responses.user.ProfileResponse
import com.example.parkfinder.data.DTO.responses.user.UpdateProfileResponse
import com.example.parkfinder.data.DTO.responses.user.VerifyPasswordRespone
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
    val verifyResult: MutableLiveData<BaseResponse<VerifyPasswordRespone>> = MutableLiveData()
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

    fun updateProfile(id: Long, name: String, lastName: String, password: String, phoneNumber:String) {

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

    /* Prebaceno u drugi view model -> ChangePasswordViewModel */
//    fun UpdateUserPassword(id: Long, name: String, lastName: String, password: String, phoneNumber:String) {
//
//        updateResult.value = BaseResponse.Loading()
//        viewModelScope.launch {
//            try {
//
//                val updateProfileRequest = UpdateProfileRequest(
//                    id = id,
//                    name = name,
//                    lastName = lastName,
//                    password = password,
//                    phoneNumber = phoneNumber
//                )
//
//                val response = userRepository.UpdateUserPassword(updateProfileRequest = updateProfileRequest)
//                Log.d("Lozinka",password)
//                if (response?.body()!!.isSuccess) {
//                    updateResult.value = BaseResponse.Content<UpdateProfileResponse> (
//                        isSuccess = response.body()!!.isSuccess,
//                        message = response.body()!!.message,
//                        data = response.body()!!.data
//                    )
//
//                    Log.d("response.body()?.isSuccess", updateResult.value.toString())
//                } else {
//                    updateResult.value = BaseResponse.Error(response.body()?.message)
//                }
//
//            } catch (ex: Exception) {
//                updateResult.value = BaseResponse.Error(ex.message)
//            }
//        }
//    }

//    fun verifyPassword(id:Long, password: String){
//
//        verifyResult.value = BaseResponse.Loading()
//        viewModelScope.launch {
//            try {
//
//                val verifyPasswordRequest = VerifyPasswordRequest(
//                    id = id,
//                    password = password
//                )
//
//                val response = userRepository.VerifyPassword(verifyPasswordRequest = verifyPasswordRequest)
//
//                if (response?.body()!!.isSuccess) {
//                    verifyResult.value = BaseResponse.Content<VerifyPasswordRespone> (
//                        isSuccess = response.body()!!.isSuccess,
//                        message = response.body()!!.message,
//                        data = response.body()!!.data
//                    )
//
//                    Log.d("response.body()?.isSuccess", verifyResult.value.toString())
//                } else {
//                    verifyResult.value = BaseResponse.Error(response.body()?.message)
//                }
//
//            } catch (ex: Exception) {
//                verifyResult.value = BaseResponse.Error(ex.message)
//            }
//        }
//    }
}