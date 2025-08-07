package com.example.parkfinder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.notification.NotificationResponse
import com.example.parkfinder.ui.notification.NotificationDialog
import com.example.parkfinder.ui.notification.NotificationViewModel
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.util.Constants.Companion.NOTIFICATION_URL
import com.example.parkfinder.util.HubViewModel
import com.example.parkfinder.util.SessionManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.microsoft.signalr.HubConnection
import com.microsoft.signalr.HubConnectionBuilder

class MainActivity : ComponentActivity() {

    val CHANNEL_ID = "ParkFinderNotification"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        val hubViewModel: HubViewModel = ViewModelProvider(this)[HubViewModel::class.java]

        setContent {
            val navController = rememberNavController()
            val token = SessionManager.getToken(this)
            var startDestination: String = NavTarget.StartUpActivity.label

            if(!token.isNullOrEmpty())
            {
                startDestination = NavTarget.HomeActivity.label
                SessionManager.updateApiClient(this)
                hubViewModel.initializeHubConnection(this, token)
            }

            ParkFinderTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(WindowInsets.systemBars.asPaddingValues())
                ) {
                    AppNavHost( navController = navController, startDestination = startDestination, hubViewModel = hubViewModel )
                }
            }
        }

        //createNotificationChannel()
    }

    private fun createNotificationChannel() {
        var builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.parking)
            .setContentTitle("Naslov notifikacije")
            .setContentText("Sadrzaj notifikacije")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is not in the Support Library.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = getString(R.string.channel_name)
            val descriptionText = getString(R.string.channel_description)
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            // Register the channel with the system.
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}


