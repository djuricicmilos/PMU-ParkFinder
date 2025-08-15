package com.example.parkfinder.ui.registration

import android.content.Context
import android.util.Log
import android.widget.Toast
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.parkfinder.data.DTO.responses.auth.RegisterResponse
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.Gray100
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.ui.theme.White100
import com.example.parkfinder.util.SessionManager
import kotlin.math.sin

@Composable
fun RegistrationActivity(
    navigator: NavHostController,
    doRegister: ( String, String, String, String ) -> Unit,
    registerResult: MutableLiveData<BaseResponse<RegisterResponse>>
) {
    val context = LocalContext.current
    val registerState by registerResult.observeAsState(initial = null)

    LaunchedEffect(registerState) {
        when (val state = registerState) {
            is BaseResponse.Loading -> {
                showLoading()
            }

            is BaseResponse.Content -> {
                stopLoading()
                state.data?.let {
                    processRegister(navigator, it[0])
                }
            }

            is BaseResponse.Error -> {
                stopLoading()
                processError(state.message, context)
            }

            else -> {
                stopLoading()
            }
        }
    }

    ParkFinderTheme {
        Header( navigator = navigator )
        RegisterForm(doRegister = { firstName, lastName, email, password -> doRegister(firstName.trim(), lastName.trim(), email.trim(), password.trim()) })
    }
}

private fun showLoading() {
    //vidljivost progress bar-a = View.VISIBLE
}

private fun stopLoading() {
    //vidljivost progress bar-a = View.GONE
}

private fun processRegister(navigator: NavHostController, data: RegisterResponse) {
    navigator.navigate(NavTarget.VerificationActivity.label + "/" + data.email)
}

private fun processError(msg: String?, context: Context) {
    showToast("Error:" + msg, context)
}

private fun showToast(msg: String, context: Context) {
    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    Log.d("ERROR: ", msg)
}

@Composable
private fun Header(navigator: NavHostController) {
    Column(){
        IconButton( onClick = { navigator.navigate(NavTarget.StartUpActivity.label) }) {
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

    val lastNameFocusRequester = remember { FocusRequester() }
    val emailFocusRequester = remember { FocusRequester() }
    val passwordFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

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
            imageVect = Icons.Default.Person,
            imeAction = ImeAction.Next,
            onNext = { lastNameFocusRequester.requestFocus() }
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Input(
            value = credentials.lastName,
            onChange = { data -> credentials = credentials.copy(lastName = data) },
            placeholder = "Peric",
            label = "Prezime",
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(lastNameFocusRequester),
            imageVect = Icons.Default.Person,
            imeAction = ImeAction.Next,
            onNext = { emailFocusRequester.requestFocus() }
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Input(
            value = credentials.email,
            onChange = { data -> credentials = credentials.copy(email = data) },
            placeholder = "pera.peric@gmail.com",
            label = "E-mail",
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(emailFocusRequester),
            imageVect = Icons.Default.Mail,
            imeAction = ImeAction.Next,
            onNext = { passwordFocusRequester.requestFocus() }
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        PasswordInput(
            value = credentials.password,
            onChange = { data -> credentials = credentials.copy(password = data) },
            placeholder = "********",
            label = "Šifra",
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(passwordFocusRequester),
            imeAction = ImeAction.Done,
            onDone = {
                if (credentials.isNotEmpty()) {
                    keyboardController?.hide()
                    doRegister(
                        credentials.firstName,
                        credentials.lastName,
                        credentials.email,
                        credentials.password
                    )
                }
            }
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
    imageVect: ImageVector,
    imeAction: ImeAction,
    onNext: (() -> Unit)? = null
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
        modifier = modifier,
        singleLine = true,
        keyboardOptions = KeyboardOptions.Default.copy(imeAction = imeAction),
        keyboardActions = KeyboardActions(
            onNext = { onNext?.invoke() }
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
    imeAction: ImeAction,
    onDone: (() -> Unit)? = null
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
        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        singleLine = true,
        keyboardOptions = KeyboardOptions.Default.copy(imeAction = imeAction),
        keyboardActions = KeyboardActions(
            onDone = { onDone?.invoke() }
        )
    )
}

data class Credentials(
    var firstName: String = "",
    var lastName: String = "",
    var email: String = "",
    var password: String = ""
) {
    fun isNotEmpty(): Boolean {
        return email.trim().isNotEmpty() && password.trim().isNotEmpty() && firstName.trim().isNotEmpty() && lastName.trim().isNotEmpty()
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ParkFinderTheme {
        Header(navigator = NavHostController(LocalContext.current))
        RegisterForm({ firstName, lastName, email, password -> {} })
    }
}