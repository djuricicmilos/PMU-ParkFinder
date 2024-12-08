package com.example.parkfinder.ui.carList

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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.startActivity
import coil.compose.rememberAsyncImagePainter
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.models.Car
import com.example.parkfinder.ui.addNewCar.AddNewCarActivity
import com.example.parkfinder.ui.home.HomeActivity
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.ui.updateCar.UpdateCarActivity
import com.example.parkfinder.ui.user.ProfileActivity
import com.example.parkfinder.ui.user.ProfileViewModel
import com.example.parkfinder.util.SessionManager
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.launch

data class Vehicle(val name: String, val licensePlate: String,val imageUrl:String,val id:Long )

class CarListActivity : ComponentActivity() {

    private val viewModel by viewModels<CarListViewModel>()

    val vehiclesList = mutableStateOf(mutableListOf<Vehicle>())

    override fun onCreate(savedInstanceState: Bundle?) {

        val token = SessionManager.getToken(this)
        val userId = SessionManager.getUserIdFromToken(token)
        viewModel.carsAll(userId)

        viewModel.carResult.observe(this) { result ->
            when (result) {
                is BaseResponse.Content -> {
                    // Loop through the list of cars and print id and brand
                    result.data?.forEach { car ->
                        vehiclesList.value = vehiclesList.value.toMutableList().apply {
                            add(Vehicle(car.brand, car.plateNumber, car.imageUrl, car.id))
                        }
                        Log.d("PRVO", "2222")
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



        super.onCreate(savedInstanceState)
        setContent {

            ParkFinderTheme {
                Header(navigateBack = { navigateToHome() })
                VehicleScreen(
                    vehicles = vehiclesList.value,
                    onDelete = {

                    },
                    goToAddCar = { navigateToAddCar() }
                )
            }
        }
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
        startActivity(intent)
    }

    private fun navigateToAddCar() {
        val intent = Intent(this, AddNewCarActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
        startActivity(intent)
    }
    private fun navigateToUpdateCar(Id:Long) {
        val intent = Intent(this, UpdateCarActivity::class.java).apply {
            putExtra("vehicle_id", Id) // Pass the Vehicle.Id
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
        startActivity(intent)
    }

    @Composable
    private fun Header(navigateBack: () -> Unit) {
        Column() {
            IconButton(onClick = { navigateBack() }) {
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
        vehicles: List<Vehicle>,
        onDelete: (Vehicle) -> Unit,
        goToAddCar: () -> Unit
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
                    VehicleItem(
                        vehicle = vehicle,
                        onDelete = {
                            selectedVehicle = vehicle
                            showDialog = true
                        },

                    )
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
                                goToAddCar()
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


                                    viewModel.deleteCar(vehicle.id)
                                    vehiclesList.value = vehiclesList.value.toMutableList().apply {
                                        removeIf { it.id == vehicle.id }
                                    }
                                    vehiclesList.value = vehiclesList.value.toMutableList().apply {
                                        removeIf { it.id == vehicle.id }
                                    }
                                   // reloadActivity()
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
    fun VehicleItem(
        vehicle: Vehicle,
        onDelete: (Vehicle) -> Unit,
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .clickable { navigateToUpdateCar(vehicle.id) }, // Set the click action on the Card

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
    private fun reloadActivity() {
        val intent = intent // Get the current intent
        finish()            // Finish the current activity
        startActivity(intent) // Restart the activity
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