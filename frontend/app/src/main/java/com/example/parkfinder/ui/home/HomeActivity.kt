package com.example.parkfinder.ui.home

import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NO_HISTORY
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.parkfinder.MainActivity
import com.example.parkfinder.R
import com.example.parkfinder.ui.addNewCar.AddNewCarActivity
import com.example.parkfinder.ui.carList.CarListActivity
import com.example.parkfinder.ui.parkingSearch.ParkingSearchActivity
import com.example.parkfinder.ui.reservationList.ReservationListActivity
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.ui.user.ProfileActivity
import com.example.parkfinder.util.SessionManager
import kotlinx.coroutines.launch

class HomeActivity : ComponentActivity(){

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ParkFinderTheme {
                DrawerStateDemo(
                    navigateToVehicle = { navigateToVehicle() },
                    navigateToMap = { navigateToMap() },
                    navigateToProfile = { navigateToProfile() },
                    navigateToReservations = { navigateToReservations() },
                    logout = { logout() }
                )
            }
        }
    }

    private fun navigateToProfile() {
        val intent = Intent(this, ProfileActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
        startActivity(intent)
    }

    private fun navigateToMap() {
        val intent = Intent(this, ParkingSearchActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
        startActivity(intent)
    }

    private fun navigateToVehicle() {
        val intent = Intent(this, CarListActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
        startActivity(intent)
    }
    private fun navigateToReservations() {
        val intent = Intent(this, ReservationListActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
        startActivity(intent)
    }
    private fun logout() {
        SessionManager.clearData(this)

        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
        startActivity(intent)
    }


@Composable
fun DrawerStateDemo(
    navigateToVehicle: () -> Unit,
    navigateToProfile: () -> Unit,
    navigateToMap: () -> Unit,
    navigateToReservations: () -> Unit,
    logout: () -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(250.dp)
            ) {
                Row( modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Park.",
                        color = Dark100,
                        style = TextStyle(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp)
                    )
                    Text(
                        "finder",
                        color = Accent100,
                        style = TextStyle(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp)
                    )
                }

                HorizontalDivider()

                NavigationDrawerItem(
                    label = { Text(
                        text = "Mapa",
                        color = Dark100,
                        style = TextStyle(
                            fontWeight = FontWeight.Medium,
                            fontSize = 17.sp)
                    ) },
                    selected = false,
                    onClick = { navigateToMap() }
                )

                HorizontalDivider()

                NavigationDrawerItem(
                    label = { Text(
                        text = "Vozila",
                        color = Dark100,
                        style = TextStyle(
                            fontWeight = FontWeight.Medium,
                            fontSize = 17.sp)
                    ) },
                    selected = false,
                    onClick = { navigateToVehicle() }
                )

                HorizontalDivider()

                NavigationDrawerItem(
                    label = { Text(
                        text = "Profil",
                        color = Dark100,
                        style = TextStyle(
                            fontWeight = FontWeight.Medium,
                            fontSize = 17.sp)
                    ) },
                    selected = false,
                    onClick = { navigateToProfile() }
                )

                HorizontalDivider()

                NavigationDrawerItem(
                    label = { Text(
                        text = "Rezervacije",
                        color = Dark100,
                        style = TextStyle(
                            fontWeight = FontWeight.Medium,
                            fontSize = 17.sp)
                    ) },
                    selected = false,
                    onClick = { navigateToReservations() }
                )

                HorizontalDivider()

                NavigationDrawerItem(
                    label = { Text(
                        text = "Odjavi se",
                        color = Dark100,
                        style = TextStyle(
                            fontWeight = FontWeight.Medium,
                            fontSize = 17.sp)
                    ) },
                    selected = false,
                    onClick = { logout() }
                )
            }
        },
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ){
            Button(
                onClick = {
                    scope.launch {
                        drawerState.apply {
                            if (isClosed) open() else close()
                        }
                    }
                }
            ) {
                Icon(Icons.Filled.Menu, contentDescription = "")
            }
        }
    }
}
@Composable
fun MenuPage(
    navigateToMap: () -> Unit,
    navigateToReservations: () -> Unit,
    navigateToVehicle: () -> Unit,
    navigateToProfile: () -> Unit,
    logout: () -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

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
                HorizontalDivider()
                // Drawer Items
                NavigationDrawerItem(
                    label = { Text("Mapa") },
                    selected = false,
                    onClick = { navigateToMap() }
                )
                NavigationDrawerItem(
                    label = { Text("Vozila") },
                    selected = false,
                    onClick = { navigateToVehicle() }
                )
                NavigationDrawerItem(
                    label = { Text("Profil") },
                    selected = false,
                    onClick = { navigateToProfile() }
                )
                NavigationDrawerItem(
                    label = { Text("Rezervacije") },
                    selected = false,
                    onClick = { navigateToReservations() }
                )
                NavigationDrawerItem(
                    label = { Text("Odjavi se") },
                    selected = false,
                    onClick = { logout() }
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Menu Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = {
                    scope.launch {
                        if (drawerState.isClosed) drawerState.open() else drawerState.close()
                    }
                }) {
                    Icon(Icons.Default.Menu, contentDescription = "Open Drawer")
                }
                Column(
                    horizontalAlignment = Alignment.End, // Center content horizontally
                    //modifier = Modifier.padding(8.dp) // Optional padding
                ) {
                    Box(
                        contentAlignment = Alignment.Center, // Centers the icon inside the circle
                        modifier = Modifier
                            .size(50.dp) // Size of the circle
                            .background(Color.Gray, shape = CircleShape) // Full circle background with gray color
                    ) {
                        Icon(
                            Icons.Filled.Person,
                            contentDescription = "Profile Picture",
                            modifier = Modifier.size(50.dp), // Icon size (smaller than the circle to keep space)
                            tint = Color.White // Optional: Icon color
                        )

                    }
                    Text(
                        text = "Marko Petrovic",
                        fontSize = 14.sp, // Adjust font size
                        fontWeight = FontWeight.Normal // Optional: Font weight
                    )

                 //   Spacer(modifier = Modifier.height(4.dp)) // Space between icon and text


                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Map Section
            Text("Mapa",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
               // modifier = Modifier.padding(16.dp)
            )
            Spacer(modifier = Modifier.height(22.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp) // Increased height
                    .background(Color.LightGray)
                    .clickable {
                        navigateToMap()
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.mapaslika), // Load image from drawable
                    contentDescription = "Map Preview",
                    modifier = Modifier.fillMaxSize(), // Ensures the image fills the entire Box
                    contentScale = ContentScale.FillBounds // Stretches the image to fit the Box completely
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Saved Reservations Section
            SectionWithItems(
                title = "Sačuvane rezervacije",
                items = List(3) { "Javni parking - Centar" },
                buttonText = "Vidi još",
                onButtonClick = { navigateToReservations() }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Vehicles Section
            SectionWithItems(
                title = "Vozila",
                items = List(2) { "VW Tiguan KG-234-ER" },
                buttonText = "Vidi još",
                onButtonClick = { navigateToVehicle() }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = { /* Add New Vehicle Action */ }) {
                Text("+ Add new vehicle")
            }
        }
    }
}

@Composable
fun SectionWithItems(
    title: String,
    items: List<String>,
    buttonText: String,
    onButtonClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title,
                fontWeight = FontWeight.Bold,
                fontSize = 23.sp,
               // modifier = Modifier.padding(16.dp)
            )
            Button(onClick = onButtonClick) {
                Text(buttonText)
            }
        }
        items.forEach {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.DirectionsCar, contentDescription = "Car Icon")
                Spacer(modifier = Modifier.width(8.dp))
                Text(it, )
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ParkFinderTheme {
        DrawerStateDemo(
            navigateToVehicle = { },
            navigateToMap = { },
            navigateToProfile = { } ,
            navigateToReservations={ },
            logout = { }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MenuPagePreview() {
    ParkFinderTheme {
        MenuPage(
            navigateToMap = { navigateToMap() },
            navigateToReservations = { navigateToReservations()},
            navigateToVehicle = {navigateToVehicle()},
            navigateToProfile = {navigateToProfile()},
            logout = {logout()}
        )
    }

}
}