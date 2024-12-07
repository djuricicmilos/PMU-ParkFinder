package com.example.parkfinder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.util.SessionManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            val token = SessionManager.getToken(this)
            var startDestination: String = NavTarget.StartUpActivity.label

            if(!token.isNullOrEmpty())
            {
                startDestination = NavTarget.HomeActivity.label
                SessionManager.updateApiClient(this)
            }

            ParkFinderTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    AppNavHost( navController = navController, startDestination = startDestination )
                }
            }
        }
    }
}


