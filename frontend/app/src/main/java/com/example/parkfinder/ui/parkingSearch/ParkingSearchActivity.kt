package com.example.parkfinder.ui.parkingSearch

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.LocationSearching
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.parkfinder.NavTarget
import com.example.parkfinder.R
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.googleMaps.GeocodingResult
import com.example.parkfinder.data.DTO.responses.googleMaps.Prediction
import com.example.parkfinder.data.DTO.responses.parking.ParkingResponse
import com.example.parkfinder.data.DTO.responses.reservation.ReservationDTO
import com.example.parkfinder.data.models.ParkingPlace
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.Error100
import com.example.parkfinder.ui.theme.Gray100
import com.example.parkfinder.ui.theme.Gray30
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.ui.theme.Success100
import com.example.parkfinder.ui.theme.Warning100
import com.example.parkfinder.ui.theme.White100
import com.example.parkfinder.util.Availability
import com.example.parkfinder.util.HubViewModel
import com.example.parkfinder.util.SessionManager
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
@Composable
fun ParkingSearchActivity(
    navigator: NavHostController,
    geocodingResult: MutableLiveData<BaseResponse<GeocodingResult>>,
    getNearestParkingsResult: MutableLiveData<BaseResponse<ParkingResponse>>,
    predictionsResult: MutableLiveData<BaseResponse<Prediction>>,
    setLocation: (Pair<Double, Double>) -> Unit,
    getNearestParkings: (Double, Double) -> Unit,
    onSearch: (String) -> Unit,
    currentLocation: MutableLiveData<Pair<Double, Double>?>,
    showDialog: MutableLiveData<Boolean>,
    setShowDialog: (Boolean) -> Unit,
    onSearchWithPredictions: (String) -> Unit,
    hubViewModel: HubViewModel,
    parkingPlace: MutableState<ParkingPlace?>
) {
    val context = LocalContext.current

    val geocodingState by geocodingResult.observeAsState(initial = null)
    val nearestParkingsState by getNearestParkingsResult.observeAsState(initial = null)
    val currentLocationState by currentLocation.observeAsState(initial = null)
    val showDialogState by showDialog.observeAsState(initial = false)
    val predictionState by predictionsResult.observeAsState(initial = null)

    var nearestParkingsList by remember { mutableStateOf<List<ParkingResponse>>(emptyList()) }
    var predictionsList by remember { mutableStateOf<List<Prediction>>(emptyList()) }

    val lifecycleOwner = LocalLifecycleOwner.current
    var shouldLocate by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (isLocationEnabled(context)) {
                    setShowDialog(false) // sakrij dialog
                    shouldLocate = true
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (shouldLocate) {
        locateUser(
            shouldGetNearest = false,
            setLocation = setLocation,
            getNearestParkings = getNearestParkings,
            context = context
        )
        shouldLocate = false
    }

    Log.d("SEARCHHHHHHHHHHHH", "121313")

    LaunchedEffect(predictionState) {
        when (val state = predictionState) {
            is BaseResponse.Loading -> {
                showLoading()
            }

            is BaseResponse.Content -> {
                //stopLoading()

                if(state.data != null)
                {
                    predictionsList = emptyList()
                    // staviti u listu neku
                    predictionsList = state.data
                }
            }

            is BaseResponse.Error -> {
                processError(state.message)
            }
            else -> {
                stopLoading()
            }
        }
    }

    LaunchedEffect(geocodingState) {
        when (val state = geocodingState) {
            is BaseResponse.Loading -> {
                showLoading()
            }

            is BaseResponse.Content -> {
                //stopLoading()

                if(state.data != null)
                {
                    getNearestParkings(state.data.get(0).geometry.location.lat, state.data.get(0).geometry.location.lng)
                    Log.d("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA", state.data.get(0).geometry.location.lat.toString() + state.data.get(0).geometry.location.lng.toString())
                    setLocation(Pair(state.data.get(0).geometry.location.lat, state.data.get(0).geometry.location.lng))
                }
            }

            is BaseResponse.Error -> {
                processError(state.message)
            }
            else -> {
                stopLoading()
            }
        }
    }

    LaunchedEffect(nearestParkingsState) {
        when (val state = nearestParkingsState) {
            is BaseResponse.Loading -> {
                showLoading()
            }

            is BaseResponse.Content -> {
                stopLoading()

                if(state.data != null)
                {
                    val tempNearestParkingsList = (nearestParkingsState as BaseResponse.Content<ParkingResponse>).data!!

                    tempNearestParkingsList.let { parkings ->
                        for (parking in parkings) {
                            if (!(nearestParkingsList.any { it.id == parking.id })) {
                                hubViewModel.hubConnection.send("JoinParkingSearchGroup", parking.id)
                                Log.d("SIGNAL R Details", "Povezan na grupu ${parking.id}")
                            }
                        }
                    }

                    nearestParkingsList.let { parkings ->
                        for (parking in parkings) {
                            if (!(tempNearestParkingsList.any { it.id == parking.id })) {
                                hubViewModel.hubConnection.send("LeaveParkingSearchGroup", parking.id)
                                Log.d("PARKING SEARCH GROUP", "Disconnected from group: ${parking.id}")
                            }
                        }
                    }

                    nearestParkingsList = (nearestParkingsState as BaseResponse.Content<ParkingResponse>).data!!
                    Log.d("LISTAAAAAAAA", state.data.toString())
                    predictionsList = emptyList()
                }
            }

            is BaseResponse.Error -> {
                processError(state.message)
                predictionsList = emptyList()
            }
            else -> {
                stopLoading()
            }
        }
    }

    LaunchedEffect(parkingPlace.value) {
        if(parkingPlace.value != null)
        {
            nearestParkingsList.let { parkings ->
                for (parking in parkings) {
                    if (parking.id == parkingPlace.value!!.parkingId) {
                        if (parkingPlace.value!!.statusId == Availability.FREE.value)
                        {
                            parking.numOfFreeParkingPlaces = parking.numOfFreeParkingPlaces?.plus(1)
                        }
                        else
                        {
                            parking.numOfFreeParkingPlaces = parking.numOfFreeParkingPlaces?.minus(1)
                        }

                        break
                    }
                }
            }
        }
    }

    ParkFinderTheme {
        locateUser(shouldGetNearest = false, setLocation = setLocation, getNearestParkings = getNearestParkings, context = context)

        if(currentLocationState != null)
        {
            Log.d("PRE INITTTTTTT", currentLocation.value.toString())
            Init(
                navigator = navigator,
                onSearchWithPredictions = { text -> onSearchWithPredictions(text) },
                onSearch = { text -> onSearch(text) },
                locate = {
                    locateUser( shouldGetNearest = true, setLocation = setLocation, getNearestParkings = getNearestParkings, context = context )
                },
                parkingsList = nearestParkingsList,
                navigateToParkingDetails = { parkingId -> navigateToParkingDetails(navigator, parkingId) },
                currentLocation = currentLocationState!!,
                showDialog = showDialogState,
                dismissDialog = { setShowDialog(false) },
                predictionsList = predictionsList,
                clearPredictionsList = { predictionsList = emptyList() }
            )
        }
    }
}

@Composable
fun ShowEnableLocationDialog(
    onEnable: () -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { onCancel() },
        title = { Text(text = "Location Required") },
        text = { Text(text = "Your location is turned off. Please enable it to use this feature.") },
        confirmButton = {
            TextButton(onClick = {
                onEnable()
            }) {
                Text(text = "Enable")
            }
        },
        dismissButton = {
            TextButton(onClick = {
                onCancel()
            }) {
                Text(text = "Cancel")
            }
        }
    )
}

private fun isLocationEnabled(context: Context): Boolean {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
}

@Composable
fun locateUser(
    shouldGetNearest: Boolean,
    setLocation: (Pair<Double, Double>) -> Unit,
    getNearestParkings: (Double, Double) -> Unit,
    context: Context
) {
    var locationText by remember { mutableStateOf("No location obtained :(") }
    var showPermissionResultText by remember { mutableStateOf(false) }
    var permissionResultText by remember { mutableStateOf("Permission Granted...") }
    var isDialogVisible by remember { mutableStateOf(false) }

    var fusedLocationProviderClient by remember {
        mutableStateOf(LocationServices.getFusedLocationProviderClient(context))
    }

    val locationEnabled = isLocationEnabled(context)
    LaunchedEffect(locationEnabled) {
        // Poziva se samo kad se promeni status lokacije
        if (!locationEnabled) {
            isDialogVisible = true
        } else {
            isDialogVisible = false
        }
    }

    if (isDialogVisible) {
        ShowEnableLocationDialog(
            onEnable = {
                context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                isDialogVisible = false // Zatvara dijalog
            },
            onCancel = {
                isDialogVisible = false // Zatvara dijalog
            }
        )
    }

    RequestLocationPermission(
        onPermissionGranted = {
            // Callback when permission is granted
            showPermissionResultText = true
            permissionResultText = "Permission Granted..."

            fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context) ////////???

            // Attempt to get the last known user location
            getCurrentLocation(
                onGetCurrentLocationSuccess = { location ->
                    locationText =
                        "Location using CURRENT-LOCATION: LATITUDE: ${location.first}, LONGITUDE: ${location.second}"

                    SessionManager.saveString(context, "orgLatLng", location.first.toString() + "," + location.second.toString())

                    if(shouldGetNearest)
                    {
                        getNearestParkings(location.first, location.second)
                    }

                    setLocation(location)
                },
                onGetCurrentLocationFailed = {
                    showPermissionResultText = true
                    locationText =
                        it.localizedMessage
                            ?: "Error Getting Current Location"
                },
                context = context,
                fusedLocationProviderClient = fusedLocationProviderClient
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

fun navigateToParkingDetails(navigator: NavHostController, parkingId: Long)
{
    navigator.navigate(NavTarget.ParkingDetailsActivity.label + "/" + parkingId)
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
//    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
//    Log.d("ERROR: ", msg)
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
    priority: Boolean = true,
    context: Context,
    fusedLocationProviderClient: FusedLocationProviderClient
) {
    // Determine the accuracy priority based on the 'priority' parameter
    val accuracy = if (priority) Priority.PRIORITY_HIGH_ACCURACY
    else Priority.PRIORITY_BALANCED_POWER_ACCURACY

    // Check if location permissions are granted
    if (areLocationPermissionsGranted(
            context = context
        )) {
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
    else
    {
        Toast.makeText(
            context,
            "Lokacijske dozvole su odbijene. Aplikacija ne može da pristupi lokaciji.",
            Toast.LENGTH_LONG
        ).show()
    }
}

private fun areLocationPermissionsGranted(context: Context): Boolean {
    return (ActivityCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED)
}

@Composable
private fun Init(
    navigator: NavHostController,
    onSearch: (String) -> Unit,
    onSearchWithPredictions: (String) -> Unit,
    locate: @Composable (Boolean) -> Unit,
    parkingsList: List<ParkingResponse>,
    navigateToParkingDetails: (Long) -> Unit,
    currentLocation: Pair<Double, Double>,
    showDialog: Boolean,
    dismissDialog: () -> Unit,
    predictionsList: List<Prediction>,
    clearPredictionsList: () -> Unit
) {
    Log.d("CCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCC", currentLocation.toString())
    var shouldLocateVar by remember { mutableStateOf(false) }

    if (shouldLocateVar) {
        locate(true)
        shouldLocateVar = false // Resetujemo stanje nakon poziva
    }

    NearestParkingsBottomSheet(
        currentLocation,
        navigator = navigator,
        onSearch = onSearch,
        onSearchWithPredictions = onSearchWithPredictions,
        locate = { shouldLocate -> shouldLocateVar = shouldLocate },
        parkingsList = parkingsList,
        navigateToParkingDetails = navigateToParkingDetails,
        showDialog = showDialog,
        dismissDialog = dismissDialog,
        predictionsList = predictionsList,
        clearPredictionsList = clearPredictionsList
    )
}

@Composable
private fun LoadMap(
    currentLocation: Pair<Double, Double>?,
    parkingList: List<ParkingResponse>,
    navigateToParkingDetails: (Long) -> Unit
) {
    val markerList = parkingList.map { Pair(it.latitude, it.longitude) }

    Log.d("EEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEE", currentLocation.toString())
    val initialPosition = currentLocation?.let { LatLng(it.first, currentLocation.second) }
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(initialPosition, 10f)
    }

    val markerState = remember { mutableStateOf(initialPosition?.let { MarkerState(it) }) }

    var expandedMarker by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(currentLocation) {
        currentLocation?.let { location ->
            val newPosition = LatLng(location.first, location.second)
            markerState.value = MarkerState(newPosition) // Ažurirajte stanje
            cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(newPosition, 15f))
        }
    }

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        onMapClick = {
            expandedMarker = null
        }
    ) {
        markerState.value?.let {
            Marker(
                state = it,
                title = "Searched location",
                snippet = currentLocation?.let { "LAT: ${it.first}, LNG: ${it.second}" } ?: "Unknown location"
            )
        }

        markerList.forEachIndexed { index, location ->
            key(parkingList[index].id) {
                CustomMapMarker(
                    location = location,
                    parking = parkingList[index],
                    navigateToParkingDetails = {
                        navigateToParkingDetails(parkingList[index].id)
                   },
                    onClick = {
                        expandedMarker =
                            if (expandedMarker == parkingList[index].id) null else parkingList[index].id
                    },
                    isExpanded = expandedMarker == parkingList[index].id
                )
            }
        }
    }
}

@Composable
fun CustomMapMarker(
    parking: ParkingResponse,
    location: Pair<Double, Double>,
    onClick: () -> Unit,
    navigateToParkingDetails: () -> Unit,
    isExpanded: Boolean
) {
    val newPosition = LatLng(location.first, location.second)
    val markerState = remember { MarkerState(position = newPosition) }
    val shape = RoundedCornerShape(16.dp)
    val painter = rememberAsyncImagePainter(
        ImageRequest.Builder(LocalContext.current)
            .data(parking.imageUrl)
            .allowHardware(false)
            .build()
    )
    val zIndex = if (isExpanded) 1f else 0f

    MarkerComposable(
        keys = arrayOf(parking.id, painter.state, isExpanded),
        state = markerState,
        title = parking.address,
        anchor = Offset(0.5f, 1f),
        zIndex = zIndex,
        onClick = {
            if (!isExpanded) {
                onClick()
            } else {
                navigateToParkingDetails()
            }
            true
        }
    ) {
        Box(
            modifier = Modifier
                .size(if (isExpanded) 200.dp else 48.dp)
                .clip(shape)
                .background(Color.White, shape)
                .border(1.dp, Color.Gray.copy(alpha = 0.3f), shape)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            if (!isExpanded)
            {
                Image(
                    painter = painter,
                    contentDescription = "Parking Image",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape),
                    contentScale = ContentScale.Crop
                )
            }
            else
            {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                ) {
                    Text(
                        text = parking.name,
                        style = TextStyle(
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp,
                            color = Color.Black
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (parking.imageUrl.isNotEmpty()) {
                        Image(
                            painter = painter,
                            contentDescription = "Parking Image",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Location Icon",
                            tint = Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = parking.address,
                            style = TextStyle(
                                fontSize = 14.sp,
                                color = Color.DarkGray
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = "Car Icon",
                            tint = if (parking.numOfFreeParkingPlaces == 0) Color.Red else Color.Green,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Broj slobodnih mesta: ${parking.numOfFreeParkingPlaces ?: "N/A"}",
                            style = TextStyle(
                                fontSize = 14.sp,
                                color = if (parking.numOfFreeParkingPlaces == 0) Color.Red else Color.Green
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SearchBar(
    onSearch: (String) -> Unit,
    onSearchWithPredictions: (String) -> Unit,
    predictionsList: List<Prediction>,
    clearPredictionsList: () -> Unit
) {
    Box {
//        Box(
//            modifier = Modifier
//                .matchParentSize()
//                .background(
//                    color = White100,
//                    shape = RoundedCornerShape(8.dp)
//                )
//        )
        Surface(
            modifier = Modifier
                .width(270.dp),
            color = Color.White,
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(
                modifier = Modifier,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                var searchQuery by remember { mutableStateOf("") }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        if(searchQuery.isNotEmpty() && searchQuery.isNotBlank()) {
                            onSearchWithPredictions(searchQuery)
                        }
                        else
                        {
                            clearPredictionsList()
                        }
                    },
                    placeholder = { Text("Unesite adresu...") },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                if(searchQuery.isNotEmpty() && searchQuery.isNotBlank()) {
                                    onSearchWithPredictions(searchQuery)
                                }
                            }
                        ) {
                            Icon(Icons.Default.Search, contentDescription = "Search")
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .width(270.dp)
                )

                AnimatedVisibility(
                    predictionsList.isNotEmpty(),
                    modifier = Modifier
                ) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(predictionsList) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                                    .clickable {
                                        onSearch(it.description)
                                        searchQuery = it.description
                                    }
                            ) {
                                Text(it.description)
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun Header(
    navigator: NavHostController,
    onSearch: (String) -> Unit,
    locate: (Boolean) -> Unit,
    onSearchWithPredictions: (String) -> Unit,
    predictionsList: List<Prediction>,
    clearPredictionsList: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 15.dp, end = 5.dp)
    )
    {
        IconButton( onClick = { navigator.navigate(NavTarget.HomeActivity.label) }) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "")
        }

        SearchBar(
            onSearch = onSearch,
            onSearchWithPredictions = onSearchWithPredictions,
            predictionsList = predictionsList,
            clearPredictionsList = clearPredictionsList
        )

        Button(
            onClick = { locate(true) },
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearestParkingsBottomSheet(
    currentLocation: Pair<Double, Double>?,
    navigator: NavHostController,
    onSearch: (String) -> Unit,
    onSearchWithPredictions: (String) -> Unit,
    parkingsList: List<ParkingResponse>,
    navigateToParkingDetails: (Long) -> Unit,
    locate: (Boolean) -> Unit,
    showDialog: Boolean,
    dismissDialog: () -> Unit,
    predictionsList: List<Prediction>,
    clearPredictionsList: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val scaffoldState = rememberBottomSheetScaffoldState()

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = if(showDialog || parkingsList.isEmpty()) 0.dp else 200.dp,
        sheetShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        sheetContent = {

            if(showDialog)
            {
                AlertDialog(
                    onDismissRequest = dismissDialog,
                    title = { Text("Nema parkinga u blizini") },
                    text = { Text("Nažalost, nema dostupnih parkinga u blizini. Pretražite parkinge za novu adresu.") },
                    confirmButton = { },
                    dismissButton = {
                        TextButton(onClick = dismissDialog) {
                            Text("Ok")
                        }
                    }
                )
            }
            else
            {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(30.dp)
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(
                            "Najbliža parkirališta",
                            style = TextStyle(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Accent100
                            )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                    ) {
                        LazyColumn {
                            items(parkingsList) { parking ->
                                ParkingCard(parkingData = parking, navigateToParkingDetails = navigateToParkingDetails)
                            }
                        }

                        if(parkingsList.isEmpty())
                        {
                            Text(
                                "Nema parkinga u blizini.",
                                modifier = Modifier
                                    .padding(
                                        horizontal = 15.dp,
                                        vertical = 15.dp
                                    )
                                    .fillMaxSize()
                            )
                        }
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(it) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Log.d("DDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDD", currentLocation.toString())
            LoadMap(
                currentLocation = currentLocation,
                parkingList = parkingsList,
                navigateToParkingDetails = navigateToParkingDetails
            )
            Header(
                navigator = navigator,
                onSearch = onSearch,
                locate = locate,
                onSearchWithPredictions = onSearchWithPredictions,
                predictionsList = predictionsList,
                clearPredictionsList = clearPredictionsList
            )
        }
    }
}

@Composable
fun ParkingCard(
    modifier: Modifier = Modifier,
    parkingData: ParkingResponse,
    navigateToParkingDetails: (Long) -> Unit
) {
    val parkingColor = when {
        parkingData.numOfFreeParkingPlaces!! > 5 -> Success100   // puno slobodnih mesta
        parkingData.numOfFreeParkingPlaces!! > 0 -> Warning100   // nekoliko mesta
        else -> Error100                                       // nema mesta
    }

    ElevatedCard (
        modifier = modifier
            .padding(vertical = 8.dp)
            .fillMaxWidth()
            .height(100.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        ),
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(
                    horizontal = 15.dp,
                    vertical = 15.dp
                )
                .fillMaxSize()
        ){
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
            ) {
                Image(
                    painter = painterResource(R.drawable.parking),
                    contentDescription = "Parking image",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.matchParentSize()
                )
            }

            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(
                        vertical = 3.dp,
                        horizontal = 5.dp
                    )
                    .width(160.dp)
            ) {
                Text(
                    parkingData.name,
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    parkingData.address,
                    style = TextStyle(
                        color = Gray30
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.DirectionsCar, contentDescription = "Available parking spaces",
                        modifier = Modifier
                            .width(20.dp)
                            .height(20.dp),
                        tint = parkingColor
                    )

                    Spacer(
                        modifier = Modifier.width(5.dp)
                    )

                    Text(
                        "Slobodno: ${parkingData.numOfFreeParkingPlaces}",
                        style = TextStyle(
                            color = parkingColor
                        )
                    )
                }
            }

            Button(
                onClick = { navigateToParkingDetails(parkingData.id) },
                shape = RoundedCornerShape(5.dp),
                colors = ButtonColors(
                    containerColor = Accent100,
                    contentColor = White100,
                    disabledContentColor = Dark100,
                    disabledContainerColor = Gray100
                ),
                modifier = Modifier
                    .width(90.dp),
                contentPadding = PaddingValues(10.dp)
            ) {
                Text(
                    "Rezerviši"
                )
            }
        }
    }
}

@Preview(showBackground = false)
@Composable
fun GreetingPreview() {
    ParkFinderTheme {
        //Init(navigateBack = { }, onSearch = { }, locate = { }, parkingsList = listOf<ParkingResponse>(), navigateToParkingDetails = {}, currentLocation = null)
    }
}
