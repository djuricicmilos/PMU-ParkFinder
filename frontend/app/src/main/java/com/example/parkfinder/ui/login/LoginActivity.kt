package com.example.parkfinder.ui.login
import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.currentCompositionLocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.MutableLiveData
import androidx.navigation.NavHostController
import com.example.parkfinder.NavTarget
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.auth.LoginResponse
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.Gray100
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.ui.theme.White100
import com.example.parkfinder.util.SessionManager

@Composable
fun LoginActivity(
    navigator: NavHostController,
    doLogin: (String, String) -> Unit,
    loginResult: MutableLiveData<BaseResponse<LoginResponse>>
) {
    val context = LocalContext.current
    val loginState by loginResult.observeAsState(initial = null)

    LaunchedEffect(loginState) {
        when (val state = loginState) {
            is BaseResponse.Loading -> {
                showLoading()
            }

            is BaseResponse.Content -> {
                stopLoading()
                state.data?.let {
                    processLogin(navigator, it[0], context)
                }
            }

            is BaseResponse.Error -> {
                stopLoading()
                processError(state.message)
            }

            else -> {
                stopLoading()
            }
        }
    }

    ParkFinderTheme {
        Header(navigator = navigator)
        LoginForm(doLogin = { email, password -> doLogin(email.trim(), password.trim()) })
    }
}

private fun processLogin(navigator: NavHostController, data: LoginResponse?, context: Context) {
    if (!data?.token.isNullOrEmpty()) {
        data?.token?.let { SessionManager.saveAuthToken(context, it) }
        navigator.navigate(NavTarget.HomeActivity.label)
    }
}

private fun showLoading() {
    //vidljivost progress bar-a = View.VISIBLE
}

private fun stopLoading() {
    //vidljivost progress bar-a = View.GONE
}

private fun processError(msg: String?) {
    showToast("Error:" + msg)
}

private fun showToast(msg: String) {
    //Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    Log.d("ERROR: ", msg)
}

@Composable
private fun Header(navigator: NavHostController) {
    Column(){
        IconButton( onClick = { navigator.navigate(NavTarget.StartUpActivity.label) } ) {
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
        modifier = Modifier.padding(horizontal = 30.dp, vertical = 200.dp)
    ){
        Text(
            "Dobrodošli nazad!",
            style = TextStyle(
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
        )

        Text(
            "Prijavite se na svoj nalog",
            color = Accent100,
            fontSize = 15.sp,
            style = TextStyle(
                fontWeight = FontWeight.Medium
        )
        )
    }
}

@Composable
private fun LoginForm(doLogin: (String, String) -> Unit) {
    var credentials by remember { mutableStateOf(Credentials()) }

    val passwordFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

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
            label = "Unesite e-mail",
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(FocusRequester()) // nije neophodno, ali ostavljeno za konzistentnost
                .onKeyEvent { false },
            onNext = { passwordFocusRequester.requestFocus() } // NOVO
        )

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        PasswordInput(
            value = credentials.password,
            onChange = { data -> credentials = credentials.copy(password = data) },
            placeholder = "********",
            label = "Unesite šifru",
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(passwordFocusRequester),
            onDone = {
                if (credentials.isNotEmpty()) {
                    keyboardController?.hide()
                    doLogin(credentials.email, credentials.password)
                }
            }
        )

        Spacer(
            modifier = Modifier.height(30.dp)
        )

        Button(
            onClick = { doLogin(credentials.email, credentials.password) },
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
            Text("PRIJAVITE SE",
                style = TextStyle(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
private fun EmailInput(
    value: String,
    placeholder: String,
    label: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    onNext: () -> Unit
) {

    val leadingIcon = @Composable {
        Icon(
            Icons.Default.Person,
            contentDescription = ""
        )
    }

    OutlinedTextField(
        value = value,
        onValueChange =  { if (!it.contains("\n")) onChange(it) },
        leadingIcon = leadingIcon,
        placeholder = { Text(placeholder) },
        label = { Text(label) },
        modifier = modifier,
        singleLine = true,
        keyboardOptions = KeyboardOptions.Default.copy(
            imeAction = ImeAction.Next
        ),
        keyboardActions = KeyboardActions(
            onNext = { onNext() }
        )
    )
}

@Composable
private fun PasswordInput(
    value: String,
    placeholder: String,
    label: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    onDone: () -> Unit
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

    OutlinedTextField(
        value = value,
        onValueChange = { if (!it.contains("\n")) onChange(it) },
        leadingIcon = leadingIcon,
        placeholder = { Text(placeholder) },
        label = { Text(label) },
        trailingIcon = trailingIcon,
        modifier = modifier,
        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        singleLine = true,
        keyboardOptions = KeyboardOptions.Default.copy(
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(
            onDone = { onDone() }
        )
    )
}

data class Credentials(
    var email: String = "",
    var password: String = ""
) {
    fun isNotEmpty(): Boolean {
        return email.trim().isNotEmpty() && password.trim().isNotEmpty()
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ParkFinderTheme {
        Header(navigator = NavHostController(LocalContext.current))
        LoginForm(doLogin = { email, password -> {} })
    }
}