package com.example.parkfinder.ui.changePassword

import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NO_HISTORY
import android.net.Uri
import android.os.Bundle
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.LiveData
import coil.compose.rememberImagePainter
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.user.ProfileResponse
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.ui.updateUser.UpdateProfileActivity
import com.example.parkfinder.ui.updateUser.UpdateProfileViewModel
import com.example.parkfinder.ui.user.ProfileActivity
import com.example.parkfinder.ui.user.ProfileViewModel
import com.example.parkfinder.util.SessionManager

class ChangePasswordActivity : ComponentActivity() {

    private var password by mutableStateOf("")


    val viewModel by viewModels<UpdateProfileViewModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val token = SessionManager.getToken(this)
        val userId = SessionManager.getUserIdFromToken(token)


        setContent {
            ParkFinderTheme {
                Header(navigateBack = { navigateToHome() })
                UpdateUserInfo(
                    userId
                )
            }
        }
    }

    private fun navigateToHome() {
        val intent = Intent(this, UpdateProfileActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
        startActivity(intent)
    }




    data class Credentials(
        var id: Long,

        )

    @Composable
    private fun Header(navigateBack: () -> Unit) {
        Column() {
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
    ) {
        var passwordVisible by rememberSaveable { mutableStateOf(false) }
        var headerText by rememberSaveable { mutableStateOf("Ukucaj trenutnu lozinku: ") } // State for the header text
        var pocetno = 0;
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
                value = password,
                onValueChange = { password = it },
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
                textStyle = TextStyle(fontSize = 18.sp) // Adjust font size for text inside the field
            )

            Spacer(modifier = Modifier.height(74.dp))

            Button(
                onClick = {
                    if (password.contains(" ")) {
                        Toast.makeText(this@ChangePasswordActivity, "Nije validna lozinka.", Toast.LENGTH_SHORT).show()
                    } else if (password.trim().isNotEmpty()) {
                        //viewModel.UpdateUserPassword(Id, "", "", password, "")
                        headerText = "Ukucaj novu lozinku: "
                        password = ""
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
        ParkFinderTheme {
            Header(navigateBack = { navigateToHome() })
            UpdateUserInfo(
                1
            )

        }
    }
}

