package com.example.parkfinder.ui.reservationList

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.MutableLiveData
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.parkfinder.NavTarget
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.reservation.ReservationDTO
import com.example.parkfinder.data.DTO.responses.reservation.ReservationsByUserIdResponse
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.ParkFinderTheme
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun ReservationListActivity(
    navigator: NavHostController,
    reservationResult: MutableLiveData<BaseResponse<ReservationsByUserIdResponse>>,
    onDelete: (Long) -> Unit,
    deleteReservationResult: MutableLiveData<BaseResponse<ReservationsByUserIdResponse>>
) {
    val reservationState by reservationResult.observeAsState(initial = null)
    val deleteReservationState by deleteReservationResult.observeAsState(initial = null)

    val reservationList = remember { mutableStateOf(mutableListOf<ReservationDTO>()) }
    var selectedVehicle by remember { mutableStateOf<ReservationDTO?>(null) }

    LaunchedEffect(reservationState) {
        when (val state = reservationState) {
            is BaseResponse.Content -> {
                Log.d("TAGDA",state.data.toString())
                state.data?.forEach { reservation ->
                    Log.d("222",reservation.parkingName)
                    reservationList.value = reservationList.value.toMutableList().apply {
                        add(
                            ReservationDTO(
                                reservationId = reservation.reservationId,
                                parkingAdress = reservation.parkingAdress,
                                parkingName = reservation.parkingName,
                                imageUrl = reservation.imageUrl,
                                numOfFreePlaces = reservation.numOfFreePlaces,
                                isActive = reservation.isActive,
                                startTime = reservation.startTime,
                                endTime = reservation.endTime,
                                parkingId = reservation.parkingId,
                                parkingPlaceId = reservation.parkingPlaceId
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
                        sortWith(compareByDescending<ReservationDTO> { it.isActive }
                            .thenByDescending { calculateRemainingTime(it.endTime) > 0 } // Active counters first
                            .thenByDescending { it.startTime }) // Sort by start time as a fallback
                    }
                }
            }

            is BaseResponse.Error -> {
                println("Error: ${state.message}")
            }

            is BaseResponse.Loading -> {
                println("Loading...")
            }

            else -> {
                stopLoading()
            }
        }
    }

    LaunchedEffect(deleteReservationState) {
        when (val state = deleteReservationState) {
            is BaseResponse.Content -> {
                selectedVehicle?.let { vehicle ->
                    reservationList.value = reservationList.value.toMutableList().apply {
                        removeIf { it.reservationId == vehicle.reservationId }
                    }
                    reservationList.value = reservationList.value.toMutableList().apply {
                        removeIf { it.reservationId == vehicle.reservationId }
                    }
                }
            }

            is BaseResponse.Error -> {
                println("Error: ${state.message}")
            }

            is BaseResponse.Loading -> {
                println("Loading...")
            }

            else -> {
                stopLoading()
            }
        }
    }


    ParkFinderTheme {
        Header(navigator = navigator )
        ResScreen(
            vehicles = reservationList.value,
            onDelete = { id -> onDelete( id ) },
            changeSelectedVehicle = { selectedVehicle = it },
            selectedVehicle = selectedVehicle
        )
    }
}

private fun stopLoading() {
    //vidljivost progress bar-a = View.GONE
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
 fun ResScreen(
    vehicles: List<ReservationDTO>,
    onDelete: (Long) -> Unit,
    changeSelectedVehicle: (ReservationDTO?) -> Unit,
    selectedVehicle: ReservationDTO?
) {
    var showDialog by remember { mutableStateOf(false) }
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
                    changeSelectedVehicle(vehicle)
                    showDialog = true
                })
                Spacer(modifier = Modifier.height(10.dp))
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))

            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Obriši rezervaciju") },
                text = { Text("Da li ste sigurni da želite da obrišete ovu rezervaciju?") },
                confirmButton = {

                    TextButton(onClick = {

                        selectedVehicle?.let { vehicle ->
                                onDelete(vehicle.reservationId)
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


@Composable fun ReservationItem(reservation: ReservationDTO, onDelete: (Long) -> Unit) {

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
                IconButton(onClick = { onDelete(reservation.reservationId) }) {
                    Icon(Icons.Default.Close, contentDescription = "Delete", tint = Color.Red)
                }

            }
        }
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