package com.example.parkfinder.ui.home

import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NO_HISTORY
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DoorFront
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.MutableLiveData
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import coil.compose.rememberImagePainter
import com.example.parkfinder.MainActivity
import com.example.parkfinder.NavTarget
import com.example.parkfinder.R
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.car.GetCarByUserIdResponse
import com.example.parkfinder.data.DTO.responses.reservation.ReservationDTO
import com.example.parkfinder.data.DTO.responses.reservation.ReservationsByUserIdResponse
import com.example.parkfinder.data.DTO.responses.user.ProfileResponse
import com.example.parkfinder.data.models.Car
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.util.SessionManager
import kotlinx.coroutines.launch

@Composable
fun HomeActivity(
    navigator: NavHostController,
    reservationResult: MutableLiveData<BaseResponse<ReservationsByUserIdResponse>> ,
    profileResult: MutableLiveData<BaseResponse<ProfileResponse>>,
    carListResult: MutableLiveData<BaseResponse<GetCarByUserIdResponse>>
) {
    val vehiclesList = remember { mutableStateOf(mutableListOf<Car>()) }
    val reservationList = remember { mutableStateOf(mutableListOf<ReservationDTO>()) }

    val context = LocalContext.current
    val reservationState by reservationResult.observeAsState(initial = null)
    val carListState by carListResult.observeAsState(initial = null)

    LaunchedEffect(carListState) {
        when (val state = carListState) {
            is BaseResponse.Loading -> {
                showLoading()
            }

            is BaseResponse.Content -> {
                stopLoading()
                var counter=0
                state.data?.let { carList ->
                    for (car in carList) {
                        vehiclesList.value = vehiclesList.value.toMutableList().apply {
                            add(
                                Car(
                                    brand = car.brand,
                                    plateNumber = car.plateNumber,
                                    imageUrl = car.imageUrl,
                                    id = car.id
                                )
                            )
                            counter++
                        }
                        if (counter == 2) break
                    }
                }
            }

            is BaseResponse.Error -> {
                stopLoading()
                processError(state.message, context)
            }

            else -> {
                stopLoading()
            }
        }
    }

    LaunchedEffect(reservationState) {
        when (val state = reservationState) {
            is BaseResponse.Loading -> {
                showLoading()
            }

            is BaseResponse.Content -> {
                stopLoading()
                Log.d("TAGDA",state.data.toString())
                var counter=0
                state.data?.let { resList ->
                    for (reservation in resList) {
                        if(!reservation.isActive) continue
                        reservationList.value = reservationList.value.toMutableList().apply {
                            add(
                                ReservationDTO(
                                    reservationId = reservation.reservationId,
                                    parkingAdress = reservation.parkingAdress,
                                    parkingName = reservation.parkingName,
                                    imageUrl = reservation.imageUrl,
                                    numOfFreePlaces = reservation.numOfFreePlaces,
                                    startTime = reservation.startTime,
                                    endTime = reservation.endTime,
                                    isActive = reservation.isActive
                                )
                            )
                            counter++;
                        }
                        if (counter == 2) break
                    }
                }
            }

            is BaseResponse.Error -> {
                stopLoading()
                processError(state.message, context)
            }

            else -> {
                stopLoading()
            }
        }
    }

    ParkFinderTheme {
        MenuPage(
            profileResult = profileResult,
            reservationList = reservationList.value,
            vehiclesList = vehiclesList.value,
            navigator = navigator,
            logout = { logout(context, navigator) }
        )
    }
}

private fun logout(context: Context, navigator: NavHostController) {
    SessionManager.clearData(context)
    navigator.navigate(NavTarget.StartUpActivity.label)
}

private fun showLoading() {
    //vidljivost progress bar-a = View.VISIBLE
}

private fun stopLoading() {
    //vidljivost progress bar-a = View.GONE
}

private fun processError(msg: String?, context: Context) {
    showToast("Error:" + msg, context)
}

private fun showToast(msg: String, context: Context) {
    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    Log.d("ERROR: ", msg)
}

@Composable
fun MenuPage(
    navigator: NavHostController,
    logout: () -> Unit,
    reservationList: List<ReservationDTO>,
    vehiclesList: List<Car>,
    profileResult: MutableLiveData<BaseResponse<ProfileResponse>>
) {

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val profileData by profileResult.observeAsState()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(250.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Park.",
                        color = Dark100,
                        style = TextStyle(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                    )
                    Text(
                        "finder",
                        color = Accent100,
                        style = TextStyle(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                    )
                }
                HorizontalDivider()
                // Drawer Items
                NavigationDrawerItem(
                    label = { Text("Mapa") },
                    selected = false,
                    onClick = { navigator.navigate(NavTarget.ParkingSearchActivity.label) }
                )
                NavigationDrawerItem(
                    label = { Text("Vozila") },
                    selected = false,
                    onClick = { navigator.navigate(NavTarget.CarListActivity.label) }
                )
                NavigationDrawerItem(
                    label = { Text("Profil") },
                    selected = false,
                    onClick = { navigator.navigate(NavTarget.ProfileActivity.label) }
                )
                NavigationDrawerItem(
                    label = { Text("Rezervacije") },
                    selected = false,
                    onClick = { navigator.navigate(NavTarget.ReservationListActivity.label) }
                )
                NavigationDrawerItem(
                    label = { Text("Odjavi se") },
                    selected = false,
                    onClick = { logout() }
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = 16.dp
                )
                .verticalScroll(rememberScrollState()) // Add vertical scrolling

        ) {
            // Menu Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = {
                    scope.launch {
                        if (drawerState.isClosed) drawerState.open() else drawerState.close()
                    }
                }) {
                    Icon(Icons.Default.Menu, contentDescription = "Open Drawer")
                }
                Column(
                    horizontalAlignment = Alignment.End, // Center content horizontally
                    //modifier = Modifier.padding(8.dp) // Optional padding
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp), // Optional padding
                        verticalAlignment = Alignment.CenterVertically, // Align content vertically in the center
                        horizontalArrangement = Arrangement.End // Align content to the left (optional)
                    ) {
                        profileData?.let { response ->
                            when (response) {
                                is BaseResponse.Content -> {
                                    val profile = response.data?.firstOrNull()
                                    profile?.let {

                                        Text(
                                            text = it.name+" "+it.lastName,
                                            fontSize = 11.sp, // Adjust font size
                                            fontWeight = FontWeight.Normal // Optional: Font weight
                                        )
                                        Spacer(modifier = Modifier.width(8.dp)) // Adds space between profile picture and text
                                        if (!it.imageUrl.isNullOrEmpty()) {
                                            // If imageUrl is not empty, load the image
                                            Image(
                                                painter = rememberImagePainter(it.imageUrl), // Load the image from the URL
                                                contentDescription = "Profile Picture",
                                                modifier = Modifier
                                                    .size(35.dp)
                                                    .clip(CircleShape)
                                                    .border(2.dp, Color.Gray, CircleShape)
                                                    .clickable {navigator.navigate(NavTarget.ProfileActivity.label)},
                                                contentScale = ContentScale.Crop
                                            )}
                                        else {
                                            Box(
                                                contentAlignment = Alignment.Center, // Centers the icon inside the circle
                                                modifier = Modifier
                                                    .size(35.dp) // Size of the circle
                                                    .background(Color.Gray, shape = CircleShape) // Full circle background with gray color
                                            ) {
                                                Icon(
                                                    Icons.Filled.Person,
                                                    contentDescription = "Profile Picture",
                                                    modifier = Modifier
                                                        .size(35.dp)
                                                        .clickable {
                                                            navigator.navigate(NavTarget.ProfileActivity.label)
                                                        },
                                                    tint = Color.White // Optional: Icon color
                                                )
                                            }

                                        }
                                    }
                                }
                                is BaseResponse.Error -> {
                                    Text("Error: ${response.message}", color = Color.Red)
                                }
                                is BaseResponse.Loading -> {
                                    CircularProgressIndicator()
                                }
                        }


                        }

                    }

                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Map Section
            Text("Mapa",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
               // modifier = Modifier.padding(16.dp)
            )
            Spacer(modifier = Modifier.height(22.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp) // Increased height
                    .background(Color.LightGray)
                    .clickable {
                        navigator.navigate(NavTarget.ParkingSearchActivity.label)
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.mapaslika), // Load image from drawable
                    contentDescription = "Map Preview",
                    modifier = Modifier.fillMaxSize(), // Ensures the image fills the entire Box
                    contentScale = ContentScale.FillBounds // Stretches the image to fit the Box completely
                )
            }
            Spacer(modifier = Modifier.height(26.dp))
            HorizontalDivider(color = Color(0xFFA5D6A7), thickness = 1.dp) // Light green hex code
            Spacer(modifier = Modifier.height(26.dp))


            // Saved Reservations Section
            SectionWithItemsReservations(
                title = "Sačuvane rezervacije",
                items = reservationList,
                buttonText = "Vidi još",
                onButtonClick = { navigator.navigate(NavTarget.ReservationListActivity.label) }
            )

            Spacer(modifier = Modifier.height(26.dp))
            HorizontalDivider(color = Color(0xFFA5D6A7), thickness = 1.dp) // Light green hex code
            Spacer(modifier = Modifier.height(26.dp))

            // Vehicles Section
            SectionWithItemsVehicle(
                title = "Vozila",
                items = vehiclesList,
                buttonText = "Vidi još",
                onButtonClick = { navigator.navigate(NavTarget.CarListActivity.label) }
            )
            Spacer(modifier = Modifier.height(42.dp))

            Button(onClick = { navigator.navigate(NavTarget.AddNewCarActivity.label) }) {
                Text("+ Dodaj novo vozilo")
            }
        }
    }
}

@Composable
fun SectionWithItemsVehicle(
    title: String,
    items: List<Car>,
    buttonText: String,
    onButtonClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title,
                fontWeight = FontWeight.Bold,
                fontSize = 23.sp,
               // modifier = Modifier.padding(16.dp)
            )
            Button(onClick = onButtonClick) {
                Text(buttonText)
            }
        }
        items.forEach { vehicle ->
            VehicleItem(vehicle)
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun SectionWithItemsReservations(
    title: String,
    items:  List<ReservationDTO>,
    buttonText: String,
    onButtonClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title,
                fontWeight = FontWeight.Bold,
                fontSize = 23.sp,
                // modifier = Modifier.padding(16.dp)
            )
            Button(onClick = onButtonClick) {
                Text(buttonText)
            }
        }
        items.forEach { reservation ->
            ReservationItem(reservation)
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun VehicleItem(vehicle: Car) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(8.dp)
        ) {
            Image(
                painter = rememberAsyncImagePainter(vehicle.imageUrl),
                contentDescription = "Profile Image",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .padding(4.dp)
                    .background(
                        Color.Gray.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(24.dp)
                    )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = vehicle.brand, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(text = vehicle.plateNumber, color = Color.Gray)
            }

        }
    }
}

@Composable fun ReservationItem(reservation: ReservationDTO) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(8.dp)
        ) {
            Image(
                painter = rememberAsyncImagePainter(reservation.imageUrl),
                contentDescription = "Profile Image",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .padding(4.dp)
                    .background(
                        Color.Gray.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(24.dp)
                    )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = reservation.parkingName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(text = reservation.parkingAdress, color = Color.Gray)
                if (reservation.numOfFreePlaces.toInt() == 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DoorFront, // Predefined Material Icon
                            contentDescription = "Reservation icon",
                            tint = Color.Red, // Red color when no free places
                            modifier = Modifier.size(24.dp).padding(end = 8.dp)
                        )
                        Text(
                            text = "Nema slobodnih mesta",
                            color = Color.Red
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DoorFront, // Predefined Material Icon
                            contentDescription = "Reservation icon",
                            tint = Color(0xFF006400), // Dark green color when there are free places
                            modifier = Modifier.size(24.dp).padding(end = 8.dp)
                        )
                        Text(
                            text = "${reservation.numOfFreePlaces} slobodnih mesta",
                            color = Color(0xFF006400)
                        )
                    }
                }


            }
        }

    }
}

@Preview(showBackground = true)
@Composable
fun MenuPagePreview() {
    ParkFinderTheme {
        /*MenuPage(
            navigateToMap = { navigateToMap() },
            navigateToReservations = { navigateToReservations()},
            navigateToVehicle = {navigateToVehicle()},
            navigateToProfile = {navigateToProfile()},
            addNewVehicle = {navigateToAddVehicle()},
            logout = {logout()}
        )*/
    }

}