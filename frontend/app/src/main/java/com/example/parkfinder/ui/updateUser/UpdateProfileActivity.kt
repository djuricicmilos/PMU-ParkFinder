package com.example.parkfinder.ui.updateUser

import android.app.Dialog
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.LiveData
import coil.compose.rememberImagePainter
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.user.ProfileResponse
import com.example.parkfinder.ui.changePassword.ChangePasswordActivity
import com.example.parkfinder.ui.user.ProfileActivity
import com.example.parkfinder.ui.user.ProfileViewModel
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.util.SessionManager

class UpdateProfileActivity : ComponentActivity() {
    private var name by mutableStateOf("")
    private var lastName by mutableStateOf("")
    private var password by mutableStateOf("")
    private var phone by mutableStateOf("")

    val viewModel by viewModels<UpdateProfileViewModel>()
    val viewModel2 by viewModels<ProfileViewModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val token = SessionManager.getToken(this)
        val userId = SessionManager.getUserIdFromToken(token)

        if (userId != 0L) {
            viewModel2.profile(userId)
        }

        setContent {
            ParkFinderTheme {
                Header(navigateBack = { navigateToHome() })
                UpdateUserInfo(
                    userId,
                    profileResult = viewModel2.profileResult,
                    UpdatePassword = {
                        goToPasswordUpdate()
                    })
            }
        }
    }

    private fun navigateToHome() {
//        val intent = Intent(this, ProfileActivity::class.java)
//        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
//        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
//        startActivity(intent)
    }
    private fun goToPasswordUpdate() {
        Log.d("@@@@","OVO")
        val intent = Intent(this, ChangePasswordActivity::class.java)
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
        profileResult: LiveData<BaseResponse<ProfileResponse>>,
        UpdatePassword: () -> Unit
    ) {

        val profileData by profileResult.observeAsState()

        profileData?.let { response ->
            when (response) {
                is BaseResponse.Content -> {
                    val profile = response.data?.firstOrNull()
                    profile?.let {
                        var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
                        val imagePickerLauncher = rememberLauncherForActivityResult(
                            contract = ActivityResultContracts.GetContent(),
                            onResult = { uri: Uri? ->
                                selectedImageUri = uri // Update selected image URI
                            }
                        )

                        var name by rememberSaveable { mutableStateOf(it.name) }
                        var lastName by rememberSaveable { mutableStateOf(it.lastName) }
                        var password by rememberSaveable { mutableStateOf("") }
                        var phone by rememberSaveable { mutableStateOf(it.phoneNumber) }
                        var passwordVisible by rememberSaveable { mutableStateOf(false) }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Top,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            Spacer(modifier = Modifier.height(48.dp))

                            Text(
                                text = "Promene na nalogu",
                                style = TextStyle(
                                    color = Color.Black,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.align(Alignment.Start)

                            )
                            Spacer(modifier = Modifier.height(28.dp))
                            Box(
                                modifier = Modifier
                                    .size(150.dp)
                                    .clickable { imagePickerLauncher.launch("image/*") } // Open image picker on click
                            ) {
                                if (selectedImageUri != null) {
                                    // Display selected image
                                    Image(
                                        painter = rememberImagePainter(selectedImageUri),
                                        contentDescription = "Profile Picture",
                                        modifier = Modifier
                                            .size(140.dp)
                                            .clip(CircleShape)
                                            .border(2.dp, Color.Gray, CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else if (!it.imageUrl.isNullOrEmpty()) {
                                    // Display profile image from URL if available
                                    Image(
                                        painter = rememberImagePainter(it.imageUrl),
                                        contentDescription = "Profile Picture",
                                        modifier = Modifier
                                            .size(140.dp)
                                            .clip(CircleShape)
                                            .border(2.dp, Color.Gray, CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    // Display placeholder icon
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "Profile Icon",
                                        modifier = Modifier
                                            .size(130.dp)
                                            .clip(CircleShape) // Clips the icon into a circle
                                            .background(Color.LightGray) // Background color of the circle
                                            .border(2.dp, Color.Gray, CircleShape)
                                    )
                                }
                                // Add small plus icon to indicate add action
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add Icon",
                                    tint = Color.DarkGray,
                                    modifier = Modifier
                                        .size(54.dp)
                                        .padding(2.dp)
                                        .offset(y = (98).dp, x = (98).dp)
                                )
                            }

                            Text(text = "Ubaci sliku profila", color = Color.Gray)

                            Spacer(modifier = Modifier.height(23.dp))

                            Text(
                                text = "Ime",
                                style = TextStyle(
                                    color = Color.Black,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                modifier = Modifier.align(Alignment.Start)

                            )
                            OutlinedTextField(
                                value = name,
                                onValueChange = {
                                    if (it.length <= 34) { // Replace 20 with the desired maximum length
                                        name = it
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "Prezime",
                                style = TextStyle(
                                    color = Color.Black,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                modifier = Modifier.align(Alignment.Start)

                            )
                            OutlinedTextField(
                                value = lastName,
                                onValueChange = {
                                    if (it.length <= 34) { // Replace 20 with the desired maximum length
                                        lastName = it
                                    }
                                },

                                modifier = Modifier.fillMaxWidth()

                            )




                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "Broj telefona",
                                style = TextStyle(
                                    color = Color.Black,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                modifier = Modifier.align(Alignment.Start)

                            )

                            OutlinedTextField(
                                value = phone,
                                onValueChange = {
                                    if (it.length <= 34) { // Replace 20 with the desired maximum length
                                        phone = it
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Box(
                                contentAlignment = Alignment.Center // Center content in the Box
                            ) {
                                Text(
                                    text = "Promeni lozinku.",
                                    style = TextStyle(
                                        color = Color.Black,
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        fontStyle = FontStyle.Italic,
                                        textDecoration = TextDecoration.Underline // Add underline to text
                                    ),
                                    modifier = Modifier.clickable {
                                        UpdatePassword()
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(86.dp))

                            Button(
                                onClick = {
                                    val regex = "^[+0-9]*$"
                                    //!phone.matches(regex.toRegex())
                                    if(name.isNullOrEmpty() || phone.isNullOrEmpty() || lastName.isNullOrEmpty() )
                                        Toast.makeText(this@UpdateProfileActivity, "Polja nisu popunjena.", Toast.LENGTH_SHORT).show()
                                    else{
                                        viewModel.updateProfile(Id, name, lastName, "password", phone)
                                        Toast.makeText(this@UpdateProfileActivity, "Profil je promenjen.", Toast.LENGTH_SHORT).show()
                                        selectedImageUri?.let { uri ->
                                            viewModel.updateImage(Id, uri, context =this@UpdateProfileActivity)
                                        }
                                    }


                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Accent100),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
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

                }

                is BaseResponse.Error -> {}
                is BaseResponse.Loading -> {
                    CircularProgressIndicator()
                }
            }
        }


    }
    @Preview(showBackground = true)
    @Composable
    fun UpdateUserProfilePreview() {
        ParkFinderTheme {
            Header(navigateBack = { navigateToHome() })
            UpdateUserInfo(
                1,
                profileResult = viewModel2.profileResult,
                UpdatePassword = {  })
        }
    }
}

