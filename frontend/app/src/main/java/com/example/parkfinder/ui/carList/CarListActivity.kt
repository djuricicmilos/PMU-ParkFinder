package com.example.parkfinder.ui.carList

import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NO_HISTORY
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat.startActivity
import androidx.lifecycle.MutableLiveData
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.parkfinder.NavTarget
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.car.GetCarByUserIdResponse
import com.example.parkfinder.ui.addNewCar.AddNewCarActivity
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.ParkFinderTheme
import kotlinx.coroutines.launch

data class Vehicle(val name: String, val licensePlate: String,val imageUrl:String,val id:Long )

@Composable
fun CarListActivity(
    navigator: NavHostController,
    carResult: MutableLiveData<BaseResponse<GetCarByUserIdResponse>>,
    deleteCar: (Long) -> Unit
) {
    val carState by carResult.observeAsState(initial = null)

    val vehiclesList = remember { mutableStateOf(mutableListOf<Vehicle>()) }

    LaunchedEffect(carState) {
        when (val state = carState) {
            is BaseResponse.Content -> {
                // Loop through the list of cars and print id and brand
//                state.data?.forEach { car ->
//                    vehiclesList.value = vehiclesList.value.toMutableList().apply {
//                        add(Vehicle(car.brand, car.plateNumber, car.imageUrl, car.id))
//                    }
//                    Log.d("PRVO", "2222")
//                }
                vehiclesList.value = state.data?.map { car ->
                    Vehicle(car.brand, car.plateNumber, car.imageUrl, car.id)
                }?.toMutableList() ?: mutableListOf()

                Log.d("LaunchedEffect", "New car list: ${state.data}")
            }

            is BaseResponse.Error -> {
                // Handle error
                println("Error: ${state.message}")
            }

            is BaseResponse.Loading -> {
                // Handle loading state if necessary
                println("Loading...")
            }
            else -> {
                stopLoading()
            }
        }
    }

    ParkFinderTheme {
        Header(navigator = navigator)
        VehicleScreen(
            navigator = navigator,
            vehicles = vehiclesList.value,
            onDelete = { id ->
                deleteCar(id)
            }
        )
    }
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
private fun Header(navigator: NavHostController) {
    Column() {
        IconButton(onClick = { navigator.navigate(NavTarget.HomeActivity.label) }) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = ""
            )
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 13.dp)
    ) {
        Row() {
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
    }
}

@Composable
fun VehicleScreen(
    navigator: NavHostController,
    vehicles: List<Vehicle>,
    onDelete: (Long) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var selectedVehicle by remember { mutableStateOf<Vehicle?>(null) }
    val coroutineScope = rememberCoroutineScope() // Move here

    var searchQuery by remember { mutableStateOf("") }
    val filteredVehicles = vehicles.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
                it.licensePlate.contains(searchQuery, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Spacer(modifier = Modifier.height(66.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Vaša vozila", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(modifier = Modifier.height(16.dp))

        BasicTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .background(Color.Gray.copy(alpha = 0.1f), shape = RoundedCornerShape(24.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .height(26.dp),
            singleLine = true
        ) { innerTextField ->
            if (searchQuery.isEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Pretraži vozilo", color = Color.Gray)
                }
            } else {
                innerTextField()
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(filteredVehicles) { vehicle ->
                VehicleItem(vehicle = vehicle, onDelete = {
                    selectedVehicle = vehicle
                    showDialog = true
                })
                Spacer(modifier = Modifier.height(10.dp))
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "+ Dodaj novo vozilo.",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(
                        fontStyle = FontStyle.Italic,
                    ),
                    modifier = Modifier
                        .clickable {
                            navigator.navigate(NavTarget.AddNewCarActivity.label)
                        }
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 4.dp)
                )
            }
        }

        // Show the dialog
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Obriši vozilo") },
                text = { Text("Da li ste sigurni da želite da obrišete ovo vozilo?") },
                confirmButton = {
                    TextButton(onClick = {
                        selectedVehicle?.let { vehicle ->
                            coroutineScope.launch {
                                Log.d("TAAAAG", vehicle.toString())
                                onDelete(vehicle.id)
                            }
                        }
                        showDialog = false
                    }) {
                        Text("Da")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Ne")
                    }
                }
            )
        }
    }
}

@Composable
fun VehicleItem(vehicle: Vehicle, onDelete: (Vehicle) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { navigateToUpdateCar(vehicle.id) },
            .padding(vertical = 4.dp),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(8.dp)
        ) {
            if (!vehicle.imageUrl.isNullOrEmpty()) {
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
            }
            else{
                Icon(
                    imageVector = Icons.Default.DirectionsCar,
                    contentDescription = "Vehicle Icon",
                    modifier = Modifier
                        .size(48.dp)
                        .padding(4.dp)
                        .background(
                            Color.Gray.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(24.dp)
                        )
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = vehicle.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(text = vehicle.licensePlate, color = Color.Gray)
            }
            IconButton(onClick = { onDelete(vehicle) }) {
                Icon(Icons.Default.Close, contentDescription = "Delete", tint = Color.Red)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CarListPreview() {
    ParkFinderTheme {
        //Header(navigateBack = { navigateToHome() })
        /* VehicleScreen(
        vehicles = listOf(
            Vehicle("VW Tiguan", "KG-234-ER","https://i.ibb.co/n1bSsvV/profile-image.png" ),
            Vehicle("Ferrari", "KG-131-SR" ,"https://i.ibb.co/n1bSsvV/profile-image.png"),
            Vehicle("Punto", "BG-NG-111","https://i.ibb.co/n1bSsvV/profile-image.png" ),
            Vehicle("Kočije i konj", "UK-999","https://i.ibb.co/n1bSsvV/profile-image.png"),
            Vehicle("VW Tiguan", "KG-234-ER","https://i.ibb.co/n1bSsvV/profile-image.png" )
        ),
        onDelete = { /* Handle delete action */ } ,
        goToAddCar = {navigateToAddCar()}
    )*/
    }
}