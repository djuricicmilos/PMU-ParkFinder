package com.example.parkfinder.ui.home

import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NO_HISTORY
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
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
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.LiveData
import coil.compose.rememberAsyncImagePainter
import coil.compose.rememberImagePainter
import com.example.parkfinder.MainActivity
import com.example.parkfinder.R
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.user.ProfileResponse
import com.example.parkfinder.ui.addNewCar.AddNewCarActivity
import com.example.parkfinder.ui.carList.CarListActivity
import com.example.parkfinder.ui.carList.CarListViewModel
import com.example.parkfinder.ui.parkingSearch.ParkingSearchActivity
import com.example.parkfinder.ui.reservationList.ReservationListActivity
import com.example.parkfinder.ui.reservationList.ReservationListViewModel
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.ui.user.ProfileActivity
import com.example.parkfinder.ui.user.ProfileViewModel
import com.example.parkfinder.util.SessionManager
import kotlinx.coroutines.launch


class HomeActivity : ComponentActivity(){
    data class Reservation(val reservationId: Long, val parkingAdress: String, val parkingName: String, val imageUrl: String, val numOfFreePlaces: Long, val isActive:Boolean )
    data class Vehicle(val name: String, val licensePlate: String,val imageUrl:String,val id:Long)

    val vehiclesList = mutableStateOf(mutableListOf<Vehicle>())
    val reservationList = mutableStateOf(mutableListOf<Reservation>())


    private val viewModel by viewModels<ProfileViewModel>()
    private val viewModelReservation by viewModels<ReservationListViewModel>()
    private val viewModelCar by viewModels<CarListViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val token = SessionManager.getToken(this)
        val userId = SessionManager.getUserIdFromToken(token)

        if(userId != 0L) {
            viewModel.profile(userId)
            viewModelCar.carsAll(userId)
            viewModelReservation.reservationAll(userId)
        }
        viewModelCar.carResult.observe(this) { result ->
            when (result) {
                is BaseResponse.Content -> {
                    var counter=0
                    result.data?.let { carList ->
                        for (car in carList) {
                            vehiclesList.value = vehiclesList.value.toMutableList().apply {
                                add(
                                    Vehicle(
                                        car.brand,
                                        car.plateNumber,
                                        car.imageUrl,
                                        car.id
                                    )
                                )
                                counter++
                            }
                            if (counter == 2) break
                        }
                    }
                }
                is BaseResponse.Error -> {
                    println("Error: ${result.message}")
                }

                is BaseResponse.Loading -> {
                    println("Loading...")
                }
            }
        }
        viewModelReservation.reservationResult.observe(this) { result ->
            when (result) {
                is BaseResponse.Content -> {
                    Log.d("TAGDA",result.data.toString())
                    var counter=0
                    result.data?.let { resList ->
                        for (reservation in resList) {
                            if(!reservation.isActive) continue
                            reservationList.value = reservationList.value.toMutableList().apply {
                                add(
                                    Reservation(
                                        reservationId = reservation.reservationId,
                                        parkingAdress = reservation.parkingAdress,
                                        parkingName = reservation.parkingName,
                                        imageUrl = reservation.imageUrl,
                                        numOfFreePlaces = reservation.numOfFreePlaces,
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
                    // Handle error
                    println("Error: ${result.message}")
                }
                is BaseResponse.Loading -> {
                    // Handle loading state if necessary
                    println("Loading...")
                }
            }
        }
        setContent {
            ParkFinderTheme {
                MenuPage(
                    profileResult = viewModel.profileResult,
                    navigateToMap = { navigateToMap() },
                    navigateToReservations = { navigateToReservations()},
                    navigateToVehicle = {navigateToVehicle()},
                    navigateToProfile = {navigateToProfile()},
                    addNewVehicle = {navigateToAddVehicle()},
                    logout = {logout()},

                )
            }
        }
    }

    private fun navigateToProfile() {
        val intent = Intent(this, ProfileActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
        startActivity(intent)
    }

    private fun navigateToMap() {
        val intent = Intent(this, ParkingSearchActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
        startActivity(intent)
    }

    private fun navigateToVehicle() {
        val intent = Intent(this, CarListActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
        startActivity(intent)
    }
    private fun navigateToReservations() {
        val intent = Intent(this, ReservationListActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
        startActivity(intent)
    }
    private fun navigateToAddVehicle() {
        val intent = Intent(this, AddNewCarActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
        startActivity(intent)
    }
    private fun logout() {
        SessionManager.clearData(this)

        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
        startActivity(intent)
    }



@Composable
fun MenuPage(
    navigateToMap: () -> Unit,
    navigateToReservations: () -> Unit,
    navigateToVehicle: () -> Unit,
    navigateToProfile: () -> Unit,
    addNewVehicle: () -> Unit,
    logout: () -> Unit,
    profileResult: LiveData<BaseResponse<ProfileResponse>>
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
                    onClick = { navigateToMap() }
                )
                NavigationDrawerItem(
                    label = { Text("Vozila") },
                    selected = false,
                    onClick = { navigateToVehicle() }
                )
                NavigationDrawerItem(
                    label = { Text("Profil") },
                    selected = false,
                    onClick = { navigateToProfile() }
                )
                NavigationDrawerItem(
                    label = { Text("Rezervacije") },
                    selected = false,
                    onClick = { navigateToReservations() }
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
                .padding(16.dp)                .verticalScroll(rememberScrollState()) // Add vertical scrolling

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
                                                    .clickable {navigateToProfile()},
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
                                                            navigateToProfile()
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
                        navigateToMap()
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
                onButtonClick = { navigateToReservations() }
            )

            Spacer(modifier = Modifier.height(26.dp))
            HorizontalDivider(color = Color(0xFFA5D6A7), thickness = 1.dp) // Light green hex code
            Spacer(modifier = Modifier.height(26.dp))

            // Vehicles Section
            SectionWithItemsVehicle(
                title = "Vozila",
                items = vehiclesList,
                buttonText = "Vidi još",
                onButtonClick = { navigateToVehicle() }
            )
            Spacer(modifier = Modifier.height(42.dp))

            Button(onClick = { addNewVehicle()}) {
                Text("+ Dodaj novo vozilo")
            }
        }
    }
}
@Composable
fun SectionWithItemsVehicle(
    title: String,
    items: MutableState<MutableList<Vehicle>>,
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
        items.value.forEach { vehicle ->
            VehicleItem(vehicle)
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
    @Composable
    fun SectionWithItemsReservations(
        title: String,
        items:  MutableState<MutableList<Reservation>>,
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
            items.value.forEach { reservation ->
                ReservationItem(reservation)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
    @Composable
    fun VehicleItem(vehicle: Vehicle) {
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
                    Text(text = vehicle.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(text = vehicle.licensePlate, color = Color.Gray)
                }

            }
        }
    }
    @Composable fun ReservationItem(reservation: Reservation) {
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
}