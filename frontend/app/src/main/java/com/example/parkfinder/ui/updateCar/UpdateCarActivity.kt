package com.example.parkfinder.ui.updateCar

import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NO_HISTORY
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import coil.compose.rememberImagePainter
import com.example.parkfinder.NavTarget
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.car.CarResponse
import com.example.parkfinder.data.DTO.responses.car.GetCarByUserIdResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingFullResponse
import com.example.parkfinder.data.DTO.responses.user.ProfileResponse
import com.example.parkfinder.data.DTO.responses.user.UpdateProfileResponse
import com.example.parkfinder.ui.addNewCar.AddNewCarViewModel
import com.example.parkfinder.ui.addNewCar.processError
import com.example.parkfinder.ui.addNewCar.showLoading
import com.example.parkfinder.ui.addNewCar.stopLoading
import com.example.parkfinder.ui.carList.CarListActivity
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.Gray100
import com.example.parkfinder.ui.theme.Gray30
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.ui.theme.White100
import com.example.parkfinder.ui.user.ProfileViewModel
import com.example.parkfinder.util.SessionManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun UpdateCarActivity(
    navigator: NavHostController,
    carResult: MutableLiveData<BaseResponse<GetCarByUserIdResponse>>,
    updateResult: MutableLiveData<BaseResponse<GetCarByUserIdResponse>>,
    updateCar: (Long, String, String, String) -> Unit,
    updateCarWithImage: (Long, String, String, Uri) -> Unit
){
    val context = LocalContext.current

    val carState by carResult.observeAsState(initial = null)
    var carData by remember { mutableStateOf<GetCarByUserIdResponse?>(null) }

    val updateState by updateResult.observeAsState(initial = null)

    LaunchedEffect(carState) {
        when (val state = carState) {
            is BaseResponse.Loading -> {
                showLoading()
            }

            is BaseResponse.Content -> {
                stopLoading()
                carData = state.data?.get(0)
            }

            is BaseResponse.Error -> {
                processError(state.message, context)
            }
            else -> {
                stopLoading()
            }
        }
    }

    LaunchedEffect(updateState) {
        when (val state = updateState) {
            is BaseResponse.Loading -> {
                showLoading()
            }

            is BaseResponse.Content -> {
                stopLoading()
                navigator.navigate(NavTarget.CarListActivity.label)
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
        Header(navigator = navigator)
        carData?.let {
            CarDetails(
                carId = it.id,
                carResult = carResult,
                updateResult = updateResult,
                context = context,
                updateCar = updateCar,
                updateCarWithImage = updateCarWithImage,
                navigator = navigator
            )
        }
    }
}

fun showToast(msg: String, context: Context) {
    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    Log.d("ERROR: ", msg)
}

data class Credentials(
    var city: String = "",
    var number: String = "",
    var identity: String = "",
    var brand: String = "",
    var imageUrl: Uri = Uri.EMPTY
) {
    fun isNotEmpty(): Boolean {
        return city.isNotEmpty() && number.isNotEmpty() && identity.isNotEmpty() && brand.isNotEmpty() //&& imageUrl.isNotEmpty()
    }
}

@Composable
private fun Header(navigator: NavHostController) {
    Column() {
        IconButton(onClick = { navigator.navigate(NavTarget.CarListActivity.label) }) {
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
private fun CarDetails(
    carId:Long,
    carResult: LiveData<BaseResponse<GetCarByUserIdResponse>>,
    updateResult: MutableLiveData<BaseResponse<GetCarByUserIdResponse>> = MutableLiveData(),
    context: Context,
    updateCar: (Long, String, String, String) -> Unit,
    updateCarWithImage: (Long, String, String, Uri) -> Unit,
    navigator: NavHostController
) {
    val (focusRequester1, focusRequester2, focusRequester3) = remember { FocusRequester.createRefs() }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var imageChangeFlag by remember { mutableStateOf<Boolean>(false) }
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            selectedImageUri = uri
            imageChangeFlag = true
        }
    )

    val carData by carResult.observeAsState()
    val keyboardController = LocalSoftwareKeyboardController.current
    var credentials by remember { mutableStateOf(Credentials()) }
    var isDataLoaded by remember { mutableStateOf(false) } // To prevent overwriting during recomposition

    val focusManager = LocalFocusManager.current

    carData?.let { response ->
        when (response) {
            is BaseResponse.Content -> {
                val car = response.data?.firstOrNull()
                car?.let {
                    if (!isDataLoaded) {
                        val plate = it.plateNumber.orEmpty()

                        val firstTwo = if (plate.length >= 2) plate.substring(0, 2) else ""
                        val thirdToFifth = if (plate.length >= 5) plate.substring(2, 5) else plate.drop(2)
                        val lastTwo = if (plate.length >= 2) plate.takeLast(2) else ""

                        credentials = Credentials(
                            brand = it.brand.orEmpty(),
                            city = firstTwo,
                            number = thirdToFifth,
                            identity = lastTwo
                        )
                        selectedImageUri = it.imageUrl?.let { uri -> Uri.parse(uri) }
                        isDataLoaded = true
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 25.dp, vertical = 150.dp)
                            .offset(y = (-60).dp), // Move the column up or down (negative = up, positive = down)

                        horizontalAlignment = Alignment.CenterHorizontally // Center content horizontally
                    ) {

                        Text(
                            "Vaše vozilo",
                            style = TextStyle(
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Start
                            ),
                            modifier = Modifier.padding(bottom = 20.dp)
                        )


                        Box(
                            modifier = Modifier
                                .size(150.dp)
                                .clickable { imagePickerLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center // Center content inside the Box
                        ) {
                            if (selectedImageUri != null) {
                                if(selectedImageUri.toString()=="")
                                {
                                    Icon(
                                        imageVector = Icons.Default.DirectionsCar,
                                        contentDescription = "Vehicle Icon",
                                        modifier = Modifier
                                            .size(130.dp)
                                            .clip(CircleShape)
                                            .background(Color.LightGray)
                                            .border(2.dp, Color.Gray, CircleShape)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add Icon",
                                        tint = Color.LightGray,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .align(Alignment.BottomEnd) // Align plus icon to the bottom right of the vehicle icon
                                            .offset(x = (-4).dp, y = (-5).dp)
                                    )
                                }
                                else
                                    Image(
                                        painter = rememberImagePainter(selectedImageUri),
                                        contentDescription = "Vehicle Image",
                                        modifier = Modifier
                                            .size(140.dp)
                                            .clip(CircleShape)
                                            .border(2.dp, Color.Gray, CircleShape),
                                        contentScale = ContentScale.Crop

                                    )
                                Log.d("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA",selectedImageUri.toString())
                            }
                            else if (!it.imageUrl.isNullOrEmpty()) {
                                // Show selected image
                                Image(
                                    painter = rememberImagePainter(it.imageUrl),
                                    contentDescription = "Vehicle Image",
                                    modifier = Modifier
                                        .size(140.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, Color.Gray, CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Log.d("BBBBBBBBBBBBBBBBB","@@")

                            } else {
                                // Default vehicle icon
                                Icon(
                                    imageVector = Icons.Default.DirectionsCar,
                                    contentDescription = "Vehicle Icon",
                                    modifier = Modifier
                                        .size(130.dp)
                                        .clip(CircleShape)
                                        .background(Color.LightGray)
                                        .border(2.dp, Color.Gray, CircleShape)
                                )
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add Icon",
                                    tint = Color.LightGray,
                                    modifier = Modifier
                                        .size(54.dp)
                                        .align(Alignment.BottomEnd) // Align plus icon to the bottom right of the vehicle icon
                                        .offset(x = (-4).dp, y = (-5).dp)
                                )
                                Log.d("----------------+","@@")

                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 25.dp, vertical = 250.dp)
                            .offset(y = (60).dp), // Move the column up or down (negative = up, positive = down)

                    ) {
                        Text(
                            "Registraciona tablica",
                            style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium),
                            modifier = Modifier.padding(bottom = 10.dp)
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.CenterHorizontally)
                        ) {
                            Input(
                                value = credentials.city,
                                onChange = { data ->
                                    if (data.length == 2) {
                                        credentials = credentials.copy(city = data)
                                        focusRequester2.requestFocus()
                                    } else if (data.length < 2) {
                                        credentials = credentials.copy(city = data)
                                    }
                                },
                                modifier = Modifier
                                    .width(90.dp)
                                    .focusRequester(focusRequester1),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Next
                                ),
                                placeholder = "BG"
                            )

                            Text(
                                "-",
                                style = TextStyle(
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )

                            Input(
                                value = credentials.number,
                                onChange = { data ->
                                    if (data.length == 3) {
                                        credentials = credentials.copy(number = data)
                                        focusRequester3.requestFocus()
                                    } else if (data.length < 3) {
                                        credentials = credentials.copy(number = data)
                                    }
                                },
                                modifier = Modifier
                                    .width(110.dp)
                                    .focusRequester(focusRequester2),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Next
                                ),
                                placeholder = "175"
                            )

                            Text(
                                "-",
                                style = TextStyle(
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )

                            Input(
                                value = credentials.identity,
                                onChange = { data ->
                                    if (data.length == 2) {
                                        credentials = credentials.copy(identity = data)
                                        keyboardController?.hide()
                                    } else if (data.length < 2) {
                                        credentials = credentials.copy(identity = data)
                                    }
                                },
                                modifier = Modifier
                                    .width(90.dp)
                                    .focusRequester(focusRequester3),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Done
                                ),
                                placeholder = "HK"
                            )
                        }

                        Spacer(modifier = Modifier.height(30.dp))

                        Text(
                            "Marka vozila",
                            style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium),
                            modifier = Modifier.padding(bottom = 10.dp)
                        )

                        BasicInput(
                            value = credentials.brand,
                            onChange = { data -> credentials = credentials.copy(brand = data) },
                            placeholder = "Fiat",
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.CenterHorizontally),
                            onDone = { focusManager.clearFocus() }
                        )

                        Spacer(modifier = Modifier.height(30.dp))

                        Button(
                            onClick = {
                                if(imageChangeFlag == true && selectedImageUri != null)
                                {
                                    credentials.imageUrl = selectedImageUri as Uri
                                    updateCarWithImage(carId,credentials.city+credentials.number+credentials.identity,credentials.brand, credentials.imageUrl)
                                }
                                else
                                {
                                    updateCar(carId,credentials.city+credentials.number+credentials.identity,credentials.brand, "")
                                }
                            },
                            enabled = credentials.isNotEmpty() && credentials.city.length==2 && credentials.number.length==3 && credentials.identity.length==2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .align(Alignment.CenterHorizontally),
                            shape = RoundedCornerShape(5.dp),
                            colors = ButtonColors(
                                containerColor = Accent100,
                                contentColor = White100,
                                disabledContentColor = Dark100,
                                disabledContainerColor = Gray100
                            )
                        ) {
                            Text(
                                "Sačuvaj promene",
                                style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            is BaseResponse.Error -> {
                Text("Error: ${response.message}", color = Color.Red)
            }

            is BaseResponse.Loading -> {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
private fun Input(
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String,
    keyboardOptions: KeyboardOptions
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier,
        textStyle = TextStyle(
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center

        ),
        placeholder = {
            Text(
                placeholder,
                style = TextStyle(
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                ),
                color = Gray30
            )
        },
        keyboardOptions = keyboardOptions
    )
}

@Composable
private fun BasicInput(
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onDone: () -> Unit
) {

    OutlinedTextField(
        value = value,
        placeholder = {
            Text(
                placeholder,
                style = TextStyle(
                    textAlign = TextAlign.Center
                ),
                color = Gray30
            )
        },
        onValueChange = onChange,
        modifier = modifier,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(
            onDone = { onDone() }
        )
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ParkFinderTheme {
        Header(navigator = NavHostController(LocalContext.current))

    }
}
