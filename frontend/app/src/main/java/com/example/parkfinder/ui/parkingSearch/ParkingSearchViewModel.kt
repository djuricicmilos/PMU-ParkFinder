package com.example.parkfinder.ui.parkingSearch

import android.app.Application
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.BuildConfig
import com.example.parkfinder.data.DTO.requests.auth.RegisterRequest
import com.example.parkfinder.data.DTO.requests.googleMaps.GeocodingRequest
import com.example.parkfinder.data.DTO.requests.googleMaps.PredictionsRequest
import com.example.parkfinder.data.DTO.requests.parking.NearestParkingsRequest
import com.example.parkfinder.data.DTO.requests.parking.ParkingRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.auth.RegisterResponse
import com.example.parkfinder.data.DTO.responses.googleMaps.GeocodingResponse
import com.example.parkfinder.data.DTO.responses.googleMaps.GeocodingResult
import com.example.parkfinder.data.DTO.responses.googleMaps.Location
import com.example.parkfinder.data.DTO.responses.googleMaps.Prediction
import com.example.parkfinder.data.DTO.responses.googleMaps.PredictionsResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingResponse
import com.example.parkfinder.data.api.GoogleMapsApi
import com.example.parkfinder.data.repository.AuthRepository
import com.example.parkfinder.data.repository.GoogleMapsRepository
import com.example.parkfinder.data.repository.ParkingRepository
import kotlinx.coroutines.launch
import kotlin.math.ln

class ParkingSearchViewModel(application: Application) : AndroidViewModel(application) {
    val parkingRepository = ParkingRepository()
    val googleMapsRepository = GoogleMapsRepository()

    val geocodingResult: MutableLiveData<BaseResponse<GeocodingResult>> = MutableLiveData()
    val getNearestParkingsResult: MutableLiveData<BaseResponse<ParkingResponse>> = MutableLiveData()
    val predictionsResult: MutableLiveData<BaseResponse<Prediction>> = MutableLiveData()

    var currentLocation:  MutableLiveData<Pair<Double, Double>?> = MutableLiveData(null)
    var showDialog:  MutableLiveData<Boolean> = MutableLiveData(false)

    fun setCurrentLocation(value: Pair<Double, Double>) {
        currentLocation.value = value
    }

    fun setShowDialog(item: Boolean)
    {
        showDialog.value = item
    }

    fun getCurrentLocation(): Pair<Double, Double>? {
        return currentLocation.value
    }

    fun getShowDialog(): Boolean? {
        return showDialog.value
    }

    fun searchWithPredictions(address: String)
    {
        predictionsResult.value = BaseResponse.Loading()
        Log.d("VIEW MODEL", address)
        viewModelScope.launch {
            try {

                val PredictionsRequest = PredictionsRequest(
                    input = address,
                    apiKey = BuildConfig.MAPS_API_KEY
                )

                val response = googleMapsRepository.getPredictions(predictionsRequest = PredictionsRequest)
                Log.d("AAAAAAAAAAAAAAAAAAAAAAA", response?.body().toString())
                if (response?.code() == 200) {
                    predictionsResult.value = BaseResponse.Content<Prediction>(
                        isSuccess = true,
                        message = "Uspešno pronađena adresa",
                        data = response.body()!!.predictions
                    )

                    Log.d("response.body()?.isSuccess", predictionsResult.value.toString())
                } else {
                    predictionsResult.value = BaseResponse.Error("Trazena adresa ne postoji")
                }

            } catch (ex: Exception) {
                predictionsResult.value = BaseResponse.Error(ex.message)
            }
        }
    }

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

                    Log.d("response.body()?.isSuccess", geocodingResult.value.toString())
                } else {
                    geocodingResult.value = BaseResponse.Error("Lokacija nije nadjena")
                }

            } catch (ex: Exception) {
                geocodingResult.value = BaseResponse.Error(ex.message)
            }
        }
    }

    fun getNearestParkings(lat: Double, lng: Double) {

        getNearestParkingsResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val nearestParkingRequest = NearestParkingsRequest(
                    lat = lat,
                    lng = lng
                )

                val response = parkingRepository.getNearestParkings(nearestParkingRequest = nearestParkingRequest)
                Log.d("AAAAAAAAAAAAAAAAAAAAAAA", response?.body().toString())
                if (response?.body()!!.isSuccess) {
                    getNearestParkingsResult.value = BaseResponse.Content<ParkingResponse> (
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()!!.data
                    )

                    if(response.body()!!.data!!.isEmpty())
                    {
                        showDialog.value = true
                    }
                    else
                    {
                        showDialog.value = false
                    }

                    Log.d("response.body()?.isSuccess", getNearestParkingsResult.value.toString())
                } else {
                    getNearestParkingsResult.value = BaseResponse.Error(response.body()?.message)
                }

            } catch (ex: Exception) {
                getNearestParkingsResult.value = BaseResponse.Error(ex.message)
            }
        }
    }
}