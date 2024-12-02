package com.example.parkfinder.ui.parkingSearch

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NO_HISTORY
import android.content.pm.PackageManager
import android.location.LocationManager
import android.media.audiofx.BassBoost
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocationSearching
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.parkfinder.R
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingResponse
import com.example.parkfinder.ui.home.HomeActivity
import com.example.parkfinder.ui.parkingDetails.ParkingDetailsActivity
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.Gray100
import com.example.parkfinder.ui.theme.Gray30
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.ui.theme.Success100
import com.example.parkfinder.ui.theme.White100
import com.example.parkfinder.ui.verification.VerificationActivity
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
import kotlinx.coroutines.launch

class ParkingSearchActivity : ComponentActivity(){

    private val viewModel by viewModels<ParkingSearchViewModel>()
    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient
    private var parkingsList by mutableStateOf<List<ParkingResponse>>(emptyList())
    var currentLocation by mutableStateOf<Pair<Double, Double>?>(null)
    var showDialog by mutableStateOf<Boolean>(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.getNearestParkingsResult.observe(this) {
            when (it) {
                is BaseResponse.Loading -> {
                    showLoading()
                }

                is BaseResponse.Content -> {
                    stopLoading()

                    if(it.data != null)
                    {
                        parkingsList = emptyList()
                        Log.d("LISTAAAAAAAA", it.data.toString())
                        parkingsList = it.data

                        if(parkingsList.isEmpty())
                        {
                            showDialog = true
                        }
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
                        Log.d("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA", it.data.get(0).geometry.location.lat.toString() + it.data.get(0).geometry.location.lng.toString())
                        setLocation(Pair(it.data.get(0).geometry.location.lat, it.data.get(0).geometry.location.lng))
                        SessionManager.saveString(this, "orgLatLng", it.data.get(0).geometry.location.lat.toString() + "," + it.data.get(0).geometry.location.lng.toString())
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
                locateUser(shouldGetNearest = false)

                currentLocation?.let {
                    Init(
                        navigateBack = { navigateBack() },
                        onSearch = { text -> onSearch(text) },
                        locate = {
                            locateUser( shouldGetNearest = true )
                        },
                        parkingsList = parkingsList,
                        navigateToParkingDetails = { parkingId -> navigateToParkingDetails(parkingId) },
                        currentLocation = it,
                        showDialog = showDialog,
                        dismissDialog = { showDialog = false }
                    )
                }
            }
        }
    }

    fun navigateToParkingDetails(parkingId: Long)
    {
        val intent: Intent = Intent(this, ParkingDetailsActivity::class.java)
        intent.putExtra("parkingId", parkingId)
        startActivity(intent)
    }

    fun setLocation(location: Pair<Double, Double>)
    {
        Log.d("BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB", location.toString())
        currentLocation = location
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
    fun locateUser(shouldGetNearest: Boolean) {
        var locationText by remember { mutableStateOf("No location obtained :(") }
        var showPermissionResultText by remember { mutableStateOf(false) }
        var permissionResultText by remember { mutableStateOf("Permission Granted...") }
        var isDialogVisible by remember { mutableStateOf(false) }

        val locationEnabled = isLocationEnabled(this)
        if (!locationEnabled) {
            isDialogVisible = true // Ako lokacija nije uključena, prikaži dijalog
        }

        if (isDialogVisible) {
            ShowEnableLocationDialog(
                onEnable = {
                    this.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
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
                // Attempt to get the last known user location
                getCurrentLocation(
                    onGetCurrentLocationSuccess = { location ->
                        locationText =
                            "Location using CURRENT-LOCATION: LATITUDE: ${location.first}, LONGITUDE: ${location.second}"

                        SessionManager.saveString(this, "destLatLng", location.first.toString() + "," + location.second.toString())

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

    fun getNearestParkings(lat: Double, lng: Double)
    {
        Log.d("USPESNOOOOOOOOOOOOOOOOOOOOOOOOOOOOO", lat.toString())
        Log.d("USPESNOOOOOOOOOOOOOOOOOOOOOOOOOOOOO", lng.toString())
        viewModel.getNearestParkings(lat, lng)
    }

    private fun navigateBack() {
        val intent = Intent(this, HomeActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
        startActivity(intent)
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
        else
        {
            Toast.makeText(
                this,
                "Lokacijske dozvole su odbijene. Aplikacija ne može da pristupi lokaciji.",
                Toast.LENGTH_LONG
            ).show()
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
private fun Init(
    navigateBack: () -> Unit,
    onSearch: (String) -> Unit,
    locate: @Composable (Boolean) -> Unit,
    parkingsList: List<ParkingResponse>,
    navigateToParkingDetails: (Long) -> Unit,
    currentLocation: Pair<Double, Double>,
    showDialog: Boolean,
    dismissDialog: () -> Unit
) {
    Log.d("CCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCC", currentLocation.toString())
    var shouldLocateVar by remember { mutableStateOf(false) }

    if (shouldLocateVar) {
        locate(true)
        shouldLocateVar = false // Resetujemo stanje nakon poziva
    }

    NearestParkingsBottomSheet(
        currentLocation,
        navigateBack = navigateBack,
        onSearch = onSearch,
        locate = { shouldLocate -> shouldLocateVar = shouldLocate },
        parkingsList = parkingsList,
        navigateToParkingDetails = navigateToParkingDetails,
        showDialog = showDialog,
        dismissDialog = dismissDialog
    )
}

@Composable
private fun LoadMap(currentLocation: Pair<Double, Double>?, parkingList: List<ParkingResponse>)
{
    val markerList = parkingList.map { Pair(it.latitude, it.longitude) }

    Log.d("EEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEE", currentLocation.toString())
    val initialPosition = currentLocation?.let { LatLng(it.first, currentLocation.second) }
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(initialPosition, 10f)
    }

    val markerState = remember { mutableStateOf(initialPosition?.let { MarkerState(it) }) }

    LaunchedEffect(currentLocation) {
        currentLocation?.let { location ->
            val newPosition = LatLng(location.first, location.second)
            markerState.value = MarkerState(newPosition) // Ažurirajte stanje
            cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(newPosition, 15f))
        }
    }

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState
    ) {
        markerState.value?.let {
            Marker(
                state = it,
                title = "New Location",
                snippet = currentLocation?.let { "LAT: ${it.first}, LNG: ${it.second}" } ?: "Unknown location"
            )
        }

        markerList.forEachIndexed { index, location ->
            CustomMapMarker(
                location = location,
                address = parkingList[index].address,
                imageUrl = parkingList[index].imageUrl,
                onClick = {}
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
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .width(270.dp)
        )
    }
}

@Composable
fun Header(navigateBack: () -> Unit, onSearch: (String) -> Unit, locate: (Boolean) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 15.dp, end = 5.dp)
    )
    {
        IconButton( onClick = { navigateBack() }) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "")
        }

        SearchBar(onSearch = onSearch )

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
    navigateBack: () -> Unit,
    onSearch: (String) -> Unit,
    parkingsList: List<ParkingResponse>,
    navigateToParkingDetails: (Long) -> Unit,
    locate: (Boolean) -> Unit,
    showDialog: Boolean,
    dismissDialog: () -> Unit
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
            LoadMap(currentLocation, parkingsList)
            Header( navigateBack = navigateBack, onSearch = onSearch, locate = locate)
        }
    }
}

@Composable
fun ParkingCard(
    modifier: Modifier = Modifier,
    parkingData: ParkingResponse,
    navigateToParkingDetails: (Long) -> Unit
) {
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
                    )
                )

                Text(
                    parkingData.address,
                    style = TextStyle(
                        color = Gray30
                    )
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.DirectionsCar, contentDescription = "Available parking spaces",
                        modifier = Modifier
                            .width(20.dp)
                            .height(20.dp),
                        tint = Success100
                    )

                    Spacer(
                        modifier = Modifier.width(5.dp)
                    )

                    Text(
                        "5 slobodnih mesta",
                        style = TextStyle(
                            color = Success100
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

@Composable
fun CustomMapMarker(
    imageUrl: String?,
    address: String,
    location: Pair<Double, Double>,
    onClick: () -> Unit
) {
    val newPosition = LatLng(location.first, location.second)
    val markerState = remember { MarkerState(position = newPosition) }
    val shape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 0.dp)
    val painter = rememberAsyncImagePainter(
        ImageRequest.Builder(LocalContext.current)
            .data(imageUrl)
            .allowHardware(false)
            .build()
    )
    var expandMarker by remember {
        mutableStateOf(false)
    }

    MarkerComposable(
        keys = arrayOf(address, painter.state, expandMarker),
        state = markerState,
        title = address,
        anchor = Offset(0.5f, 1f),
        onClick = {
            onClick()
            expandMarker = !expandMarker
            true
        }
    ) {
        Box(
            modifier = Modifier
                .size(if (expandMarker) 100.dp else 48.dp)
                .clip(shape)
                .background(Color.White)
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            if (!imageUrl.isNullOrEmpty()) {
                if (!expandMarker) {
                    Image(
                        painter = painter,
                        contentDescription = "Parking Image",
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painter,
                            contentDescription = "Parking Image",
                            modifier = Modifier.fillMaxSize().weight(1f).clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Text(
                            text = address,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
            } else {
                Text(
                    text = address.take(1).uppercase(),
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.align(Alignment.Center)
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
