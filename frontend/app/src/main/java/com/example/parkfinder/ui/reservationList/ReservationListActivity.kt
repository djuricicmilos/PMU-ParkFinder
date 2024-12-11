package com.example.parkfinder.ui.reservationList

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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoorFront
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.parkfinder.R
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.ui.addNewCar.AddNewCarActivity
import com.example.parkfinder.ui.carList.CarListViewModel
import com.example.parkfinder.ui.carList.Vehicle
import com.example.parkfinder.ui.home.HomeActivity
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.util.SessionManager
import com.google.android.gms.tasks.Tasks.await
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date

data class Reservation(
    val reservationId: Long,
    val parkingAdress: String,
    val parkingName: String,
    val imageUrl: String,
    val numOfFreePlaces: Long,
    val startTime:String,
    val endTime:String,
    var isActive:Boolean
)
class ReservationListActivity: ComponentActivity() {

    private val viewModel by viewModels<ReservationListViewModel>()

    val reservationList = mutableStateOf(mutableListOf<Reservation>())

    override fun onCreate(savedInstanceState: Bundle?) {

        val token = SessionManager.getToken(this)
        val userId = SessionManager.getUserIdFromToken(token)
        viewModel.reservationAll(userId)

        viewModel.reservationResult.observe(this) { result ->
            when (result) {
                is BaseResponse.Content -> {
                    Log.d("TAGDA",result.data.toString())
                    result.data?.forEach { reservation ->
                        Log.d("222",reservation.parkingName)
                        reservationList.value = reservationList.value.toMutableList().apply {
                            add(
                                Reservation(
                                    reservationId = reservation.reservationId,
                                    parkingAdress = reservation.parkingAdress,
                                    parkingName = reservation.parkingName,
                                    imageUrl = reservation.imageUrl,
                                    numOfFreePlaces = reservation.numOfFreePlaces,
                                    isActive = reservation.isActive,
                                    startTime = reservation.startTime,
                                    endTime = reservation.endTime

                                )
                            )
                            sortByDescending { it.isActive }
                        }
                        reservationList.value = reservationList.value.toMutableList().apply {
                            forEach {
                                if (!isFutureDate(it.endTime)) {
                                    it.isActive = false // Move to inactive if endTime has passed
                                }
                            }
                            sortWith(compareByDescending<Reservation> { it.isActive }
                                .thenByDescending { calculateRemainingTime(it.endTime) > 0 } // Active counters first
                                .thenByDescending { it.startTime }) // Sort by start time as a fallback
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



        super.onCreate(savedInstanceState)
        setContent {

            ParkFinderTheme {
                Header(navigateBack = { /*navigateToHome()*/ })
                ResScreen(
                    vehicles = reservationList.value,
                    onDelete = {

                    },
                    goToAddCar = { navigateToAddCar() }
                )
            }
        }
    }

//    private fun navigateToHome() {
//        val intent = Intent(this, HomeActivity::class.java)
//        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
//        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
//        startActivity(intent)
//    }

    private fun navigateToAddCar() {
//        val intent = Intent(this, AddNewCarActivity::class.java)
//        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
//        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
//        startActivity(intent)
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
     fun ResScreen(
        vehicles: List<Reservation>,
        onDelete: (Reservation) -> Unit,
        goToAddCar: () -> Unit
    ) {
        var showDialog by remember { mutableStateOf(false) }
        var selectedVehicle by remember { mutableStateOf<Reservation?>(null) }
        val coroutineScope = rememberCoroutineScope() // Move here

        var searchQuery by remember { mutableStateOf("") }
        var showInactive by remember { mutableStateOf(false) }

        val filteredVehicles = vehicles.filter {
            it.parkingName.contains(searchQuery, ignoreCase = true) ||
                    it.parkingAdress.contains(searchQuery, ignoreCase = true)
        }.filter {
            if (showInactive) !it.isActive else it.isActive // Show inactive or active based on toggle
        }

        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Spacer(modifier = Modifier.height(66.dp))

            Row(verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (showInactive) "Neaktivne rezervacije" else "Aktivne rezervacije",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold ,
                    modifier = Modifier.align(Alignment.CenterVertically) // Ensures the text stays aligned

                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(horizontalAlignment = Alignment.End)
                {
                    Switch(

                        checked = showInactive,
                        onCheckedChange = { showInactive = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Gray, // Fully green thumb when active
                            uncheckedThumbColor = Color.White, // Gray thumb when inactive
                            checkedTrackColor = Color.LightGray ,// Green track when active
                            uncheckedTrackColor = Color(0xFF478707)// Light gray track when inactive
                        ),
                    )
                }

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
                        Text("Pretraži rezervaciju", color = Color.Gray)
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
                    ReservationItem (reservation = vehicle, onDelete = {
                        selectedVehicle = vehicle
                        showDialog = true
                    })
                    Spacer(modifier = Modifier.height(10.dp))
                }
                item {
                    Spacer(modifier = Modifier.height(16.dp))

                }
            }

            // Show the dialog
            if (showDialog) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    title = { Text("Obriši rezervaciju") },
                    text = { Text("Da li ste sigurni da želite da obrišete ovu rezervaciju?") },
                    confirmButton = {

                        TextButton(onClick = {

                            selectedVehicle?.let { vehicle ->
                                coroutineScope.launch {


                                    viewModel.deleteReservation(vehicle.reservationId)
                                    reservationList.value = reservationList.value.toMutableList().apply {
                                        removeIf { it.reservationId == vehicle.reservationId }
                                    }
                                    reservationList.value = reservationList.value.toMutableList().apply {
                                        removeIf { it.reservationId == vehicle.reservationId }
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


    @Composable fun ReservationItem(reservation: Reservation, onDelete: (Reservation) -> Unit) {

        val remainingTime = remember { mutableStateOf(calculateRemainingTime(reservation.endTime)) }
        LaunchedEffect(reservation.startTime, reservation.endTime, reservation.isActive) {
            if (reservation.isActive && !isFutureDate(reservation.startTime)) {
                while (true) {
                    val remaining = calculateRemainingTime(reservation.endTime)
                    remainingTime.value = remaining
                    if (remaining <= 0) {
                        reservation.isActive = false // Mark as inactive when time runs out
                        break // Exit loop when inactive
                    }
                    delay(1000L) // Update every second
                }
            }
        }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .alpha(if (reservation.isActive) 1f else 0.5f),
            shape = MaterialTheme.shapes.medium,
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),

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
                    Text(text = reservation.parkingName, fontSize = 16.sp, fontWeight = FontWeight.Bold)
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

                if (reservation.isActive && !isFutureDate(reservation.startTime)) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier
                            .padding(end = 8.dp)
                    ) {
                        Text(
                            text = "Ostalo vreme:",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = formatTime(remainingTime.value),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Blue
                        )
                    }
                }
                else{
                    if(reservation.isActive)
                        Text(
                            text = formatDateTime(reservation.startTime),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    IconButton(onClick = { onDelete(reservation) }) {
                        Icon(Icons.Default.Close, contentDescription = "Delete", tint = Color.Red)
                    }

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
fun formatDateTime(input: String): String {
    // Parse the input string into a LocalDateTime object
    val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
    val dateTime = LocalDateTime.parse(input, inputFormatter)

    // Format the LocalDateTime object into the desired output format
    val outputFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy - HH:mm")
    return dateTime.format(outputFormatter)
}
fun isFutureDate(date: String): Boolean {
    val formatter = DateTimeFormatter.ISO_DATE_TIME
    val parsedDate = LocalDateTime.parse(date, formatter)
    return parsedDate.isAfter(LocalDateTime.now())
}

fun calculateRemainingTime(endTime: String): Long {
    val formatter = DateTimeFormatter.ISO_DATE_TIME
    val endDateTime = LocalDateTime.parse(endTime, formatter)
        .atZone(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()
    val currentTime = System.currentTimeMillis()
    return maxOf(endDateTime - currentTime, 0) // Remaining time in milliseconds
}

fun formatTime(millis: Long): String {
    val seconds = (millis / 1000) % 60
    val minutes = (millis / (1000 * 60)) % 60
    val hours = (millis / (1000 * 60 * 60)) % 24
    val days = millis / (1000 * 60 * 60 * 24)
    return "${days}d ${hours}h ${minutes}m ${seconds}s"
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