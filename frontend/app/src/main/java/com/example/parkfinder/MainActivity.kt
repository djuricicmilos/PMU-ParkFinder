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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.app.NotificationCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.notification.NotificationResponse
import com.example.parkfinder.ui.notification.NotificationDialog
import com.example.parkfinder.ui.notification.NotificationViewModel
import com.example.parkfinder.ui.theme.ParkFinderTheme
import com.example.parkfinder.util.Constants.Companion.NOTIFICATION_URL
import com.example.parkfinder.util.SessionManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.microsoft.signalr.HubConnection
import com.microsoft.signalr.HubConnectionBuilder

class MainActivity : ComponentActivity() {

    val CHANNEL_ID = "ParkFinderNotification"
    private lateinit var hubConnection: HubConnection
    private lateinit var notificationViewModel: NotificationViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Inicijalizacija ViewModel-a
        notificationViewModel = ViewModelProvider(this)[NotificationViewModel::class.java]

        setContent {
            val navController = rememberNavController()
            val token = SessionManager.getToken(this)
            var startDestination: String = NavTarget.StartUpActivity.label

            val notificationState by notificationViewModel.notificationState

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

                    // Prikazivanje pop-up dijaloga globalno
                    notificationState?.let { state ->
                        NotificationDialog(
                            message = state.message,
                            onDismiss = { notificationViewModel.dismissNotification() }
                        )
                    }
                }
            }
        }

        SessionManager.getToken(this)?.let { Log.d("TOKEN PRE HUB", it) }
        // Build the SignalR hub connection
        hubConnection = HubConnectionBuilder.create(NOTIFICATION_URL)
            .withHeader("Authorization", "Bearer ${SessionManager.getToken(this)}")
            .build()

        hubConnection.on("send", { message: String ->
            runOnUiThread {
                // Handle the incoming message
                Log.d("SignalR", "Primljena notifikacija: $message")
                notificationViewModel.showNotification(message)
            }
        },
            String::class.java)

        // Start the connection
        hubConnection.start().blockingAwait()

        // Reconnect on closed connection
        hubConnection.onClosed { exception ->
            runOnUiThread {
                // Handle connection closed
                if (exception != null) {
                    Log.e("SignalR", "Connection closed with error: ${exception.message}")
                } else {
                    Log.d("SignalR", "Connection closed")
                }
                // Attempt to reconnect
                hubConnection.start().blockingAwait()
            }
        }

        //createNotificationChannel()
    }

    override fun onDestroy() {
        super.onDestroy()
        // Stop the connection when the activity is destroyed
        hubConnection.stop()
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


