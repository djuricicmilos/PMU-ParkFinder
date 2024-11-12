package com.example.parkfinder.ui.verification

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.ui.login.LoginActivity
import com.example.parkfinder.ui.registration.RegistrationActivity
import com.example.parkfinder.ui.theme.Accent100
import com.example.parkfinder.ui.theme.Dark100
import com.example.parkfinder.ui.theme.Gray100
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.ui.theme.White100

class VerificationActivity : ComponentActivity() {
    private val viewModel by viewModels<VerificationViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.verifyResult.observe(this) {
            when (it) {
                is BaseResponse.Loading -> {
                    showLoading()
                }

                is BaseResponse.Content -> {
                    stopLoading()
                    processVerify(it.message)
                }

                is BaseResponse.Error -> {
                    processError(it.message)
                }

                else -> {
                    stopLoading()
                }
            }
        }

        setContent {
            ParkFinderTheme {
                Header(navigateBack = { navigateBack() }, intent.getStringExtra("userEmail") ?: "")
                VerifyForm(doVerify = { creds -> doVerify(creds)})
            }
        }
    }

    fun doVerify(creds: Credentials)
    {
        val email = intent.getStringExtra("userEmail") ?: ""
        viewModel.verify(email, creds.code1 + creds.code2 + creds.code3 + creds.code4)
    }

    private fun navigateBack() {
        val intent = Intent(this, RegistrationActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(FLAG_ACTIVITY_NO_HISTORY)
        startActivity(intent)
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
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

    fun processVerify(string: String?) {
        showToast("Success:" + string)
        navigateToLogin()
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
    var code1: String = "",
    var code2: String = "",
    var code3: String = "",
    var code4: String = "",
) {
    fun isNotEmpty(): Boolean {
        return code1.isNotEmpty() && code2.isNotEmpty() && code3.isNotEmpty() && code4.isNotEmpty()
    }
}

@Composable
private fun Header(navigateBack: () -> Unit, email: String) {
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
            "Verifikacioni kod",
            style = TextStyle(
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
        )

        Spacer(
            modifier = Modifier.height(15.dp)
        )

        Text(
            "Unesite kod koji smo Vam poslali na e-mail:",
            color = Accent100,
            style = TextStyle(
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        )

        Spacer(
            modifier = Modifier.height(5.dp)
        )

        Text(
            email,
            color = Dark100,
            style = TextStyle(
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
private fun VerifyForm(doVerify: (Credentials) -> Unit) {
    // Fokus kontroleri za svako polje
    val (focusRequester1, focusRequester2, focusRequester3, focusRequester4) = remember { FocusRequester.createRefs() }

    // Lokalna kontrola tastature
    val keyboardController = LocalSoftwareKeyboardController.current

    var credentials by remember { mutableStateOf(Credentials()) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 30.dp, vertical = 280.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth()
        ) {
            Input(
                value = credentials.code1,
                onChange = { data ->
                    if (data.length == 1) {
                        credentials = credentials.copy(code1 = data)
                        focusRequester2.requestFocus()
                    } else if(data.length == 0) {
                        credentials = credentials.copy(code1 = data)
                    }},
                modifier = Modifier
                    .width(60.dp)
                    .focusRequester(focusRequester1),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next)
            )

            Input(
                value = credentials.code2,
                onChange = { data ->
                    if (data.length == 1) {
                        credentials = credentials.copy(code2 = data)
                        focusRequester3.requestFocus()
                    }else if(data.length == 0) {
                        credentials = credentials.copy(code2 = data)
                    }},
                modifier = Modifier
                    .width(60.dp)
                    .focusRequester(focusRequester2),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next)
            )

            Input(
                value = credentials.code3,
                onChange = { data ->
                    if (data.length == 1) {
                        credentials = credentials.copy(code3 = data)
                        focusRequester4.requestFocus()
                    }else if(data.length == 0) {
                        credentials = credentials.copy(code3 = data)
                    }},
                modifier = Modifier
                    .width(60.dp)
                    .focusRequester(focusRequester3),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next)
            )

            Input(
                value = credentials.code4,
                onChange = { data ->
                    if (data.length == 1) {
                        credentials = credentials.copy(code4 = data)
                        keyboardController?.hide()
                    }else if(data.length == 0) {
                        credentials = credentials.copy(code4 = data)
                    }},
                modifier = Modifier
                    .width(60.dp)
                    .focusRequester(focusRequester4),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done)
            )
        }

        Spacer(
            modifier = Modifier.height(30.dp)
        )

        Button(
            onClick = { doVerify(credentials) },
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
            Text("VERIFIKUJTE SE",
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
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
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
        keyboardOptions = keyboardOptions
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ParkFinderTheme {
        Header(navigateBack = {}, "27-2021@pmf.kg.ac.rs")
        VerifyForm({ creds -> {} })
    }
}