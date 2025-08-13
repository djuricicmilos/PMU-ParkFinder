package com.example.parkfinder.ui.booking

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import com.example.parkfinder.data.DTO.responses.car.GetCarByUserIdResponse
import com.example.parkfinder.data.DTO.responses.googleMaps.Distance
import com.example.parkfinder.data.DTO.responses.googleMaps.DistanceMatrix
import com.example.parkfinder.data.DTO.responses.googleMaps.Duration
import com.example.parkfinder.data.DTO.responses.googleMaps.GeocodingReverseResult
import com.example.parkfinder.data.DTO.responses.parkingPlace.ParkingPlaceResponse
import com.example.parkfinder.data.DTO.responses.parkingPlaceStatus.ParkingPlaceStatusResponse
import com.example.parkfinder.data.models.Reservation
import com.example.parkfinder.ui.notification.NotificationDialog
import com.example.parkfinder.ui.parkingDetails.ParkingSpace
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.Free100
import com.example.parkfinder.ui.theme.Free50
import com.example.parkfinder.ui.theme.Gray100
import com.example.parkfinder.ui.theme.Gray30
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.ui.theme.Success100
import com.example.parkfinder.ui.theme.White100
import com.example.parkfinder.util.Availability
import com.example.parkfinder.util.SessionManager
import java.util.Calendar


@Composable
fun BookingActivity(
    navigator: NavHostController,
    googleMapsResult: MutableLiveData<BaseResponse<DistanceMatrix>>,
    parkingPlaceResult: MutableLiveData<BaseResponse<ParkingPlaceResponse>>,
    reservationResult: MutableLiveData<BaseResponse<Reservation>>,
    carResult: MutableLiveData<BaseResponse<GetCarByUserIdResponse>>,
    geocodingReverseResult: MutableLiveData<BaseResponse<GeocodingReverseResult>>,
    doReservation: () -> Unit,
    saveSelectedCar: (GetCarByUserIdResponse) -> Unit,
    isSelectedCar: () -> Boolean,
    parkingId: Long,
    parkingPlace: MutableState<ParkingPlaceResponse?>
) {
    val googleMapsState by googleMapsResult.observeAsState(initial = null)
    val parkingPlaceState by parkingPlaceResult.observeAsState(initial = null)
    val reservationState by reservationResult.observeAsState(initial = null)
    val carState by carResult.observeAsState(initial = null)
    val geocodingReverseState by geocodingReverseResult.observeAsState(initial = null)

    var carsList by remember { mutableStateOf<List<GetCarByUserIdResponse>?>(null) }
    var chosenParkingPlace by remember { mutableStateOf<ParkingPlaceResponse?>(null) }
    var distanceMatrixValue by remember { mutableStateOf<DistanceMatrix?>(null) }

    val context = LocalContext.current

    LaunchedEffect(googleMapsState) {
        when (val state = googleMapsState) {
            is BaseResponse.Loading -> showLoading()
            is BaseResponse.Content -> {
                stopLoading()

                distanceMatrixValue = state.data?.get(0)

                distanceMatrixValue?.duration?.text?.let { addTimeToCurrentTime(it) }
                    ?.let { SessionManager.saveString(context, "reservationDuration", it) }
            }
            is BaseResponse.Error -> {
                processError(state.message, context)
            }
            else -> {
                stopLoading()
            }
        }
    }

    LaunchedEffect(geocodingReverseState) {
        when (val state = geocodingReverseState) {
            is BaseResponse.Loading -> showLoading()
            is BaseResponse.Content -> {
                stopLoading()

                //mozda ce biti potrebno za navigaciju
                state.data?.get(0)
                    ?.let { SessionManager.saveString(context, "placeId", it.place_id) }
            }
            is BaseResponse.Error -> {
                processError(state.message, context)
            }
            else -> {
                stopLoading()
            }
        }
    }

    LaunchedEffect(parkingPlaceState) {
        when (val state = parkingPlaceState) {
            is BaseResponse.Loading -> showLoading()
            is BaseResponse.Content -> {
                stopLoading()
                chosenParkingPlace = state.data?.get(0)
                Log.d("PROMENA PARKING MESTA", chosenParkingPlace.toString())
            }
            is BaseResponse.Error -> {
                processError(state.message, context)
            }
            else -> {
                stopLoading()
            }
        }
    }

    LaunchedEffect(parkingPlace.value) {
        chosenParkingPlace = parkingPlace.value
        Log.d("PROMENA PARKING MESTA", chosenParkingPlace.toString())
    }

    LaunchedEffect(reservationState) {
        when (val state = reservationState) {
            is BaseResponse.Loading -> showLoading()
            is BaseResponse.Content -> {
                stopLoading()
                showToast("Uspesno kreirana rezervacija", context)
                navigator.navigate(NavTarget.NavigationActivity.label)
            }
            is BaseResponse.Error -> {
                processError(state.message, context)
            }
            else -> {
                stopLoading()
            }
        }
    }

    LaunchedEffect(carState) {
        when (val state = carState) {
            is BaseResponse.Loading -> showLoading()
            is BaseResponse.Content -> {
                stopLoading()
                carsList = state.data
            }
            is BaseResponse.Error -> {
                processError(state.message, context)
            }
            else -> {
                stopLoading()
            }
        }
    }

    ParkFinderTheme {
        carsList?.let {
            BookingView(
                navigator = navigator,
                carsList = it,
                saveSelectedCar = { car -> saveSelectedCar (car) },
                isSelectedCar = { isSelectedCar() },
                isChosenParkingPlaceFree = { chosenParkingPlace?.status?.id == Availability.FREE.value },
                doReservation = { doReservation() },
                choosenParkingPlace = chosenParkingPlace,
                distanceMatrixValue = distanceMatrixValue,
                parkingId = parkingId
            )
        }
    }
}

fun showLoading() {
    //vidljivost progress bar-a = View.VISIBLE
}

fun stopLoading() {
    //vidljivost progress bar-a = View.GONE
}

fun processError(msg: String?, context: Context) {
    showToast("Error:" + msg, context)
}

fun showToast(msg: String, context: Context) {
    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    Log.d("ERROR: ", msg)
}

@Composable
fun BookingView(
    navigator: NavHostController,
    carsList: List<GetCarByUserIdResponse>,
    saveSelectedCar: (GetCarByUserIdResponse) -> Unit,
    isSelectedCar: () -> Boolean,
    isChosenParkingPlaceFree: () -> Boolean,
    doReservation: () -> Unit,
    choosenParkingPlace: ParkingPlaceResponse?,
    distanceMatrixValue: DistanceMatrix?,
    parkingId: Long
) {
    if(!isChosenParkingPlaceFree())
        NotificationDialog("Parking mesto više nije dostupno!", onDismiss = { navigator.navigate(NavTarget.ParkingDetailsActivity.label + "/" + parkingId) })

    Column {
        Header(navigator = navigator, parkingId)

        ReservationDetails(
            carsList,
            saveSelectedCar,
            isSelectedCar,
            isChosenParkingPlaceFree,
            doReservation,
            choosenParkingPlace,
            distanceMatrixValue
        )
    }
}

@Composable
fun Header(navigator: NavHostController, parkingId: Long) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height(65.dp)
            .fillMaxWidth()
            .padding(top = 15.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navigator.navigate(NavTarget.ParkingDetailsActivity.label + "/" + parkingId) }) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = ""
                )
            }
            Spacer(modifier = Modifier.weight(1f))
        }

        Text(
            "Detalji rezervacije",
            color = Dark100,
            style = TextStyle(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp
            ),
            modifier = Modifier.align(Alignment.Center)
        )
    }

    Spacer(
        modifier = Modifier.height(20.dp)
    )
}

@Composable
fun ReservationDetails(
    carsList: List<GetCarByUserIdResponse>,
    saveSelectedCar: (GetCarByUserIdResponse) -> Unit,
    isSelectedCar: () -> Boolean,
    isChosenParkingPlaceFree: () -> Boolean,
    doReservation: () -> Unit,
    choosenParkingPlace: ParkingPlaceResponse?,
    distanceMatrixValue: DistanceMatrix?
)
{
    val isSelected = remember { mutableStateOf(false) }
    val time = distanceMatrixValue?.duration?.text?.let { addTimeToCurrentTime(it) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 15.dp
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Row {
                Column {
                    Text(
                        "Udaljenost",
                        style = TextStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.DirectionsCar,
                            contentDescription = "",
                            tint = Success100
                        )


                        Spacer(modifier = Modifier.width(10.dp))


                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                distanceMatrixValue?.distance?.text + " /",
                                style = TextStyle(
                                    fontSize = 16.sp
                                )
                            )
                            distanceMatrixValue?.duration?.text?.let {
                                Text(
                                    it,
                                    style = TextStyle(
                                        fontSize = 16.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Desni deo
            Box {
                choosenParkingPlace?.status?.let {
                        ParkingSpace(
                            name = choosenParkingPlace.name + " - " + "Nivo " + choosenParkingPlace.floorNumber,
                            status = it,
                            numOfStars = choosenParkingPlace.rate,
                            onSelect = { }
                        )
                }
            }
        }

        Column {
            Text(
                "Trajanje rezervacije",
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                TimeSpace("Sada")

                Spacer(modifier = Modifier.padding(end = 10.dp))

                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = ""
                )

                Spacer(modifier = Modifier.padding(end = 10.dp))

                TimeSpace(time)

            }
        }

        Spacer(
            modifier = Modifier.height(10.dp)
        )


        Text(
            "Izaberite vozilo",
            style = TextStyle(
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        )

        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp)
        ) {
            LazyColumn {
                items(carsList) { car ->
                    CarItem(
                        carData = car,
                        saveSelectedCar = saveSelectedCar
                    )
                }
            }
        }


        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 20.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Button(
                onClick = doReservation,
                enabled = isSelectedCar() && isChosenParkingPlaceFree(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(5.dp),
                colors = ButtonColors(
                    containerColor = Accent100,
                    contentColor = White100,
                    disabledContentColor = Dark100,
                    disabledContainerColor = Gray100
                )
            ) {
                Text(
                    text = "REZERVIŠI",
                    style = TextStyle(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )
    }
}

fun addTimeToCurrentTime(timeString: String): String {
    val calendar = Calendar.getInstance()

    // Split string na delove koji sadrže sate i minute
    val timeParts = timeString.split(" ")

    var hoursToAdd = 0
    var minutesToAdd = 0

    // Prolazimo kroz delove i dodeljujemo sate i minute
    for (i in timeParts.indices) {
        when {
            timeParts[i].contains("hour", ignoreCase = true) -> {
                hoursToAdd = timeParts[i - 1].toIntOrNull() ?: 0
            }
            timeParts[i].contains("hours", ignoreCase = true) -> {
                hoursToAdd = timeParts[i - 1].toIntOrNull() ?: 0
            }
            timeParts[i].contains("min", ignoreCase = true) -> {
                minutesToAdd = timeParts[i - 1].toIntOrNull() ?: 0
            }
            timeParts[i].contains("mins", ignoreCase = true) -> {
                minutesToAdd = timeParts[i - 1].toIntOrNull() ?: 0
            }
        }
    }

    // Dodaj sate i minute na trenutno vreme
    calendar.add(Calendar.HOUR_OF_DAY, hoursToAdd)
    calendar.add(Calendar.MINUTE, minutesToAdd + 15 )

    // Formatiraj novo vreme u string
    val hours = calendar.get(Calendar.HOUR_OF_DAY)
    val minutes = calendar.get(Calendar.MINUTE)

    // Vratiti formatirani string u HH:mm formatu
    return String.format("%02d:%02d", hours, minutes)
}

@Composable
fun TimeSpace(
    time: String?
) {

    var borderColor = Free100
    var backgroundColor = Free50

    Button(
        onClick = {},
        modifier = Modifier
            .width(120.dp)
            .height(50.dp)
            .border(
                color = borderColor,
                width = 3.dp,
                shape = RoundedCornerShape(8.dp)
            ),
        colors = ButtonColors(
            containerColor = backgroundColor,
            contentColor = White100,
            disabledContainerColor = backgroundColor,
            disabledContentColor = White100
        ),
        contentPadding = PaddingValues(horizontal = 20.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (time != null) {
                    Text(
                        time,
                        style = TextStyle(
                            fontWeight = FontWeight.Bold,
                            color = Dark100
                        )
                    )
                }

                Spacer(
                    modifier = Modifier.width(5.dp)
                )

                Icon(
                    Icons.Default.AccessTime,
                    contentDescription = "",
                    modifier = Modifier
                        .size(30.dp)
                )
            }
        }
    }
}

fun parsePlateNumber(plateNumber: String): String {
    val regex = Regex("^[A-Z]{2}\\d{3,4}[A-Z]{2}\$")
    if (regex.matches(plateNumber)) {
        val cityCode = plateNumber.substring(0, 2)
        val numbers = plateNumber.substring(2, plateNumber.length - 2)
        val letters = plateNumber.substring(plateNumber.length - 2)

        return "$cityCode - $numbers - $letters"
    } else {
        return plateNumber
    }
}

@Composable
fun CarItem(
    carData: GetCarByUserIdResponse,
    saveSelectedCar: (GetCarByUserIdResponse) -> Unit,
    modifier: Modifier = Modifier
) {
    var color = Free100
    val isSelected = remember { mutableStateOf(false) }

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
                    painter = rememberAsyncImagePainter(carData.imageUrl),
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
                        vertical = 15.dp,
                        horizontal = 15.dp
                    )
                    .width(160.dp)
            ) {
                Text(
                    carData.brand,
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                )

                Text(
                    parsePlateNumber(carData.plateNumber),
                    style = TextStyle(
                        color = Gray30
                    )
                )
            }

            RadioButton(
                onClick = {
                    isSelected.value = !isSelected.value
                    if(isSelected.value)
                    {
                        saveSelectedCar(carData)
                    }
                },
                colors = RadioButtonColors(
                    selectedColor = color,
                    unselectedColor = color,
                    disabledSelectedColor = Color.White,
                    disabledUnselectedColor = Color.Red
                ),
                selected = isSelected.value,
                enabled = true,
                modifier = Modifier.scale(1.5f)
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ParkFinderTheme {
        BookingView(
            navigator = NavHostController(LocalContext.current),
            carsList = emptyList(),
            saveSelectedCar = {},
            isSelectedCar = fun(): Boolean{ return false },
            isChosenParkingPlaceFree= fun(): Boolean{ return false },
            doReservation = {},
            choosenParkingPlace = ParkingPlaceResponse(id = 1, name = "A1", floorNumber =  0, rate = 3.0, status = ParkingPlaceStatusResponse(id = 1, name = "FREE")),
            distanceMatrixValue = DistanceMatrix(distance = Distance(text = "33 km", value = 33000), duration = Duration(text = "2 hours", value = 120), status = "OK"),
            parkingId = 1
        )
    }
}