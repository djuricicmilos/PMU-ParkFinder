package com.example.parkfinder.ui.parkingSearch

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.BuildConfig
import com.example.parkfinder.data.DTO.requests.auth.RegisterRequest
import com.example.parkfinder.data.DTO.requests.googleMaps.GeocodingRequest
import com.example.parkfinder.data.DTO.requests.parking.ParkingRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.auth.RegisterResponse
import com.example.parkfinder.data.DTO.responses.googleMaps.GeocodingResponse
import com.example.parkfinder.data.DTO.responses.googleMaps.GeocodingResult
import com.example.parkfinder.data.DTO.responses.googleMaps.Location
import com.example.parkfinder.data.DTO.responses.parking.ParkingResponse
import com.example.parkfinder.data.api.GoogleMapsApi
import com.example.parkfinder.data.repository.AuthRepository
import com.example.parkfinder.data.repository.GoogleMapsRepository
import com.example.parkfinder.data.repository.ParkingRepository
import kotlinx.coroutines.launch

class ParkingSearchViewModel(application: Application) : AndroidViewModel(application) {
    val parkingRepository = ParkingRepository()
    val googleMapsRepository = GoogleMapsRepository()

    val getParkingResult: MutableLiveData<BaseResponse<ParkingResponse>> = MutableLiveData()
    val geocodingResult: MutableLiveData<BaseResponse<GeocodingResult>> = MutableLiveData()

    fun search(address: String)
    {
        geocodingResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val GeocodingRequest = GeocodingRequest(
                    address = address,
                    apiKey = BuildConfig.MAPS_API_KEY
                )

                val response = googleMapsRepository.getLocationByAddress(geocodingRequest = GeocodingRequest)
                Log.d("AAAAAAAAAAAAAAAAAAAAAAA", response?.body().toString())
                if (response?.code() == 200) {
                    geocodingResult.value = BaseResponse.Content<GeocodingResult>(
                        isSuccess = true,
                        message = "Uspešno pronađena adresa",
                        data = response.body()!!.results
                    )

                    Log.d("response.body()?.isSuccess", getParkingResult.value.toString())
                } else {
                    getParkingResult.value = BaseResponse.Error("Lokacija nije nadjena")
                }

            } catch (ex: Exception) {
                getParkingResult.value = BaseResponse.Error(ex.message)
            }
        }
    }

    fun getParking() {

        getParkingResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val parkingRequest = ParkingRequest(
                    id = 1
                )

                val response = parkingRepository.getParking(parkingRequest = parkingRequest)
                Log.d("AAAAAAAAAAAAAAAAAAAAAAA", response?.body().toString())
                if (response?.body()!!.isSuccess) {
                    getParkingResult.value = BaseResponse.Content<ParkingResponse> (
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()!!.data
                    )

                    Log.d("response.body()?.isSuccess", getParkingResult.value.toString())
                } else {
                    getParkingResult.value = BaseResponse.Error(response.body()?.message)
                }

            } catch (ex: Exception) {
                getParkingResult.value = BaseResponse.Error(ex.message)
            }
        }
    }
}