package com.example.parkfinder.util

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.parkfinder.data.models.ParkingPlace
import com.example.parkfinder.util.Constants.Companion.NOTIFICATION_URL
import com.google.gson.Gson
import com.microsoft.signalr.HubConnection
import com.microsoft.signalr.HubConnectionBuilder
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class HubViewModel : ViewModel() {
    private lateinit var _hubConnection: HubConnection
    val hubConnection: HubConnection
        get() = _hubConnection

    fun initializeHubConnection(context: Context, token: String) {
        _hubConnection = HubConnectionBuilder.create(NOTIFICATION_URL)
            .withHeader("Authorization", "Bearer $token")
            .build()

        // Startovanje konekcije
        _hubConnection.start()
    }

    fun onUpdateParkingPlace(callback: (ParkingPlace) -> Unit)
    {
//        val gson = Gson() // Koristite instancu Gson
//        _hubConnection.on("updateParkingPlace", { jsonMessage: String ->
//            try {
//                val parkingPlace = gson.fromJson(jsonMessage, ParkingPlace::class.java)
//                Log.d("SignalR", "Primljen parking mesto: $parkingPlace")
//                // Ovde možete raditi s parkingPlace objektom
//            } catch (e: Exception) {
//                Log.e("SignalR", "Greška pri parsiranju: ${e.message}")
//            }
//        }, String::class.java)

        hubConnection.on("updateParkingPlace", { updatedPlace ->
            callback(updatedPlace)
        }, ParkingPlace::class.java)
    }

    fun onUpdateStatusParkingPlace(callback: (ParkingPlace) -> Unit)
    {
        hubConnection.on("updateStatusParkingPlace", { updatedPlace ->
            callback(updatedPlace)
        }, ParkingPlace::class.java)
    }

    fun onUpdateParkingSearch(callback: (ParkingPlace) -> Unit)
    {
        hubConnection.on("updateParkingSearch", { updatedPlace ->
            callback(updatedPlace)
        }, ParkingPlace::class.java)
    }

    override fun onCleared() {
        super.onCleared()
        if (::_hubConnection.isInitialized) {
            _hubConnection.stop()
        }
    }
}
