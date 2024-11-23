package com.example.parkfinder.ui.booking

import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NO_HISTORY
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.MutableLiveData
import com.example.parkfinder.R
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingFullResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingResponse
import com.example.parkfinder.data.DTO.responses.parkingPlace.ParkingPlaceResponse
import com.example.parkfinder.data.DTO.responses.parkingPlaceStatus.ParkingPlaceStatusResponse
import com.example.parkfinder.ui.parkingDetails.ParkingDetailsActivity
import com.example.parkfinder.ui.parkingDetails.ParkingSpace
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.Free100
import com.example.parkfinder.ui.theme.Free50
import com.example.parkfinder.ui.theme.Gray100
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.ui.theme.Success100
import com.example.parkfinder.ui.theme.White100
import com.example.parkfinder.util.SessionManager

class BookingActivity : ComponentActivity() {
    val getFullDataAboutParkingResult: MutableLiveData<BaseResponse<ParkingFullResponse>> = MutableLiveData()
    private val viewModel by viewModels<BookingViewModel>()

    private var selectedCarItem by mutableStateOf<ParkingPlaceResponse?>(null)
    private var carsList by mutableStateOf<List<ParkingResponse>>(emptyList())
    private var choosenParkingPlace by mutableStateOf<ParkingPlaceResponse?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val parkingPlaceId = intent.getLongExtra("parkingPlaceId", -1L)
        this.viewModel.getParkingPlace(parkingPlaceId)

        this.viewModel.getDistanceBetweenPlaces("Nikole Pasica 20", "Srete Mladenovica")

        viewModel.googleMapsResult.observe(this) {
            when (it) {
                is BaseResponse.Loading -> {
                    showLoading()
                }

                is BaseResponse.Content -> {
                    stopLoading()

                    if(it.data != null)
                    {
                        showToast("Uspesno izracunata razdaljina!")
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

        viewModel.parkingPlaceResult.observe(this) {
            when (it) {
                is BaseResponse.Loading -> {
                    showLoading()
                }

                is BaseResponse.Content -> {
                    stopLoading()

                    if(it.data != null)
                    {
                        choosenParkingPlace = it.data.get(0)
                        showToast("Uspesno napravljena rezervacija!")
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

        viewModel.parkingPlaceResult.observe(this) {
            when (it) {
                is BaseResponse.Loading -> {
                    showLoading()
                }

                is BaseResponse.Content -> {
                    stopLoading()

                    if(it.data != null)
                    {
                        showToast("Uspesno dobijeni podaci o parking mestu!")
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
                BookingView(
                    navigateBack = { navigateBack() },
                    carsList = carsList,
                    selectedCarItem = selectedCarItem,
                    doReservation = { doReservation() },
                    choosenParkingPlace = choosenParkingPlace
                )
            }
        }
    }

    private fun navigateBack() {
        val intent = Intent(this, ParkingDetailsActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
        startActivity(intent)
    }

    fun doReservation() {
        val parkingPlaceId = intent.getLongExtra("parkingPlaceId", -1L)

        if (parkingPlaceId != -1L) {
            val token = SessionManager.getToken(this)
            val userId = SessionManager.getUserIdFromToken(token)

            viewModel.doReservation(userId, parkingPlaceId)
        }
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
}

@Composable
fun BookingView(
    navigateBack: () -> Unit,
    carsList: List<ParkingResponse>,
    selectedCarItem: ParkingPlaceResponse?,
    doReservation: () -> Unit,
    choosenParkingPlace: ParkingPlaceResponse?
) {
    Column {
        Header(navigateBack = navigateBack)

        ReservationDetails(
            carsList,
            selectedCarItem,
            doReservation,
            choosenParkingPlace
        )
    }
}

@Composable
fun Header(navigateBack: () -> Unit) {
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
            IconButton(onClick = { navigateBack() }) {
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
    carsList: List<ParkingResponse>,
    carItemSelected: ParkingPlaceResponse?,
    doReservation: () -> Unit,
    choosenParkingPlace: ParkingPlaceResponse?
)
{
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
                                "3.5km" + "/",
                                style = TextStyle(
                                    fontSize = 16.sp
                                )
                            )
                            Text(
                                "20min",
                                style = TextStyle(
                                    fontSize = 16.sp
                                )
                            )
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

                TimeSpace("20")

            }
        }

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Column(
            modifier = Modifier.height(450.dp)
        ) {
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
                        CarItem(carData = car)
                    }
                }
            }
        }

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 15.dp
                )
        ) {
            Button(
                onClick = doReservation,
//                enabled = carItemSelected != null,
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

@Composable
fun TimeSpace(
    time: String
) {

    var borderColor = Free100
    var backgroundColor = Free50

    Button(
        onClick = {},
        modifier = Modifier
            .width(110.dp)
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
                Text(
                    time,
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        color = Dark100
                    )
                )

                Spacer(
                    modifier = Modifier.width(10.dp)
                )

                Icon(
                    Icons.Default.AccessTime,
                    contentDescription = ""
                )
            }
        }
    }
}

@Composable
fun CarItem(carData: ParkingResponse) //ispraviti na Car
{
    var borderColor = Free100
    var backgroundColor = Free50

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
                painter = painterResource(R.drawable.parking),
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
                Text(text = "BMW", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Text(text = "KG-204-HK", color = Color.Gray)
            }


            RadioButton(
                onClick = {},
                colors = RadioButtonColors(
                    selectedColor = backgroundColor,
                    unselectedColor = borderColor,
                    disabledSelectedColor = Color.White,
                    disabledUnselectedColor = Color.Red
                ),
                selected = false,
                enabled = true,
                modifier = Modifier.scale(1.5f)
            )

        }
    }
    Spacer(
        modifier = Modifier.height(10.dp)
    )
}


@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ParkFinderTheme {
        BookingView(
            navigateBack = {},
            carsList = emptyList(),
            selectedCarItem = ParkingPlaceResponse(id = 1, name= "", floorNumber = 1, rate = 2.0, status = ParkingPlaceStatusResponse(id=1, name="")),
            doReservation = {},
            choosenParkingPlace = ParkingPlaceResponse(id = 1, name = "A1", floorNumber =  0, rate = 3.0, status = ParkingPlaceStatusResponse(id = 1, name = "FREE"))
        )
    }
}