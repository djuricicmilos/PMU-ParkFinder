package com.example.parkfinder.ui.addNewCar

import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.lifecycle.MutableLiveData
import androidx.navigation.NavHostController
import coil.compose.rememberImagePainter
import com.example.parkfinder.NavTarget
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.car.CarResponse
import com.example.parkfinder.data.DTO.responses.user.UpdateProfileResponse
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.Gray100
import com.example.parkfinder.ui.theme.Gray30
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.ui.theme.White100
import kotlinx.coroutines.delay

@Composable
fun AddNewCarActivity(
    navigator: NavHostController,
    addCarResult: MutableLiveData<BaseResponse<CarResponse>>,
    updateResult: MutableLiveData<BaseResponse<UpdateProfileResponse>>,
    addCar: (String, String, String) -> Unit,
    updateImage: (Long, Uri) -> Unit
) {
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val addCarState by addCarResult.observeAsState(initial = null)
    val updateState by updateResult.observeAsState(initial = null)
    val context = LocalContext.current

    LaunchedEffect(addCarState) {
        when (val state = addCarState) {
            is BaseResponse.Loading -> {
                showLoading()
            }

            is BaseResponse.Content -> {
                stopLoading()
                Log.d("BBBBBBBBBBBBBBBBBBBBBBB", state.data.toString())

                val newCarId = state.data?.get(0)?.id ?: 0L

                selectedImageUri?.let { updateImage(newCarId, it)
                    delay(2000) // wait 3 seconds without blocking UI

                    navigator.popBackStack()

                }
                delay(2000);
                navigator.popBackStack()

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
                Log.d("BBBBBBBBBBBBBBBBBBBBBBB", state.data.toString())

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
        AddNewCarForm(
            addNewCar = { plateNumber, brand, imageUrl -> addCar(plateNumber, brand, imageUrl) },
            setImageUri = { uri -> selectedImageUri = uri },
            selectedImageUri = selectedImageUri
        )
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

data class Credentials(
    var city: String = "",
    var number: String = "",
    var identity: String = "",
    var brand: String = "",
    var imageUrl: String = ""
) {
    fun isNotEmpty(): Boolean {
        return city.isNotEmpty() && number.isNotEmpty() && identity.isNotEmpty() && brand.isNotEmpty() //&& imageUrl.isNotEmpty()
    }
}

@Composable
private fun Header(navigator: NavHostController) {
    Column() {
        IconButton(onClick = { navigator.navigate(NavTarget.HomeActivity.label) }) {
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
private fun AddNewCarForm(addNewCar: (String, String, String) -> Unit, setImageUri: (Uri?) -> Unit, selectedImageUri: Uri?) {
    val (focusRequester1, focusRequester2, focusRequester3) = remember { FocusRequester.createRefs() }
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            setImageUri(uri)
        }
    )
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    var credentials by remember { mutableStateOf(Credentials()) }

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
                // Show selected image
                Image(
                    painter = rememberImagePainter(selectedImageUri),
                    contentDescription = "Vehicle Image",
                    modifier = Modifier
                        .size(140.dp)
                        .clip(CircleShape)
                        .border(2.dp, Color.Gray, CircleShape),
                    contentScale = ContentScale.Crop
                )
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
        var isEnabled by remember { mutableStateOf(true) }

        Button(
            onClick = {
                isEnabled = false
                addNewCar(credentials.city + credentials.number + credentials.identity, credentials.brand, credentials.imageUrl)
            },
            enabled =isEnabled && credentials.isNotEmpty() && credentials.city.length==2 && ( credentials.number.length==3 || credentials.number.length==4) && credentials.identity.length==2,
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
                "DODAJTE VOZILO",
                style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold)
            )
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
        //AddNewCarForm({ userId, creds -> {} })
    }
}