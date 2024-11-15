package com.example.parkfinder.ui.parkingSearch

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationSearching
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.Gray100
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.ui.theme.White100
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState


class ParkingSearchActivity : ComponentActivity(){

    private val viewModel by viewModels<ParkingSearchViewModel>()
    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.getParkingResult.observe(this) {
            when (it) {
                is BaseResponse.Loading -> {
                    showLoading()
                }

                is BaseResponse.Content -> {
                    stopLoading()

                    if(it.data != null)
                    {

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

        viewModel.geocodingResult.observe(this) {
            when (it) {
                is BaseResponse.Loading -> {
                    showLoading()
                }

                is BaseResponse.Content -> {
                    stopLoading()

                    if(it.data != null)
                    {
                        getNearestParkings(it.data.get(0).geometry.location.lat, it.data.get(0).geometry.location.lng)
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
                Init(onSearch = { text -> onSearch(text) }, locate = { callback ->
                    locateUser(
                        callback
                    )
                } )

            }
        }
    }

    @Composable
    fun locateUser(setLocation: (Pair<Double, Double>) -> Unit) {
        var locationText by remember { mutableStateOf("No location obtained :(") }
        var showPermissionResultText by remember { mutableStateOf(false) }
        var permissionResultText by remember { mutableStateOf("Permission Granted...") }

        RequestLocationPermission(
            onPermissionGranted = {
                // Callback when permission is granted
                showPermissionResultText = true
                permissionResultText = "Permission Granted..."
                // Attempt to get the last known user location
                getCurrentLocation(
                    onGetCurrentLocationSuccess = { location ->
                        locationText =
                            "Location using CURRENT-LOCATION: LATITUDE: ${location.first}, LONGITUDE: ${location.second}"
                        getNearestParkings(location.first, location.second)
                        setLocation(location)
                    },
                    onGetCurrentLocationFailed = {
                        showPermissionResultText = true
                        locationText =
                            it.localizedMessage
                                ?: "Error Getting Current Location"
                    }
                )
            },
            onPermissionDenied = {
                // Callback when permission is denied
                showPermissionResultText = true
                permissionResultText = "Permission Denied :("
            },
            onPermissionsRevoked = {
                // Callback when permission is revoked
                showPermissionResultText = true
                permissionResultText = "Permission Revoked :("
            }
        )
    }

    fun getParking()
    {
        viewModel.getParking()
    }

    fun getNearestParkings(lat: Double, lng: Double)
    {
        Log.d("USPESNOOOOOOOOOOOOOOOOOOOOOOOOOOOOO", lat.toString())
        Log.d("USPESNOOOOOOOOOOOOOOOOOOOOOOOOOOOOO", lng.toString())
        viewModel.getNearestParkings(lat, lng)
    }

    fun onSearch(address: String)
    {
        this.viewModel.search(address)
    }

    fun showLoading() {
        //vidljivost progress bar-a = View.VISIBLE
    }

    fun stopLoading() {
        //vidljivost progress bar-a = View.GONE
    }

    fun processError(msg: String?) {
        showToast("Error:" + msg)
    }

    fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        Log.d("ERROR: ", msg)
    }

    /**
     * Composable function to request location permissions and handle different scenarios.
     *
     * @param onPermissionGranted Callback to be executed when all requested permissions are granted.
     * @param onPermissionDenied Callback to be executed when any requested permission is denied.
     * @param onPermissionsRevoked Callback to be executed when previously granted permissions are revoked.
     */
    @OptIn(ExperimentalPermissionsApi::class)
    @Composable
    fun RequestLocationPermission(
        onPermissionGranted: () -> Unit,
        onPermissionDenied: () -> Unit,
        onPermissionsRevoked: () -> Unit
    ) {
        // Initialize the state for managing multiple location permissions.
//It takes a list of permissions as input and a lambda function as a callback.
        val permissionState = rememberMultiplePermissionsState(
            listOf(
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION,
            )
        ){ permissionsMap ->
            val arePermissionsGranted = permissionsMap.values.reduce { acc, next ->
                acc && next
            }

            if (arePermissionsGranted) { onPermissionGranted.invoke() } else { onPermissionDenied.invoke() }
        }

        // Use LaunchedEffect to handle permissions logic when the composition is launched.
        LaunchedEffect(key1 = permissionState) {
            // Check if all previously granted permissions are revoked.
            val allPermissionsRevoked =
                permissionState.permissions.size == permissionState.revokedPermissions.size

            // Filter permissions that need to be requested.
            val permissionsToRequest = permissionState.permissions.filter {
                !it.status.isGranted
            }

            // If there are permissions to request, launch the permission request.
            if (permissionsToRequest.isNotEmpty()) permissionState.launchMultiplePermissionRequest()

            // Execute callbacks based on permission status.
            if (allPermissionsRevoked) {
                onPermissionsRevoked()
            } else {
                if (permissionState.allPermissionsGranted) {
                    onPermissionGranted()
                } else {
                    onPermissionDenied()
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun getCurrentLocation(
        onGetCurrentLocationSuccess: (Pair<Double, Double>) -> Unit,
        onGetCurrentLocationFailed: (Exception) -> Unit,
        priority: Boolean = true
    ) {
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this)

        // Determine the accuracy priority based on the 'priority' parameter
        val accuracy = if (priority) Priority.PRIORITY_HIGH_ACCURACY
        else Priority.PRIORITY_BALANCED_POWER_ACCURACY

        // Check if location permissions are granted
        if (areLocationPermissionsGranted()) {
            // Retrieve the current location asynchronously
            fusedLocationProviderClient.getCurrentLocation(
                accuracy, CancellationTokenSource().token,
            ).addOnSuccessListener { location ->
                location?.let {
                    // If location is not null, invoke the success callback with latitude and longitude
                    onGetCurrentLocationSuccess(Pair(it.latitude, it.longitude))
                }
            }.addOnFailureListener { exception ->
                // If an error occurs, invoke the failure callback with the exception
                onGetCurrentLocationFailed(exception)
            }
        }
    }

    private fun areLocationPermissionsGranted(): Boolean {
        return (ActivityCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(
                    this, Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED)
    }
}

@Composable
private fun Init(onSearch: (String) -> Unit, locate: @Composable ((Pair<Double, Double>) -> Unit) -> Unit)
{
    var shouldLocate by remember { mutableStateOf(false) }
    var currentLocation by remember { mutableStateOf<Pair<Double, Double>?>(null) }

    if (shouldLocate) {
        locate { newLocation -> currentLocation = newLocation }
        shouldLocate = false // Resetujemo stanje nakon poziva
    }

    LoadMap(currentLocation)
    Header( onSearch = onSearch, locate = { shouldLocate = true })
}

@Composable
private fun LoadMap(currentLocation: Pair<Double, Double>?)
{
    val initialPosition = LatLng(44.0127932, 20.9114225)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(initialPosition, 10f)
    }
    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState
    ) {
        currentLocation?.let { location ->
            val position = LatLng(location.first, location.second)
            val markerState = rememberMarkerState(position = position)

            Marker(
                state = markerState,
                title = "New Location",
                snippet = "LAT: ${location.first}, LNG: ${location.second}"
            )
        }
    }
}

@Composable
fun SearchBar(onSearch: (String) -> Unit) {
    var searchQuery by remember { mutableStateOf("") }

    Box {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    color = White100,
                    shape = RoundedCornerShape(8.dp)
                )
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
            },
            placeholder = { Text("Unesite adresu...") },
            trailingIcon = {
                IconButton(
                    onClick = {
                        if(!searchQuery.isNullOrEmpty()) {
                            onSearch(searchQuery)
                        }
                    }
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(8.dp)
        )
    }
}

@Composable
fun Header(onSearch: (String) -> Unit, locate: () -> Unit) {
    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 15.dp)
    )
    {
        SearchBar(onSearch = onSearch )

        Button(
            onClick = { locate() },
            colors = ButtonColors(
                containerColor = Accent100,
                contentColor = White100,
                disabledContentColor = Dark100,
                disabledContainerColor = Gray100
            ),
            modifier = Modifier
                .width(57.dp)
                .height(57.dp),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            Icon(Icons.Default.LocationSearching, contentDescription = "Locator", modifier = Modifier
                .width(35.dp)
                .height(35.dp))
        }
    }

}

@Composable
fun Footer() {

}


@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ParkFinderTheme {
        Init(onSearch = { }, locate = { })
    }
}
