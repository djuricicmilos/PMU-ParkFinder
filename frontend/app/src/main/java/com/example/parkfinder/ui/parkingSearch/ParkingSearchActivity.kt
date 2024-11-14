package com.example.parkfinder.ui.parkingSearch

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationSearching
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.Gray100
import com.example.parkfinder.ui.theme.White100


class ParkingSearchActivity : ComponentActivity(){

    private val viewModel by viewModels<ParkingSearchViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.getParkingResult.observe(this) {
            when (it) {
                is BaseResponse.Loading -> {
                    showLoading()
                }

                is BaseResponse.Content -> {
                    stopLoading()

                    if(it.data != null)
                    {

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

        viewModel.geocodingResult.observe(this) {
            when (it) {
                is BaseResponse.Loading -> {
                    showLoading()
                }

                is BaseResponse.Content -> {
                    stopLoading()

                    if(it.data != null)
                    {
                        getNearstParkings(it.data.get(0).geometry.location.lat, it.data.get(0).geometry.location.lng)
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
                Init(onSearch = { text -> onSearch(text) }, locate = { })
            }
        }
    }

    fun getParking()
    {
        viewModel.getParking()
    }

    fun getNearstParkings(lat: Double, lng: Double)
    {
        Log.d("USPESNOOOOOOOOOOOOOOOOOOOOOOOOOOOOO", lat.toString())
        Log.d("USPESNOOOOOOOOOOOOOOOOOOOOOOOOOOOOO", lng.toString())
    }

    fun onSearch(address: String)
    {
        this.viewModel.search(address)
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
private fun Init(onSearch: (String) -> Unit, locate: () -> Unit)
{
    var lat: Double = 44.0127932
    var lng: Double = 20.9114225

    LoadMap(lat, lng)
    Header( onSearch = onSearch, locate = locate)
}

@Composable
private fun LoadMap(lat: Double, long: Double)
{
    val singapore = LatLng(lat, long)
    val singaporeMarkerState = rememberMarkerState(position = singapore)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(singapore, 10f)
    }
    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState
    ) {
        Marker(
            state = singaporeMarkerState,
            title = "Singapore",
            snippet = "Marker in Singapore"
        )
    }
}

@Composable
fun SearchBar(onSearch: (String) -> Unit) {
    var searchQuery by remember { mutableStateOf("") }

    OutlinedTextField(
        value = searchQuery,
        onValueChange = {
            searchQuery = it
            onSearch(it)
        },
        modifier = Modifier
            .padding(16.dp),
        placeholder = { Text("Search...") },
        leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = "Search Icon")
        },
        trailingIcon = {
            if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { searchQuery = "" }) {
                    Icon(Icons.Default.Close, contentDescription = "Clear Text")
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(8.dp)
    )
}

@Composable
fun Header(onSearch: (String) -> Unit, locate: () -> Unit) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    )
    {
        SearchBar(onSearch = onSearch )

        Button(
            onClick = { locate() },
            colors = ButtonColors(
                containerColor = Accent100,
                contentColor = White100,
                disabledContentColor = Dark100,
                disabledContainerColor = Gray100
            ),
            modifier = Modifier
                .width(57.dp)
                .height(57.dp),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            Icon(Icons.Default.LocationSearching, contentDescription = "Locator", modifier = Modifier.width(35.dp).height(35.dp))
        }
    }

}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ParkFinderTheme {
        Init(onSearch = { }, locate = { })
    }
}
