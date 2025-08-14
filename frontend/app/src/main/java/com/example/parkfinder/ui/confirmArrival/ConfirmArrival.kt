package com.example.parkfinder.ui.confirmArrival

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.MutableLiveData
import androidx.navigation.NavHostController
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.parkfinder.NavTarget
import com.example.parkfinder.R
import com.example.parkfinder.data.DTO.requests.parkingPlace.UpdateRateParkingPlace
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingResponse
import com.example.parkfinder.data.DTO.responses.parkingPlace.ParkingPlaceResponse
import com.example.parkfinder.data.DTO.responses.parkingPlaceStatus.ParkingPlaceStatusResponse
import com.example.parkfinder.data.DTO.responses.reservation.ReservationDTO
import com.example.parkfinder.data.models.Car
import com.example.parkfinder.ui.notification.NotificationDialog
import com.example.parkfinder.ui.parkingDetails.ParkingSpace
import com.example.parkfinder.ui.rateParkingPlace.RateParkingPlaceView
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.Gray100
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.ui.theme.Success100
import com.example.parkfinder.ui.theme.White100
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.concurrent.atomic.LongAdder

@Composable
fun ConfirmArrivalActivity(
    navigator: NavHostController,
    getParkingResult: MutableLiveData<BaseResponse<ParkingResponse>>,
    getParkingPlaceResult: MutableLiveData<BaseResponse<ParkingPlaceResponse>>,
    getReservationResult: MutableLiveData<BaseResponse<ReservationDTO>>,
    updateParkingPlaceRateResult: MutableLiveData<BaseResponse<ParkingPlaceResponse>>,
    onUpdateRate: (Long, Float) -> Unit
){
    val getParkingState by getParkingResult.observeAsState(initial = null)
    val getParkingPlaceState by getParkingPlaceResult.observeAsState(initial = null)
    val getReservationState by getReservationResult.observeAsState(initial = null)
    val updateParkingPlaceRateState by updateParkingPlaceRateResult.observeAsState(initial = null)

    var parkingDetails by remember { mutableStateOf<ParkingResponse?>(null) }
    var parkingPlace by remember { mutableStateOf<ParkingPlaceResponse?>(null) }
    var reservation by remember { mutableStateOf<ReservationDTO?>(null) }

    val context = LocalContext.current

    LaunchedEffect(updateParkingPlaceRateState) {
        when (val state = updateParkingPlaceRateState) {
            is BaseResponse.Loading -> {
                showLoading()
            }

            is BaseResponse.Content -> {
                navigator.navigate(NavTarget.HomeActivity.label)
            }

            is BaseResponse.Error -> {
                processError(state.message, context)
            }
            else -> {
                stopLoading()
            }
        }
    }

    LaunchedEffect(getReservationState) {
        when (val state = getReservationState) {
            is BaseResponse.Loading -> {
                showLoading()
            }

            is BaseResponse.Content -> {
                reservation = state.data?.get(0)
                stopLoading()
            }

            is BaseResponse.Error -> {
                processError(state.message, context)
            }
            else -> {
                stopLoading()
            }
        }
    }

    LaunchedEffect(getParkingState) {
        when (val state = getParkingState) {
            is BaseResponse.Loading -> {
                showLoading()
            }

            is BaseResponse.Content -> {
                parkingDetails = state.data?.get(0)
                stopLoading()
            }

            is BaseResponse.Error -> {
                processError(state.message, context)
            }
            else -> {
                stopLoading()
            }
        }
    }

    LaunchedEffect(getParkingPlaceState) {
        when (val state = getParkingPlaceState) {
            is BaseResponse.Loading -> {
                showLoading()
            }

            is BaseResponse.Content -> {
                parkingPlace = state.data?.get(0)
                stopLoading()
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
        parkingDetails?.let {
            parkingPlace?.let { it1 ->
                reservation?.let { it2 ->
                    ConfirmArrivalView(
                        parkingDetails = it,
                        parkingPlace = it1,
                        reservation = it2,
                        navigator = navigator,
                        onUpdateRate = onUpdateRate
                    )
                }
            }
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

fun parseDateTime(input: String): LocalDateTime {
    val possibleFormats = listOf(
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSS"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS"),

        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"),

        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),

        DateTimeFormatter.ofPattern("yyyy-MM-dd"),

        DateTimeFormatter.ISO_LOCAL_DATE_TIME,
        DateTimeFormatter.ISO_OFFSET_DATE_TIME,
        DateTimeFormatter.ISO_ZONED_DATE_TIME,

        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX"),
    )

    for (formatter in possibleFormats) {
        try {
            return LocalDateTime.parse(input, formatter)
        } catch (_: Exception) { }
    }
    throw IllegalArgumentException("Nepoznat format datuma: $input")
}

@Composable
fun ConfirmArrivalView(
    parkingDetails: ParkingResponse,
    parkingPlace: ParkingPlaceResponse,
    reservation: ReservationDTO,
    onUpdateRate: (Long, Float) -> Unit,
    navigator: NavHostController
) {
    Column(
        modifier = Modifier
    ) {
        Header(navigator = navigator)

        Details(
            parkingDetails = parkingDetails,
            parkingPlace = parkingPlace,
            reservation = reservation,
            onUpdateRate = onUpdateRate,
            navigator = navigator
        )
    }
}

@Composable
private fun Header(navigator: NavHostController) {
    Box {
        Column {
            IconButton(onClick = { navigator.navigate(NavTarget.NavigationActivity.label) }) { /////// da li uopste treba da postoji back?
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
}

@Composable
fun Details(
    parkingDetails: ParkingResponse,
    parkingPlace: ParkingPlaceResponse,
    reservation: ReservationDTO,
    onUpdateRate: (Long, Float) -> Unit,
    navigator: NavHostController
) {

    var rating by remember { mutableStateOf(1f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = 15.dp
            )
    ) {
        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(8.dp))
        ) {
            Image(
                painter = painterResource(R.drawable.parking),
                contentDescription = "Parking image",
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.matchParentSize()
            )
        }

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Text(
            parkingDetails.name,
            style = TextStyle(
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            ),
            modifier = Modifier
                .padding(vertical = 10.dp)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.LocationOn,
                contentDescription = "")

            Spacer(
                modifier = Modifier.width(10.dp)
            )

            Text(
                parkingDetails.address,
                style = TextStyle(
                    fontSize = 16.sp
                )
            )
        }

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Text(
            "Trajanje rezervacije",
            style = TextStyle(
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            ),
            modifier = Modifier
                .padding(vertical = 10.dp)
        )

        val start = parseDateTime(reservation.startTime)
        val end = parseDateTime(reservation.endTime)

        val durationMillis = Duration.between(start, end).toMillis()
        LiveReservationProgress(
            totalTimeMillis = durationMillis, // 15 minuta
            navigator = navigator
        )

        Spacer(
            modifier = Modifier.height(50.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 5.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Ocenite parking mesto",
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Accent100
                ),
                modifier = Modifier
            )
        }

        //parking place

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 30.dp),
            contentAlignment = Alignment.Center
        ) {
            ParkingSpace(
                name = parkingPlace.name + " - " + "Nivo " + parkingPlace.floorNumber,
                status = parkingPlace.status,
                numOfStars = parkingPlace.rate,
                onSelect = { }
            )
        }

        // rate
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            StarRatingBar(
                maxStars = 5,
                rating = rating,
                onRatingChanged = {
                    rating = it
                }
            )
        }

        // confirm button
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .padding(top = 90.dp),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = { onUpdateRate(parkingPlace.id, rating) },
                enabled = true,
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
                Text("OCENI I ZAVRŠI REZERVACIJU",
                    style = TextStyle(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
fun ReservationProgressBar(
    totalTimeMillis: Long,
    timeLeftMillis: Long
) {
    val progress = (timeLeftMillis.toFloat() / totalTimeMillis.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50)),
            color = Accent100,
            trackColor = Gray100,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Preostalo: ${timeLeftMillis / 1000 / 60} min",
            style = TextStyle(
                fontSize = 16.sp
            )
        )
    }
}

@Composable
fun LiveReservationProgress(
    totalTimeMillis: Long,
    navigator: NavHostController
) {
    var timeLeft by remember { mutableStateOf(totalTimeMillis) }
    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (timeLeft > 0) {
            kotlinx.coroutines.delay(1000) // svake sekunde smanjuj
            timeLeft -= 1000
        }
        showDialog = true
    }

    ReservationProgressBar(
        totalTimeMillis = totalTimeMillis,
        timeLeftMillis = timeLeft
    )

    if (showDialog) {
        NotificationDialog(
            message = "Isteklo je vreme Vaše rezervacije.",
            onDismiss = {
                showDialog = false
                navigator.navigate(NavTarget.HomeActivity.label)
            }
        )
    }
}

@Composable
fun StarRatingBar(
    maxStars: Int = 5,
    rating: Float,
    onRatingChanged: (Float) -> Unit
) {
    val density = LocalDensity.current.density
    val starSize = (20f * density).dp
    val starSpacing = (3f * density).dp

    Row(
        modifier = Modifier.selectableGroup(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..maxStars) {
            val isSelected = i <= rating
            val icon = if (isSelected) Icons.Filled.Star else Icons.Default.Star
            val iconTintColor = if (isSelected) Color(0xFFFFC700) else Gray100
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTintColor,
                modifier = Modifier
                    .selectable(
                        selected = isSelected,
                        onClick = {
                            onRatingChanged(i.toFloat())
                        }
                    )
                    .width(starSize).height(starSize)
            )

            if (i < maxStars) {
                Spacer(modifier = Modifier.width(starSpacing))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ParkFinderTheme {
        val context = LocalContext.current
        var parkingDetails = ParkingResponse(
            id = 1,
            numberOfFloors = 2,
            name = "Javna garaža",
            imageUrl = "",
            latitude = 1.2,
            longitude = 2.2,
            closingTime = Date(),
            openingTime = Date(),
            address = "Kneza Miloša 3, Kragujevac"
        )

        var parkingPlace = ParkingPlaceResponse(
            id = 1,
            name = "A1",
            rate = 4.3,
            status = ParkingPlaceStatusResponse(
                id = 1,
                name = "Free"
            ),
            floorNumber = 1
        )

        var reservationDTO = ReservationDTO(
            startTime = "2025-08-11 16:42:56.000000",
            endTime = "2025-08-11 16:47:56.000000",
            reservationId = 1,
            parkingAdress = "",
            parkingName = "",
            imageUrl = "",
            parkingId = 1,
            numOfFreePlaces = 1,
            isActive = false,
            parkingPlaceId = 1
        )


    }
}