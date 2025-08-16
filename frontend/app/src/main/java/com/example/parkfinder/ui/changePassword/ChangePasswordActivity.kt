package com.example.parkfinder.ui.changePassword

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
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.navigation.NavHostController
import coil.compose.rememberImagePainter
import com.example.parkfinder.NavTarget
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.user.ProfileResponse
import com.example.parkfinder.data.DTO.responses.user.UpdateProfileResponse
import com.example.parkfinder.data.DTO.responses.user.VerifyPasswordRespone
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.ui.updateUser.UpdateProfileActivity
import com.example.parkfinder.ui.updateUser.UpdateProfileViewModel
import com.example.parkfinder.ui.user.ProfileActivity
import com.example.parkfinder.ui.user.ProfileViewModel
import com.example.parkfinder.util.SessionManager

@Composable
fun ChangePasswordActivity(
    navigator: NavHostController,
    updateResult: MutableLiveData<BaseResponse<UpdateProfileResponse>>,
    verifyResult: MutableLiveData<BaseResponse<VerifyPasswordRespone>>,
    verifyPassword: (Long, String) -> Unit,
    updatePassword: (Long, String, String, String, String) -> Unit,
    userId: Long
){
    val context = LocalContext.current

    ParkFinderTheme {
        Header(navigator = navigator)
        UpdateUserInfo(
            userId,
            navigator = navigator,
            verifyResult = verifyResult,
            context = context,
            verifyPassword = verifyPassword,
            updatePassword = updatePassword
        )
    }
}

data class Credentials(
    var id: Long,

)

@Composable
private fun Header(navigator: NavHostController) {
    Column{
        IconButton(onClick = { navigator.navigate(NavTarget.UpdateProfileActivity.label) }) {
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

class CustomPasswordVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        return if (text.text.isBlank()) {
            PasswordVisualTransformation().filter(AnnotatedString("•••••"))
        } else {
            PasswordVisualTransformation().filter(text)
        }
    }
}

@Composable
private fun UpdateUserInfo(
    Id: Long,
    navigator: NavHostController,
    verifyResult: MutableLiveData<BaseResponse<VerifyPasswordRespone>>,
    verifyPassword: (Long, String) -> Unit,
    updatePassword: (Long, String, String, String, String) -> Unit,
    context: Context
) {
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var headerText by rememberSaveable { mutableStateOf("Ukucaj trenutnu lozinku: ") } // State for the header text
    var pocetno by rememberSaveable { mutableStateOf(0) }
    val passwordData by verifyResult.observeAsState()
    var password by rememberSaveable { mutableStateOf("") } // Define as state
    var password2 by rememberSaveable { mutableStateOf("") } // Define as state
    var kliknuto by rememberSaveable { mutableStateOf(0) }

    val focusManager = LocalFocusManager.current

    passwordData?.let { response ->
        when (response) {
            is BaseResponse.Content -> {
                val passwordCorrect = response.data?.firstOrNull()
                passwordCorrect?.let {
                    if(it.correctPassword){
                        headerText = "Ukucaj novu lozinku: "
                        password=""
                        pocetno=1;
                    }
                    else{
                        if(pocetno==0 && kliknuto==1)
                        {
                            Toast.makeText(context, "Nepravilna lozinka.", Toast.LENGTH_SHORT).show()
                            kliknuto = 0;
                        }
                    }
                }
            }
            is BaseResponse.Error -> {
            }
            is BaseResponse.Loading -> {
                CircularProgressIndicator()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = headerText, // Display dynamic header text
            style = TextStyle(
                color = Color.Black,
                fontSize = 24.sp, // Increased font size for better visibility
                fontWeight = FontWeight.ExtraBold
            ),
            modifier = Modifier.align(Alignment.Start) // Align text to the left
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = if (pocetno == 0) password else password2,
            onValueChange = {
                if ( pocetno == 0)
                    password = it
                else{
                    password2=it
                }
                            },
                            
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password"
                    )
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp), // Make input field bigger
            textStyle = TextStyle(fontSize = 18.sp), // Adjust font size for text inside the field
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus() }
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(74.dp))

         Button(
            onClick = {
                if(pocetno==0){
                    verifyPassword(Id, password)
                    kliknuto=1
                }
                else{
                    Log.d("REZULTAT22", verifyResult.toString())
                    if (password2.contains(" ") && password2.trim().isEmpty()) {
                        Toast.makeText(context, "Nije validna lozinka.", Toast.LENGTH_SHORT).show()
                    } else{
                        updatePassword(Id, "", "", password2, "")
                        navigator.navigate(NavTarget.UpdateProfileActivity.label);
                    }
                }

            },
            colors = ButtonDefaults.buttonColors(containerColor = Accent100),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .width(300.dp)
                .height(48.dp)
        ) {
            Text(
                text = "Sačuvaj izmene",
                color = Color.White,
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun UpdateUserProfilePreview() {
//    ParkFinderTheme {
//        Header(navigateBack = { navigateToHome() })
//        UpdateUserInfo(
//            1,
//            goBack = {}
//        )
//
//    }
}


