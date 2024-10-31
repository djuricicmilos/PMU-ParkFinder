package com.example.parkfinder.ui.login
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.example.parkfinder.data.repository.AuthRepository
import com.example.parkfinder.ui.theme.ParkFinderTheme

class LoginActivity : ComponentActivity(){

    private lateinit var loginViewModel: LoginViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val authRepository = AuthRepository()
        val loginModelFactory = LoginViewModelFactory(authRepository)
        loginViewModel = ViewModelProvider(this, loginModelFactory).get(LoginViewModel::class.java)
        loginViewModel.login()
        loginViewModel.myResponse.observe(this, Observer{ response ->
            if(response.isSuccessful)
            {
                Log.d("Response", response.body()?.token!!)
                Log.d("Response", response.body()?.message!!)

                enableEdgeToEdge()
                setContent {
                    ParkFinderTheme {
                        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                            Greeting(
                                name = response.body()?.token!!,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
            else{
                Log.d("Response", response.errorBody().toString())
            }
        })
    }

}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "$name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ParkFinderTheme {
        Greeting("ParkApp")
    }
}