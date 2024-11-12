package com.example.parkfinder.ui.parkingSearch

import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NO_HISTORY
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.parkfinder.MainActivity
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.auth.RegisterResponse
import com.example.parkfinder.ui.registration.RegistrationViewModel
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.ui.verification.VerificationActivity
import com.example.parkfinder.util.SessionManager
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState


class ParkingSearchActivity : ComponentActivity(){

    private val viewModel by viewModels<ParkingSearchViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        var lat: Double = 1.35
        var long: Double = 103.87

        val token = SessionManager.getToken(this)

        /*
        if (!token.isNullOrBlank()) {
            navigateToHome()
        }
        */
        getParking();

        viewModel.getParkingResult.observe(this) {
            when (it) {
                is BaseResponse.Loading -> {
                    showLoading()
                }

                is BaseResponse.Content -> {
                    stopLoading()

                    if(it.data != null)
                    {
                        lat = it.data.get(0).latitude
                        long = it.data.get(0).longitude
                    }
                }

                is BaseResponse.Error -> {
                    processError(it.message)
                }
                else -> {
                    stopLoading()
                }
            }
        }

        setContent{
            ParkFinderTheme {
                LoadMap(lat, long)
            }
        }
    }

    fun getParking()
    {
        viewModel.getParking()

    }

    private fun navigateToHome() {
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
        startActivity(intent)
    }

    fun showLoading() {
        //vidljivost progress bar-a = View.VISIBLE
    }

    fun stopLoading() {
        //vidljivost progress bar-a = View.GONE
    }

    fun processRegister(data: RegisterResponse?) {
        // navigate to verify
        Log.d("CCCCCCCCCCCCCCCC", data?.email.toString())
        val intent: Intent = Intent(this, VerificationActivity::class.java)
        intent.putExtra("userEmail", data?.email) // Prosleđuješ email kao dodatni podatak
        startActivity(intent)
    }

    fun processError(msg: String?) {
        showToast("Error:" + msg)
    }

    fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        Log.d("ERROR: ", msg)
    }
}

@Composable
private fun LoadMap(lat: Double, long: Double)
{
    val singapore = LatLng(lat, long)
    val singaporeMarkerState = rememberMarkerState(position = singapore)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(singapore, 10f)
    }
    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState
    ) {
        Marker(
            state = singaporeMarkerState,
            title = "Singapore",
            snippet = "Marker in Singapore"
        )
    }
}