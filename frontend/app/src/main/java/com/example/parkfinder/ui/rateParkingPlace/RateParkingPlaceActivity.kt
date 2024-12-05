package com.example.parkfinder.ui.rateParkingPlace

import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NO_HISTORY
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.parkfinder.R
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.googleMaps.Distance
import com.example.parkfinder.data.DTO.responses.googleMaps.DistanceMatrix
import com.example.parkfinder.data.DTO.responses.googleMaps.Duration
import com.example.parkfinder.data.DTO.responses.parking.ParkingFullResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingResponse
import com.example.parkfinder.data.DTO.responses.parkingPlace.ParkingPlaceResponse
import com.example.parkfinder.data.DTO.responses.parkingPlaceStatus.ParkingPlaceStatusResponse
import com.example.parkfinder.ui.booking.BookingActivity
import com.example.parkfinder.ui.booking.BookingView
import com.example.parkfinder.ui.parkingDetails.FloorDropDown
import com.example.parkfinder.ui.parkingDetails.ParkingDetailsView
import com.example.parkfinder.ui.parkingDetails.ParkingSpace
import com.example.parkfinder.ui.parkingDetails.ParkingSpaces
import com.example.parkfinder.ui.parkingSearch.ParkingSearchActivity
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.Error100
import com.example.parkfinder.ui.theme.Gray100
import com.example.parkfinder.ui.theme.Gray30
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.ui.theme.Success100
import com.example.parkfinder.ui.theme.White100
import java.util.Date

class RateParkingPlaceActivity : ComponentActivity(){
    private val viewModel by viewModels<RateParkingPlaceViewModel>()
    private var parkingDetails by mutableStateOf<ParkingResponse?>(null)
    private var parkingPlace by mutableStateOf<ParkingPlaceResponse?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        this.viewModel.getParking(intent.getLongExtra("parkingId", -1L))
        this.viewModel.getParkingPlace(intent.getLongExtra("parkingId", -1L)) //////////////////////////

        viewModel.getParkingResult.observe(this) {
            when (it) {
                is BaseResponse.Loading -> {
                    showLoading()
                }

                is BaseResponse.Content -> {
                    parkingDetails = it.data?.get(0)
                    stopLoading()
                }

                is BaseResponse.Error -> {
                    processError(it.message)
                }
                else -> {
                    stopLoading()
                }
            }
        }

        viewModel.getParkingPlaceResult.observe(this) {
            when (it) {
                is BaseResponse.Loading -> {
                    showLoading()
                }

                is BaseResponse.Content -> {
                    parkingPlace = it.data?.get(0)
                    stopLoading()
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
//                parkingDetails?.let {
//                    parkingPlace?.let { it1 ->
//                        RateParkingPlaceView(
//                            parkingDetails = it,
//                            parkingPlace = it1,
//                            navigateBack = { navigateBack() }
//                        )
//                    }
//                }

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

                RateParkingPlaceView(
                    parkingDetails = parkingDetails,
                    parkingPlace = parkingPlace,
                    navigateBack = { }
                )
            }
        }
    }

//    private fun navigateBack() {
//        val intent = Intent(this, ParkingSearchActivity::class.java)
//        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
//        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
//        startActivity(intent)
//    }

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
fun RateParkingPlaceView(
    parkingDetails: ParkingResponse,
    parkingPlace: ParkingPlaceResponse,
    navigateBack: () -> Unit
) {
    Animation()
    Column(
        modifier = Modifier
    ) {
        Header(navigateBack = { navigateBack() })

        Details(
            parkingDetails = parkingDetails,
            parkingPlace = parkingPlace)
    }
}

@Composable
private fun Header(navigateBack: () -> Unit) {
    Box {
        Column {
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
}

@Composable
fun Details(
    parkingDetails: ParkingResponse,
    parkingPlace: ParkingPlaceResponse) {

    var rating by remember { mutableStateOf(1f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = 15.dp
            )
    ) {
        Text(
            "Uspešno ste stigli na Vašu destinaciju!",
            style = TextStyle(
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                textAlign = TextAlign.Center,
                color = Success100
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
        )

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
                onClick = { },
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

@Composable
fun Animation() {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.baloni))
    val progress by animateLottieCompositionAsState(composition)

    LottieAnimation(
        modifier = Modifier
            .fillMaxSize(),
        composition = composition,
        progress = { progress },
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ParkFinderTheme {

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

        RateParkingPlaceView(
            parkingDetails = parkingDetails,
            parkingPlace = parkingPlace,
            navigateBack = { }
        )

    }
}