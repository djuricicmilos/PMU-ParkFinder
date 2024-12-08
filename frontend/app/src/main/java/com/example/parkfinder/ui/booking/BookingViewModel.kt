package com.example.parkfinder.ui.booking

import android.app.Application
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.parkfinder.BuildConfig
import com.example.parkfinder.data.DTO.requests.car.GetCarByUserIdRequest
import com.example.parkfinder.data.DTO.requests.googleMaps.DistanceMatrixRequest
import com.example.parkfinder.data.DTO.requests.googleMaps.GeocodingReverseRequest
import com.example.parkfinder.data.DTO.requests.parking.ParkingRequest
import com.example.parkfinder.data.DTO.requests.reservation.AddReservationRequest
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.car.CarResponse
import com.example.parkfinder.data.DTO.responses.car.GetCarByUserIdResponse
import com.example.parkfinder.data.DTO.responses.googleMaps.DistanceMatrix
import com.example.parkfinder.data.DTO.responses.googleMaps.DistanceMatrixResponse
import com.example.parkfinder.data.DTO.responses.googleMaps.DistanceMatrixResult
import com.example.parkfinder.data.DTO.responses.googleMaps.GeocodingReverseResponse
import com.example.parkfinder.data.DTO.responses.googleMaps.GeocodingReverseResult
import com.example.parkfinder.data.DTO.responses.parking.ParkingResponse
import com.example.parkfinder.data.DTO.responses.parkingPlace.ParkingPlaceResponse
import com.example.parkfinder.data.models.Reservation
import com.example.parkfinder.data.repository.CarRepository
import com.example.parkfinder.data.repository.GoogleMapsRepository
import com.example.parkfinder.data.repository.ParkingPlaceRepository
import com.example.parkfinder.data.repository.ReservationRepository
import kotlinx.coroutines.launch
import kotlin.math.min

class BookingViewModel (application: Application) : AndroidViewModel(application)
{
    val googleMapsRepository = GoogleMapsRepository()
    val parkingPlaceRepository = ParkingPlaceRepository()
    val reservationRepository = ReservationRepository()
    val carRepository = CarRepository()

    val googleMapsResult: MutableLiveData<BaseResponse<DistanceMatrix>> = MutableLiveData()
    val parkingPlaceResult: MutableLiveData<BaseResponse<ParkingPlaceResponse>> = MutableLiveData()
    val reservationResult: MutableLiveData<BaseResponse<Reservation>> = MutableLiveData()
    val carResult: MutableLiveData<BaseResponse<GetCarByUserIdResponse>> = MutableLiveData()
    val geocodingReverseResult: MutableLiveData<BaseResponse<GeocodingReverseResult>> = MutableLiveData()

    val selectedCarItem = mutableStateOf<GetCarByUserIdResponse?>(null)
    val carsList = mutableStateOf<List<GetCarByUserIdResponse>>(emptyList())
    val choosenParkingPlace = mutableStateOf<ParkingPlaceResponse?>(null)
    val distanceMatrix = mutableStateOf<DistanceMatrix?>(null)
    val placeId = mutableStateOf<String?>(null)

    fun setSelectedCar(item: GetCarByUserIdResponse?) {
        selectedCarItem.value = item
    }

    fun setPlaceId(item: String?)
    {
        placeId.value = item
    }

    fun setDistanceMatrix(item: DistanceMatrix)
    {
        distanceMatrix.value = item
    }

    fun setCarsList(list: List<GetCarByUserIdResponse>) {
        carsList.value = list
    }

    fun setChosenParkingPlace(place: ParkingPlaceResponse?) {
        choosenParkingPlace.value = place
    }

    fun getPlaceId(latlng: String)
    {
        geocodingReverseResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val geocodingReverseRequest = GeocodingReverseRequest(
                    latlng = latlng,
                    apiKey = BuildConfig.MAPS_API_KEY
                )

                val response = googleMapsRepository.getPlaceId(geocodingReverseRequest = geocodingReverseRequest)
                Log.d("AAAAAAAAAAAAAAAAAAAAAAA", response?.body().toString())
                if (response?.code() == 200) {
                    geocodingReverseResult.value = BaseResponse.Content<GeocodingReverseResult>(
                        isSuccess = true,
                        message = "Uspešno dobijen place id",
                        data = response.body()!!.results
                    )

                    setPlaceId((geocodingReverseResult.value as BaseResponse.Content<GeocodingReverseResult>).data?.get(0)?.place_id)

                    Log.d("response.body()?.isSuccess", geocodingReverseResult.value.toString())
                } else {
                    geocodingReverseResult.value = BaseResponse.Error("Nije moguce pronaci place id")
                }

            } catch (ex: Exception) {
                geocodingReverseResult.value = BaseResponse.Error(ex.message)
            }
        }
    }

    fun getDistanceBetweenPlaces(destination: String, origin: String)
    {
        googleMapsResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val distanceMatrixRequest = DistanceMatrixRequest(
                    destination = destination,
                    origin = origin,
                    unit = "metric",
                    apiKey = BuildConfig.MAPS_API_KEY
                )

                val response = googleMapsRepository.getDistanceByAddress(distanceMatrixRequest = distanceMatrixRequest)
                Log.d("AAAAAAAAAAAAAAAAAAAAAAA", response?.body().toString())
                if (response?.code() == 200) {
                    googleMapsResult.value = BaseResponse.Content<DistanceMatrix>(
                        isSuccess = true,
                        message = "Uspešno izracunata distanca",
                        data = response.body()!!.rows[0].elements
                    )

                    (googleMapsResult.value as BaseResponse.Content<DistanceMatrix>).data?.let {
                        setDistanceMatrix(
                            it.get(0))
                    }

                    Log.d("response.body()?.isSuccess", googleMapsResult.value.toString())
                } else {
                    googleMapsResult.value = BaseResponse.Error("Nije moguce izracunati distanca")
                }

            } catch (ex: Exception) {
                googleMapsResult.value = BaseResponse.Error(ex.message)
            }
        }
    }

    fun getParkingPlace(parkingPlaceId: Long)
    {
        parkingPlaceResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val response = parkingPlaceRepository.getParkingPlace(parkingPlaceId = parkingPlaceId)
                Log.d("AAAAAAAAAAAAAAAAAAAAAAA", response?.body().toString())
                if (response?.body()!!.isSuccess) {
                    parkingPlaceResult.value = BaseResponse.Content<ParkingPlaceResponse>(
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()!!.data
                    )

                    setChosenParkingPlace((parkingPlaceResult.value as BaseResponse.Content<ParkingPlaceResponse>).data?.get(0))

                    Log.d(
                        "response.body()?.isSuccess",
                        parkingPlaceResult.value.toString()
                    )
                } else {
                    parkingPlaceResult.value =
                        BaseResponse.Error(response.body()?.message)
                }

            } catch (ex: Exception) {
                parkingPlaceResult.value = BaseResponse.Error(ex.message)
            }
        }
    }

    fun doReservation(userId: Long, parkingPlaceId: Long) {

        var minutes = distanceMatrix.value?.duration?.value?.div(60)

        if(minutes == null)
        {
            minutes = 0
        }

        reservationResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val addReservationRequest = AddReservationRequest(
                    userId = userId,
                    parkingPlaceId = parkingPlaceId,
                    minutes = minutes
                )

                val response = reservationRepository.doReservation(addReservationRequest = addReservationRequest)
                Log.d("AAAAAAAAAAAAAAAAAAAAAAA", response?.body().toString())
                if (response?.body()!!.isSuccess) {
                    reservationResult.value = BaseResponse.Content<Reservation>(
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()!!.data
                    )

                    Log.d(
                        "response.body()?.isSuccess",
                        reservationResult.value.toString()
                    )
                } else {
                    reservationResult.value =
                        BaseResponse.Error(response.body()?.message)
                }

            } catch (ex: Exception) {
                reservationResult.value = BaseResponse.Error(ex.message)
            }
        }
    }

    fun getCarList(userId: Long)
    {
        carResult.value = BaseResponse.Loading()
        viewModelScope.launch {
            try {

                val carListRequest = GetCarByUserIdRequest(
                    id = userId
                )

                val response = carRepository.GetCarByUser(carListRequest)
                Log.d("AAAAAAAAAAAAAAAAAAAAAAA", response?.body().toString())
                if (response?.body()!!.isSuccess) {
                    carResult.value = BaseResponse.Content<GetCarByUserIdResponse>(
                        isSuccess = response.body()!!.isSuccess,
                        message = response.body()!!.message,
                        data = response.body()!!.data
                    )

                    (carResult.value as BaseResponse.Content<GetCarByUserIdResponse>).data?.let { setCarsList(it) }

                    Log.d(
                        "response.body()?.isSuccess",
                        carResult.value.toString()
                    )
                } else {
                    carResult.value =
                        BaseResponse.Error(response.body()?.message)
                }

            } catch (ex: Exception) {
                carResult.value = BaseResponse.Error(ex.message)
            }
        }
    }
}