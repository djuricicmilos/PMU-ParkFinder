package com.example.parkfinder.ui.registration

import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NO_HISTORY
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.parkfinder.MainActivity
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.auth.RegisterResponse
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.Gray100
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.ui.theme.White100
import com.example.parkfinder.ui.verification.VerificationActivity

class RegistrationActivity : ComponentActivity(){

    private val viewModel by viewModels<RegistrationViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.registerResult.observe(this) {
            when (it) {
                is BaseResponse.Loading -> {
                    showLoading()
                }

                is BaseResponse.Content -> {
                    stopLoading()
                    Log.d("BBBBBBBBBBBBBBBBBBBBBBB", it.data.toString())
                    processRegister(it.data?.get(0))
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
                Header(navigateBack = { navigateToHome() })
                RegisterForm(doRegister = { firstName, lastName, email, password -> doRegister(firstName, lastName, email, password) })
            }
        }
    }

    fun doRegister(firstName: String = "", lastName: String = "", email: String = "", password: String = "")
    {
        viewModel.register(firstName, lastName, email, password)

        ///
    }

    private fun navigateToHome() {
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
        startActivity(intent)
    }

    fun showLoading() {
        //vidljivost progress bar-a = View.VISIBLE
    }

    fun stopLoading() {
        //vidljivost progress bar-a = View.GONE
    }

    fun processRegister(data: RegisterResponse?) {
        // navigate to verify
        Log.d("CCCCCCCCCCCCCCCC", data?.email.toString())
        val intent: Intent = Intent(this, VerificationActivity::class.java)
        intent.putExtra("userEmail", data?.email) // Prosleđuješ email kao dodatni podatak
        startActivity(intent)
    }

    fun processError(msg: String?) {
        showToast("Error:" + msg)
    }

    fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        Log.d("ERROR: ", msg)
    }
}

data class Credentials(
    var firstName: String = "",
    var lastName: String = "",
    var email: String = "",
    var password: String = ""
) {
    fun isNotEmpty(): Boolean {
        return email.isNotEmpty() && password.isNotEmpty() && firstName.isNotEmpty() && lastName.isNotEmpty()
    }
}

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

    Column(
        modifier = Modifier.padding(horizontal = 30.dp, vertical = 150.dp)
    ){
        Text(
            "Dobrodošli!",
            style = TextStyle(
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
        )

        Text(
            "Kreirajte svoj nalog",
            color = Accent100,
            style = TextStyle(
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

@Composable
private fun RegisterForm(doRegister: (String, String, String, String) -> Unit) {
    var credentials by remember { mutableStateOf(Credentials()) }

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 30.dp)
    ) {

        Input(
            value = credentials.firstName,
            onChange = { data -> credentials = credentials.copy(firstName = data) },
            placeholder = "Pera",
            label = "Ime",
            modifier = Modifier.fillMaxWidth(),
            imageVect = Icons.Default.Person
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Input(
            value = credentials.lastName,
            onChange = { data -> credentials = credentials.copy(lastName = data) },
            placeholder = "Peric",
            label = "Prezime",
            modifier = Modifier.fillMaxWidth(),
            imageVect = Icons.Default.Person
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Input(
            value = credentials.email,
            onChange = { data -> credentials = credentials.copy(email = data) },
            placeholder = "pera.peric@gmail.com",
            label = "E-mail",
            modifier = Modifier.fillMaxWidth(),
            imageVect = Icons.Default.Mail
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        PasswordInput(
            value = credentials.password,
            onChange = { data -> credentials = credentials.copy(password = data) },
            placeholder = "********",
            label = "Šifra",
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(
            modifier = Modifier.height(30.dp)
        )

        Button(
            onClick = { doRegister(credentials.firstName, credentials.lastName, credentials.email, credentials.password) },
            enabled = credentials.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(5.dp),
            colors = ButtonColors(
                containerColor = Accent100,
                contentColor = White100,
                disabledContentColor = Dark100,
                disabledContainerColor = Gray100
            )
        ) {
            Text("REGISTRUJTE SE",
                style = TextStyle(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
private fun Input(
    value: String,
    placeholder: String,
    label: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    imageVect: ImageVector
) {

    val leadingIcon = @Composable {
        Icon(
            imageVector = imageVect,
            contentDescription = ""
        )
    }

    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        leadingIcon = leadingIcon,
        placeholder = { Text(placeholder) },
        label = { Text(label) },
        modifier = modifier
    )
}

@Composable
private fun PasswordInput(
    value: String,
    placeholder: String,
    label: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isPasswordVisible by remember { mutableStateOf(false) }

    val leadingIcon = @Composable {
        Icon(
            Icons.Default.Lock,
            contentDescription = ""
        )
    }

    val trailingIcon = @Composable {
        IconButton( onClick = { isPasswordVisible = !isPasswordVisible }) {
            Icon(
                if(isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                contentDescription = ""
            )
        }
    }

    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        leadingIcon = leadingIcon,
        placeholder = { Text(placeholder) },
        label = { Text(label) },
        trailingIcon = trailingIcon,
        modifier = modifier,
        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation()
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ParkFinderTheme {
        Header(navigateBack = {})
        RegisterForm({ firstName, lastName, email, password -> {} })
    }
}