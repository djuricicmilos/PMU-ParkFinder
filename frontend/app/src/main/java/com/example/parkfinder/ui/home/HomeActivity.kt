package com.example.parkfinder.ui.home

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.MutableLiveData
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.parkfinder.NavTarget
import com.example.parkfinder.R
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.car.GetCarByUserIdResponse
import com.example.parkfinder.data.DTO.responses.reservation.ReservationDTO
import com.example.parkfinder.data.DTO.responses.reservation.ReservationsByUserIdResponse
import com.example.parkfinder.data.DTO.responses.user.ProfileResponse
import com.example.parkfinder.data.models.Car
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.util.SessionManager
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.parkfinder.data.DTO.responses.parking.FrequentlyVisitedParkingsResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingResponse
import com.example.parkfinder.ui.theme.Parking
import com.example.parkfinder.ui.theme.Pin
import com.example.parkfinder.ui.theme.Warning100
import kotlinx.coroutines.launch

@Composable
fun HomeActivity(
    navigator: NavHostController,
    reservationResult: MutableLiveData<BaseResponse<ReservationsByUserIdResponse>> ,
    profileResult: MutableLiveData<BaseResponse<ProfileResponse>>,
    frequentlyVisitedParkingsResult: MutableLiveData<BaseResponse<FrequentlyVisitedParkingsResponse>>
) {
    val reservationList = remember { mutableStateOf(mutableListOf<ReservationDTO>()) }
    val frequentlyVisitedParkings = remember { mutableStateOf(mutableListOf<FrequentlyVisitedParkingsResponse>()) }

    val context = LocalContext.current
    val reservationState by reservationResult.observeAsState(initial = null)
    val frequentlyVisitedParkingsState by frequentlyVisitedParkingsResult.observeAsState(initial = null)

    LaunchedEffect(frequentlyVisitedParkingsState) {
        when (val state = frequentlyVisitedParkingsState) {
            is BaseResponse.Loading -> {
                showLoading()
            }

            is BaseResponse.Content -> {
                stopLoading()

                state.data?.let { listFromBackend ->
                    frequentlyVisitedParkings.value = listFromBackend
                        .sortedByDescending { it.count }
                        .toMutableList()
                }
            }

            is BaseResponse.Error -> {
                stopLoading()
                processError(state.message, context)
            }

            else -> {
                stopLoading()
            }
        }
    }

    LaunchedEffect(reservationState) {
        when (val state = reservationState) {
            is BaseResponse.Loading -> {
                showLoading()
            }

            is BaseResponse.Content -> {
                stopLoading()

                Log.d("TAGDA",state.data.toString())
                state.data?.let { resList ->
                    val activeReservations = resList.filter { it.isActive }.map { reservation ->
                        ReservationDTO(
                            reservationId = reservation.reservationId,
                            parkingAdress = reservation.parkingAdress,
                            parkingName = reservation.parkingName,
                            imageUrl = reservation.imageUrl,
                            numOfFreePlaces = reservation.numOfFreePlaces,
                            startTime = reservation.startTime,
                            endTime = reservation.endTime,
                            isActive = reservation.isActive,
                            parkingId = reservation.parkingId,
                            parkingPlaceId = reservation.parkingPlaceId
                        )
                    }
                    reservationList.value = activeReservations.toMutableList()

                    Log.d("REZERVACIJEEEE", reservationList.toString())
                }
            }

            is BaseResponse.Error -> {
                stopLoading()
                processError(state.message, context)
            }

            else -> {
                stopLoading()
            }
        }
    }

    ParkFinderTheme {
        MenuPage(
            profileResult = profileResult,
            navigator = navigator,
            logout = { logout(context, navigator) },
            reservations = reservationList.value,
            frequentlyVisitedParkings = frequentlyVisitedParkings.value,
            onMapClick = {
                navigator.navigate(NavTarget.ParkingSearchActivity.label)
            }
        )
    }
}

private fun logout(context: Context, navigator: NavHostController) {
    SessionManager.clearData(context)
    navigator.navigate(NavTarget.StartUpActivity.label)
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
fun FeaturedCard(
    reservation: ReservationDTO,
    navigator: NavHostController
) {
    Box(
        modifier = Modifier
            .width(170.dp)
            .height(230.dp)
            .padding(end = 16.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { navigator.navigate(NavTarget.ConfirmArrivalActivity.label + "/" + reservation.parkingPlaceId + "/" + reservation.parkingId + "/" + reservation.reservationId) }
    ) {
        Image(
            painter = rememberAsyncImagePainter(model = reservation.imageUrl),
            contentDescription = reservation.parkingName,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .background(
                    color = Color.White.copy(alpha = 0.95f),
                    shape = RoundedCornerShape(topEnd = 12.dp)
                )
                .padding(5.dp)
        ) {
            Column {
                Text(
                    reservation.parkingName,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 20.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    reservation.parkingAdress,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    lineHeight = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SmallReservationItem(
    response: FrequentlyVisitedParkingsResponse,
    navigator: NavHostController
) {
    Column(
        modifier = Modifier
            .width(100.dp)
            .padding(end = 12.dp)
            .clickable { navigator.navigate(NavTarget.ParkingDetailsActivity.label + "/" + response.parking.id) },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = rememberAsyncImagePainter(model = response.parking.imageUrl),
            contentDescription = response.parking.name,
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            response.parking.name,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 15.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun Header() {
    Row(modifier = Modifier
        .padding(
            top = 20.dp,
            bottom = 10.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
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
fun MenuPage(
    navigator: NavHostController,
    logout: () -> Unit,
    profileResult: MutableLiveData<BaseResponse<ProfileResponse>>,
    reservations: List<ReservationDTO>,
    frequentlyVisitedParkings: List<FrequentlyVisitedParkingsResponse>,
    onMapClick: () -> Unit
) {

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val profile by profileResult.observeAsState()
    val profileData = (profile as? BaseResponse.Content)?.data

    val activeReservations = reservations.filter { it.isActive }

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


                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally // centrira sliku/ikonicu
                ) {
                    if (profileData != null && profileData[0].imageUrl.isNotEmpty()) {
                        Image(
                            painter = rememberAsyncImagePainter(profileData[0].imageUrl),
                            contentDescription = "Profilna slika",
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Accent100,
                            modifier = Modifier
                                .size(64.dp)
                                .background(Accent100.copy(alpha = 0.1f), CircleShape)
                                .padding(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Drugi red: ime/prezime desno
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (profileData != null && profileData[0].name.isNotEmpty()) {
                            Text(
                                text = profileData[0].name + " " + profileData[0].lastName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Text("Korisnik", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                    }
                }

                HorizontalDivider()

                // Drawer Items sa ikonicama
                NavigationDrawerItem(
                    label = { Text("Mapa") },
                    selected = false,
                    onClick = { navigator.navigate(NavTarget.ParkingSearchActivity.label) },
                    icon = { Icon(Icons.Default.LocationOn, contentDescription = null) }
                )
                NavigationDrawerItem(
                    label = { Text("Rezervacije") },
                    selected = false,
                    onClick = { navigator.navigate(NavTarget.ReservationListActivity.label) },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) }
                )
                NavigationDrawerItem(
                    label = { Text("Vozila") },
                    selected = false,
                    onClick = { navigator.navigate(NavTarget.CarListActivity.label) },
                    icon = { Icon(Icons.Default.DirectionsCar, contentDescription = null) }
                )
                NavigationDrawerItem(
                    label = { Text("Profil") },
                    selected = false,
                    onClick = { navigator.navigate(NavTarget.ProfileActivity.label) },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) }
                )
                NavigationDrawerItem(
                    label = { Text("Odjavi se") },
                    selected = false,
                    onClick = { logout() },
                    icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null) }
                )
            }

        }
    ) {
        Column() {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center // centriraj sadržaj po defaultu
            ) {
                // SREDINA - naslov
                Row(verticalAlignment = Alignment.CenterVertically) {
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

                // LEVO - dugme
                IconButton(
                    onClick = {
                        scope.launch {
                            if (drawerState.isClosed) drawerState.open() else drawerState.close()
                        }
                    },
                    modifier = Modifier.align(Alignment.CenterStart) // skroz levo
                ) {
                    Icon(
                        Icons.Rounded.Menu,
                        contentDescription = "Open Drawer",
                        tint = Dark100
                    )
                }
            }

            Row(
                modifier = Modifier
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Top Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = Warning100,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Aktivne rezervacije", fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    }

                    // Featured Destinations
                    if (activeReservations.isEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F0F0)),
                            shape = RoundedCornerShape(8.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .height(80.dp)
                                .fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Nema aktivnih rezervacija!",
                                    fontSize = 14.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    } else {
                        LazyRow {
                            items(activeReservations) { res ->
                                FeaturedCard(
                                    reservation = res,
                                    navigator = navigator
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(15.dp))

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        thickness = 1.dp,
                        color = Color.LightGray.copy(alpha = 0.4f)
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    // Top Destinations
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DirectionsCar,
                            contentDescription = null,
                            tint = Parking,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Često posećeni parkinzi", fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (frequentlyVisitedParkings.isEmpty()) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F0F0)),
                            shape = RoundedCornerShape(8.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Nema posećenih parkinga!",
                                    fontSize = 14.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    } else {
                        LazyRow {
                            Log.d("REZERVACIJEEEE", frequentlyVisitedParkings.toString())
                            items(frequentlyVisitedParkings) { res ->
                                SmallReservationItem(
                                    response = res,
                                    navigator = navigator
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(15.dp))

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        thickness = 1.dp,
                        color = Color.LightGray.copy(alpha = 0.4f)
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = Pin,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Istraži mapu",
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .padding(bottom = 16.dp)
                            .clickable { onMapClick() },
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Box {
                            Image(
                                painter = painterResource(id = R.drawable.mapaslika),
                                contentDescription = "Mapa",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color(0xAA000000)),
                                            startY = 100f
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Map,
                                    contentDescription = "Mapa ikona",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Pogledaj mapu",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}