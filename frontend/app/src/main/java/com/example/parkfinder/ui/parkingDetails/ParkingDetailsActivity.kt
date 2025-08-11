package com.example.parkfinder.ui.parkingDetails

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.MutableLiveData
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.parkfinder.NavTarget
import com.example.parkfinder.R
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingFullResponse
import com.example.parkfinder.data.DTO.responses.parkingPlace.ParkingPlaceResponse
import com.example.parkfinder.data.DTO.responses.parkingPlaceStatus.ParkingPlaceStatusResponse
import com.example.parkfinder.data.models.ParkingPlace
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.Error100
import com.example.parkfinder.ui.theme.Free100
import com.example.parkfinder.ui.theme.Free50
import com.example.parkfinder.ui.theme.Gray100
import com.example.parkfinder.ui.theme.Gray30
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.ui.theme.Repair100
import com.example.parkfinder.ui.theme.Repair50
import com.example.parkfinder.ui.theme.Reserved100
import com.example.parkfinder.ui.theme.Reserved50
import com.example.parkfinder.ui.theme.Success100
import com.example.parkfinder.ui.theme.Taken100
import com.example.parkfinder.ui.theme.Taken50
import com.example.parkfinder.ui.theme.Warning100
import com.example.parkfinder.ui.theme.White100
import com.example.parkfinder.ui.theme.errorLight
import com.example.parkfinder.util.Availability
import com.example.parkfinder.util.SessionManager
import java.text.SimpleDateFormat
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

@Composable
fun ParkingDetailsActivity(
    navigator: NavHostController,
    getFullDataAboutParkingResult: MutableLiveData<BaseResponse<ParkingFullResponse>>,
    parkingId: Long?,
    parkingPlace: ParkingPlace?
) {
    val getFullDataAboutParkingState by getFullDataAboutParkingResult.observeAsState(initial = null)

    var parkingDetails by remember { mutableStateOf<ParkingFullResponse?>(null) }
    var selectedParkingPlace by remember { mutableStateOf<ParkingPlaceResponse?>(null) }

    val context = LocalContext.current

    LaunchedEffect(getFullDataAboutParkingState) {
        when (val state = getFullDataAboutParkingState) {
            is BaseResponse.Loading -> {
                showLoading()
            }

            is BaseResponse.Content -> {
                parkingDetails = state.data?.get(0)
                SessionManager.saveString(context, "destLatLng", state.data?.get(0)?.latitude.toString() + "," + state.data?.get(0)?.longitude.toString())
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
        parkingDetails?.let { ParkingDetailsView(
            parkingDetails = it,
            onSelect = { parkingSpace -> selectedParkingPlace = parkingSpace},
            parkingPlaceSelected = selectedParkingPlace,
            parkingId = parkingId,
            navigator = navigator,
            parkingPlace = parkingPlace
        ) }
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
fun ParkingDetailsView(
    parkingDetails: ParkingFullResponse,
    onSelect: (ParkingPlaceResponse) -> Unit,
    parkingPlaceSelected: ParkingPlaceResponse?,
    parkingId: Long?,
    navigator: NavHostController,
    parkingPlace: ParkingPlace?
) {

    val floorPosition = remember {
        mutableStateOf(0)
    }

    val mutableParkingPlaces = parkingDetails.parkingPlaces.toMutableList()

    parkingPlace?.let {
        val index = mutableParkingPlaces.indexOfFirst { place -> place.id == it.id }

        if (index != -1) {
            mutableParkingPlaces[index] = mutableParkingPlaces[index].copy(
                name = it.name,
                floorNumber = it.floorNumber,
                rate = it.rate,
                status = ParkingPlaceStatusResponse(
                    id = it.statusId,
                    name = Availability.FREE.ordinal.toString()
                )
            )

            if (parkingPlace.statusId == Availability.FREE.value)
            {
                parkingDetails.numberOfFreePlaces = parkingDetails.numberOfFreePlaces?.plus(1)
            }
            else
            {
                parkingDetails.numberOfFreePlaces = parkingDetails.numberOfFreePlaces?.minus(1)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Header( navigator = navigator )

        Details(
            parkingDetails = parkingDetails,
            onFloorChange = { selectedFloor -> floorPosition.value = selectedFloor },
            currentFloor = floorPosition.value,
            numOfFloors = parkingDetails.numberOfFloors.toInt() )

        ParkingSpaces(
            parkingPlaces = mutableParkingPlaces,
            currentFloor = floorPosition.value,
            onSelect = onSelect,
            parkingPlaceSelected = parkingPlaceSelected,
            parkingId = parkingId,
            navigator = navigator
        )
    }
}

@Composable
private fun Header( navigator: NavHostController ) {
    Box {
        Column {
            IconButton(onClick = { navigator.navigate(NavTarget.ParkingSearchActivity.label) }) {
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
    parkingDetails: ParkingFullResponse,
    onFloorChange: (Int) -> Unit,
    currentFloor: Int,
    numOfFloors: Int) {

    val availabilityColor = when {
        parkingDetails.numberOfFreePlaces!! > 5 -> Success100   // puno slobodnih mesta
        parkingDetails.numberOfFreePlaces!! > 0 -> Warning100   // nekoliko mesta
        else -> Error100                                       // nema mesta
    }

    val now = Date()

    // Formatter za HH:mm format
    val timeFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())
    val formattedOpening = timeFormatter.format(parkingDetails.openingTime)
    val formattedClosing = timeFormatter.format(parkingDetails.closingTime)

    // Pretvori u LocalTime zbog poređenja
    val openingLocalTime = parkingDetails.openingTime.toInstant()
        .atZone(ZoneId.systemDefault())
        .toLocalTime()
    val closingLocalTime = parkingDetails.closingTime.toInstant()
        .atZone(ZoneId.systemDefault())
        .toLocalTime()
    val nowLocalTime = now.toInstant()
        .atZone(ZoneId.systemDefault())
        .toLocalTime()

    // Provera da li je otvoren (uz podršku rada preko ponoći)
    val isOpen = if (closingLocalTime.isAfter(openingLocalTime)) {
        nowLocalTime.isAfter(openingLocalTime) && nowLocalTime.isBefore(closingLocalTime)
    } else {
        nowLocalTime.isAfter(openingLocalTime) || nowLocalTime.isBefore(closingLocalTime)
    }

    val displayText = if (isOpen) {
        "Otvoreno • $formattedOpening - $formattedClosing"
    } else {
        "Zatvoreno • $formattedOpening - $formattedClosing"
    }

    val timeColor = when {
        isOpen -> Success100
        else -> Error100
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 15.dp
            )
    ) {
        Text(
            parkingDetails.name,
            style = TextStyle(
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

//        Box(
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(150.dp)
//                .clip(RoundedCornerShape(8.dp))
//        ) {
//            Image(
//                painter = rememberAsyncImagePainter(parkingDetails.imageUrl),
//                contentDescription = "Parking image",
//                contentScale = ContentScale.FillWidth,
//                modifier = Modifier.matchParentSize()
//            )
//        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f) // 16:9 proporcija
                .clip(RoundedCornerShape(8.dp))
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data("https://i.ibb.co/m8WjwQn/parking.png")
                    .crossfade(true) // fade-in efekat
                    .build(),
                placeholder = painterResource(R.drawable.parking),
                error = painterResource(R.drawable.parking),
                contentDescription = "Parking image",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(
            modifier = Modifier.height(10.dp)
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

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.AccessTime,
                contentDescription = "",
                tint = timeColor
            )

            Spacer(
                modifier = Modifier.width(10.dp)
            )

            Text(
                displayText,
                style = TextStyle(
                    fontSize = 16.sp,
                    color = timeColor
                )
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.DirectionsCar,
                contentDescription = "",
                tint = availabilityColor
            )

            Spacer(
                modifier = Modifier.width(10.dp)
            )

            Text(
                "Broj slobodnih mesta: " + parkingDetails.numberOfFreePlaces.toString(),
                style = TextStyle(
                    fontSize = 16.sp,
                    color = availabilityColor
                )
            )
        }

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            )
            {
                Row(
                    modifier = Modifier
                        .width(150.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .height(30.dp)
                            .width(30.dp),
                        color = Free50,
                        shape = RoundedCornerShape(10.dp)
                    ) {}

                    Text(
                        text = "Slobodno",
                        modifier = Modifier
                            .padding(8.dp),
                        style = TextStyle(
                            color = Dark100,
                            textAlign = TextAlign.Center
                        )
                    )
                }

                Row(
                    modifier = Modifier
                        .width(150.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .height(30.dp)
                            .width(30.dp),
                        color = Reserved50,
                        shape = RoundedCornerShape(10.dp)
                    ) {}

                    Text(
                        text = "Rezervisano",
                        modifier = Modifier
                            .padding(8.dp),
                        style = TextStyle(
                            color = Dark100,
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            )
            {
                Row(
                    modifier = Modifier
                        .width(150.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .height(30.dp)
                            .width(30.dp),
                        color = Taken50,
                        shape = RoundedCornerShape(10.dp)
                    ) {}

                    Text(
                        text = "Zauzeto",
                        modifier = Modifier
                            .padding(8.dp),
                        style = TextStyle(
                            color = Dark100,
                            textAlign = TextAlign.Center
                        )
                    )
                }

                Row(
                    modifier = Modifier
                        .width(150.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .height(30.dp)
                            .width(30.dp),
                        color = Repair50,
                        shape = RoundedCornerShape(10.dp)
                    ) {}

                    Text(
                        text = "Održavanje",
                        modifier = Modifier
                            .padding(8.dp),
                        style = TextStyle(
                            color = Dark100,
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }
        }

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        FloorDropDown(
            onFloorChange = onFloorChange,
            currentFloor = currentFloor,
            numOfFloors = numOfFloors)

        Spacer(
            modifier = Modifier.height(10.dp)
        )
    }
}

@Composable
fun FloorDropDown(
    onFloorChange: (Int) -> Unit,
    currentFloor: Int,
    numOfFloors: Int) {

    val isDropDownExpanded = remember {
        mutableStateOf(false)
    }

    val floors = List(numOfFloors + 1) { it }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Box {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable {
                        isDropDownExpanded.value = true
                    }
                    .background(
                        color = Gray30,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(
                        horizontal = 10.dp,
                        vertical = 5.dp
                    )
            ) {
                Text(text = "Nivo " + currentFloor) //floors[itemPosition.value]
                Icon(
                    Icons.Default.ArrowDropDown,
                    contentDescription = "")
            }

            DropdownMenu(
                expanded = isDropDownExpanded.value,
                onDismissRequest = {
                    isDropDownExpanded.value = false
                }) {
                floors.forEachIndexed { index, floor ->
                    DropdownMenuItem(text = {
                        Text(text = "Nivo " + floor)
                    },
                        onClick = {
                            isDropDownExpanded.value = false
                            onFloorChange(index)
                        })
                }
            }
        }
    }
}

@Composable
fun ParkingSpaces(
    parkingPlaces: List<ParkingPlaceResponse>,
    currentFloor: Int,
    onSelect: (ParkingPlaceResponse) -> Unit,
    parkingPlaceSelected: ParkingPlaceResponse?,
    parkingId: Long?,
    navigator: NavHostController
) {

//    val mutableParkingPlaces = parkingPlaces.toMutableList()
//
//    parkingPlace?.let {
//        val index = mutableParkingPlaces.indexOfFirst { place -> place.id == it.id }
//
//        if (index != -1) {
//            mutableParkingPlaces[index] = mutableParkingPlaces[index].copy(
//                name = it.name,
//                floorNumber = it.floorNumber,
//                rate = it.rate,
//                status = ParkingPlaceStatusResponse(
//                    id = it.statusId,
//                    name = Availability.FREE.ordinal.toString()
//                )
//            )
//        }
//    }

    val sortedParkingPlaces = parkingPlaces.sortedWith(compareBy(
        { it.name[0] }, // Sortiraj po slovnom delu
        { it.name.substring(1).toInt() } // Sortiraj po numeričkom delu
    ))

    Column(
        modifier = Modifier
            .fillMaxSize()
    ){
        if(parkingPlaces.isNotEmpty())
        {
            Text(
                "Ulaz",
                modifier = Modifier
                    .fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = TextStyle(
                    color = Gray30
                )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 25.dp
                    ),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .padding(
                            top = 20.dp
                        )
                ){
                    sortedParkingPlaces
                        .drop(currentFloor * 10)
                        .take(5)
                        .forEach { parkingPlace ->
                            ParkingSpace(
                                name = parkingPlace.name,
                                status = parkingPlace.status,
                                numOfStars = parkingPlace.rate,
                                onSelect = { onSelect(parkingPlace) }
                            )
                        }
                }

                Column(
                    modifier = Modifier
                        .width(50.dp)
                        .height(450.dp)
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        onDraw = {
                            val canvasWidth = size.width
                            val canvasHeight = size.height

                            drawLine(
                                start = Offset(x = canvasWidth / 2, y = 0.dp.toPx()),
                                end = Offset(x = canvasWidth / 2, y = 500.dp.toPx()),
                                color = Gray30,
                                strokeWidth = 3.dp.toPx(), // instead of 5.dp.toPx() , you can also pass 5f
                                cap = StrokeCap.Round
                            )
                        }
                    )
                }

                Column(
                    modifier = Modifier
                        .padding(
                            top = 20.dp
                        )
                ) {
                    sortedParkingPlaces
                        .drop(currentFloor * 10 + 5)
                        .take(5)
                        .forEach { parkingPlace ->
                            ParkingSpace(
                                name = parkingPlace.name,
                                status = parkingPlace.status,
                                numOfStars = parkingPlace.rate,
                                onSelect = { onSelect(parkingPlace) }
                            )
                        }
                }
            }

            Text(
                "Izlaz",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                textAlign = TextAlign.Center,
                style = TextStyle(
                    color = Gray30
                )
            )
        }
        else
        {
            Text(
                "Nema parking mesta za prikaz.",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                textAlign = TextAlign.Center,
                style = TextStyle(
                    color = Gray30
                )
            )

            Spacer(
                modifier = Modifier.height(290.dp)
            )
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 15.dp
                )
        ) {
            Button(
                onClick = { navigator.navigate(NavTarget.BookingActivity.label + "/" + parkingPlaceSelected?.id + "/" + parkingId) },
                enabled = parkingPlaceSelected != null,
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
                    text = if (parkingPlaceSelected != null)
                            "REZERVŠI " + parkingPlaceSelected.name
                        else "ODABERI PARKING",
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

@Composable
fun ParkingSpace(
    name: String,
    status: ParkingPlaceStatusResponse,
    numOfStars: Number,
    onSelect: () -> Unit) {

    var borderColor = Free100
    var backgroundColor = Free50

    if(status.id == Availability.TAKEN.value) {
        Log.d("STATTUUUUUUUUUUUUUUUUUUUUUUUS", status.id.toInt().toString())
        Log.d("ENUUUUUUUUUUUUUUUUUUUUUUUUUUUUM", Availability.TAKEN.ordinal.toString())
        borderColor = Taken100
        backgroundColor = Taken50
    }
    else if(status.id == Availability.REPAIR.value) {
        borderColor = Repair100
        backgroundColor = Repair50
    }
    else if(status.id == Availability.RESERVED.value) {
        borderColor = Reserved100
        backgroundColor = Reserved50
    }

    var rating = numOfStars.toFloat();

    Button(
        onClick = onSelect,
        enabled = status.id == Availability.FREE.value,
        modifier = Modifier
            .width(140.dp)
            .height(90.dp)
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
       shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                name,
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    color = Dark100
                )
            )

            StarRatingBar(
                maxStars = 5,
                rating = rating
            )
        }
    }

    Spacer(
        modifier = Modifier.height(10.dp)
    )
}

@Composable
fun StarRatingBar(
    maxStars: Int = 5,
    rating: Float
) {
    val starSize = 15.dp
    val starSpacing = 3.dp

    Row(
        modifier = Modifier.selectableGroup(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..maxStars) {
            val isSelected = i <= rating
            val icon = if (isSelected) Icons.Filled.Star else Icons.Default.Star
            val iconTintColor = if (isSelected) Dark100 else White100

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTintColor,
                modifier = Modifier
                    .width(starSize)
                    .height(starSize)
            )

            if (i < maxStars) {
                Spacer(modifier = Modifier.width(starSpacing))
            }
        }
    }
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
fun GreetingPreview() {
    ParkFinderTheme {
        var parkingDetails = ParkingFullResponse(
            name = "Javna garaža",
            parkingPlaces = emptyList(),
            openingTime = Date(),
            closingTime = Date(),
            address = "Kneza Milosa 3, Kragujevac",
            latitude = 1.2,
            imageUrl = "",
            longitude =  4.3,
            numberOfFloors = 5,
            numberOfFreePlaces = 2
        )

        var parkingPlace = ParkingPlaceResponse(id = 1, name = "A1", floorNumber =  0, rate = 3.0, status = ParkingPlaceStatusResponse(id = 1, name = "FREE"))

        ParkingDetailsView(
            parkingDetails = parkingDetails,
            onSelect = { },
            parkingPlaceSelected = parkingPlace,
            navigator = NavHostController(LocalContext.current),
            parkingId = 1,
            parkingPlace = null
        )
    }
}