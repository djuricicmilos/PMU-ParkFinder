package com.example.parkfinder.ui.home

import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NO_HISTORY
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.parkfinder.MainActivity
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