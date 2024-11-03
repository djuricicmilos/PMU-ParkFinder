package com.example.parkfinder.ui.login
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NO_HISTORY
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.parkfinder.MainActivity
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.auth.LoginResponse
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.util.SessionManager

class LoginActivity : ComponentActivity(){

    private val viewModel by viewModels<LoginViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val token = SessionManager.getToken(this)

        if (!token.isNullOrBlank()) {
            navigateToHome()
        }

        viewModel.loginResult.observe(this) {
            when (it) {
                is BaseResponse.Loading -> {
                    showLoading()
                }

                is BaseResponse.Success -> {
                    stopLoading()
                    processLogin(it.data)
                }

                is BaseResponse.Error -> {
                    processError(it.msg)
                }
                else -> {
                    stopLoading()
                }
            }
        }

        setContent{
            ParkFinderTheme {
                LoginForm(doLogin = { email, password -> doLogin(email, password) })
            }
        }
    }

    fun doLogin(email: String = "", password: String = "")
    {
        viewModel.login(email, password)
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

    fun processLogin(data: LoginResponse?) {
        showToast("Success:" + data?.message)
        showToast("Token:" + data?.token)
        if (!data?.token.isNullOrEmpty()) {
            data?.token?.let { SessionManager.saveAuthToken(this, it) }
            navigateToHome()
        }
    }

    fun processError(msg: String?) {
        showToast("Error:" + msg)
    }

    fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}

data class Credentials(
    var email: String = "",
    var password: String = ""
) {
    fun isNotEmpty(): Boolean {
        return email.isNotEmpty() && password.isNotEmpty()
    }
}

@Composable
private fun LoginForm(doLogin: (String, String) -> Unit) {
    var credentials by remember { mutableStateOf(Credentials()) }

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 30.dp)
    ) {

        EmailInput(
            value = credentials.email,
            onChange = { data -> credentials = credentials.copy(email = data) },
            placeholder = "pera.peric@gmail.com",
            label = "Unesite email",
            modifier = Modifier.fillMaxWidth()
        )

        PasswordInput(
            value = credentials.password,
            onChange = { data -> credentials = credentials.copy(password = data) },
            placeholder = "********",
            label = "Unesite sifru",
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { doLogin(credentials.email, credentials.password) },
            enabled = credentials.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Prijavite se")
        }
    }
}

@Composable
private fun EmailInput(
    value: String,
    placeholder: String,
    label: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {

    val leadingIcon = @Composable {
        Icon(
            Icons.Default.Person,
            contentDescription = ""
        )
    }

    TextField(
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
    var isPasswordVisible by rememberSaveable { mutableStateOf(false) }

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

    TextField(
        value = value,
        onValueChange = onChange,
        leadingIcon = leadingIcon,
        placeholder = { Text(placeholder) },
        label = { Text(label) },
        trailingIcon = trailingIcon,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ParkFinderTheme {
        LoginForm(doLogin = { email, password -> {} })
    }
}