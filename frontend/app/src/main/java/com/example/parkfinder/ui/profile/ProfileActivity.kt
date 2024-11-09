package com.example.parkfinder.ui.profile

import android.annotation.SuppressLint
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NO_HISTORY
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat.startActivity
import androidx.lifecycle.LiveData
import com.example.parkfinder.MainActivity
import com.example.parkfinder.R
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.auth.LoginResponse
import com.example.parkfinder.data.DTO.responses.profile.ProfileResponse
import com.example.parkfinder.ui.login.LoginViewModel
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.DarkAccent100
import com.example.parkfinder.ui.theme.Gray100
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.ui.theme.Success100
import com.example.parkfinder.ui.theme.White100
import com.example.parkfinder.ui.updateProfile.UpdateProfileActivity
import com.example.parkfinder.util.SessionManager
import coil.compose.rememberImagePainter
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Divider
import androidx.compose.ui.layout.ContentScale


class ProfileActivity : ComponentActivity(){

    private val viewModel by viewModels<ProfileViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val token = SessionManager.getToken(this)
        viewModel.profile(1)
        setContent{
            ParkFinderTheme {
                Header(navigateBack = { navigateToHome() })
                UserInfo(
                    profileResult = viewModel.profileResult,
                    goToUpdate = { goToUpdate() }
                )
            }
        }
    }



    private fun navigateToHome() {
        finish()
        /*val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
        startActivity(intent)*/
    }
    private fun goToUpdate() {
        val intent = Intent(this, UpdateProfileActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
        startActivity(intent)
    }


}

data class Credentials(
    var id: Long,

)

@Composable
private fun Header(navigateBack: () -> Unit) {
    Column(){
        IconButton( onClick = { navigateBack() }) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "")
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 13.dp)
    ){
        Row() {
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
    }


}

@Composable
private fun UserInfo(profileResult: LiveData<BaseResponse<ProfileResponse>>, goToUpdate: () -> Unit) {
    val profileData by profileResult.observeAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 30.dp)
    ) {

        Spacer(modifier = Modifier.height(86.dp))
        // Account Information Header
        Text(
            "Informacije o nalogu",
            style = TextStyle(
                color = Accent100,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.padding(bottom = 54.dp)
        )




        profileData?.let { response ->
            when (response) {
                is BaseResponse.Content -> {
                    val profile = response.data?.firstOrNull()
                    profile?.let {
                        // Profile Image
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (!it.imageUrl.isNullOrEmpty()) {
                                // If imageUrl is not empty, load the image
                                Image(
                                    painter = rememberImagePainter(it.imageUrl), // Load the image from the URL
                                    contentDescription = "Profile Picture",
                                    modifier = Modifier
                                        .size(140.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, Color.Gray, CircleShape),
                                    contentScale = ContentScale.Crop
                                )

                            } else {
                                // Fallback to default icon if imageUrl is empty
                                Box(
                                    contentAlignment = Alignment.Center, // Centers the icon inside the circle
                                    modifier = Modifier
                                        .size(130.dp) // Size of the circle
                                        .background(Color.Gray, shape = CircleShape) // Full circle background with gray color
                                ) {
                                    Icon(
                                        Icons.Filled.Person,
                                        contentDescription = "Profile Picture",
                                        modifier = Modifier.size(130.dp) // Icon size (smaller than the circle to keep space)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))

                            Text("Profilna slika", style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Medium))
                        }
                        Spacer(modifier = Modifier.height(44.dp))

                        InfoField(icon = Icons.Default.Person, label = "Ime", value = it.name+" "+it.lastName)
                        InfoField(icon = Icons.Default.Email, label = "Email", value = it.email)
                        InfoField(icon = Icons.Default.Lock, label = "Šifra", value = "********")
                        InfoField(icon = Icons.Default.Phone, label = "Broj telefona", value =  it.phoneNumber)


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


        Spacer(modifier = Modifier.height(82.dp))

        // Edit Button
        Button(
            onClick = {
                goToUpdate()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(5.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Accent100,
                contentColor = Color.White
            )
        ) {
            Text("IZMENI", style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold))
        }
    }
}

@Composable
private fun InfoField(icon: ImageVector, label: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 13.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(44.dp))
            Spacer(modifier = Modifier.width(18.dp))
            Column {
                Text(text = label, style = TextStyle(fontWeight = FontWeight.Bold), fontSize = 20.sp)
                Text(text = value, style = TextStyle(color = Color.Gray), fontSize = 17.sp)
            }
        }

        // Dashed line under the field
        Spacer(modifier = Modifier.height(12.dp)) // Adds some space between text and line
        Divider(
            modifier = Modifier.fillMaxWidth(),
            color = Color.Gray,
            thickness = 1.dp,
        )
    }
}




@Preview(showBackground = true)
@Composable
fun ProfilePreview() {
    ParkFinderTheme {
        Header(navigateBack = { })
      //  UserInfo(GetInfo = { id -> {}} ,goToUpdate = {  } )

    }
}