package com.example.parkfinder.ui.navigation

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.example.parkfinder.MainActivity
import com.example.parkfinder.R
import com.example.parkfinder.ui.notification.NotificationViewModel
import com.example.parkfinder.util.Constants.Companion.NOTIFICATION_URL
import com.example.parkfinder.util.SessionManager
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.GoogleMap.CameraPerspective
import com.google.android.libraries.navigation.NavigationApi
import com.google.android.libraries.navigation.NavigationApi.NavigatorListener
import com.google.android.libraries.navigation.Navigator
import com.google.android.libraries.navigation.Navigator.RouteStatus
import com.google.android.libraries.navigation.RoutingOptions
import com.google.android.libraries.navigation.SimulationOptions
import com.google.android.libraries.navigation.SupportNavigationFragment
import com.google.android.libraries.navigation.Waypoint
import com.google.android.libraries.navigation.Waypoint.UnsupportedPlaceIdException
import com.google.maps.android.ktx.BuildConfig
import com.microsoft.signalr.HubConnection
import com.microsoft.signalr.HubConnectionBuilder

/**
 * An activity that displays a map and a navigation UI, guiding the user from their current location
 * to a single, given destination.
 */
class NavigationActivity : AppCompatActivity() {
    private var mNavigator: Navigator? = null
    private var mNavFragment: SupportNavigationFragment? = null
    private var mRoutingOptions: RoutingOptions? = null
    private var DEST_LOCATION: String? = null

    private var mLocationPermissionGranted = false

    private val notificationViewModel: NotificationViewModel by viewModels()
    private lateinit var hubConnection: HubConnection

    private var mArrivalListener: Navigator.ArrivalListener? = null

    private var parkingId = "0";

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.navigation)

        DEST_LOCATION = SessionManager.getValue(this, "placeId")

        SessionManager.getValue(this, "placeId")?.let {
            Log.d("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA",
                it
            )
        }

        SessionManager.getValue(this, "parkingId")?.let {
            parkingId = it
        }

        onBackPressedDispatcher.addCallback(this) {
            showExitConfirmationDialog()
        }

        SessionManager.getValue(this, "reservationDuration")?.let {
            supportActionBar?.title = "Rezervacija ističe u $it"
        }

        // Initialize the Navigation SDK.
        initializeNavigationSdk()

        notificationViewModel.notificationState.observe(this, Observer { notificationState ->
            notificationState?.let {
                showNotificationDialog(it.message)
            }
        })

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
        hubConnection.start()

        // Reconnect on closed connection
        hubConnection.onClosed { exception ->
            runOnUiThread {
                // Handle connection closed
                if (exception != null) {
                    Log.e("SignalR", "Connection closed with error: ${exception.message}")
                    // Attempt to reconnect
                    hubConnection.start()
                } else {
                    Log.d("SignalR", "Connection closed")
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Stop the connection when the activity is destroyed
        hubConnection.stop()

        Log.d("NAV HUB", "Ugasena konekcija");
    }

    private fun showNotificationDialog(message: String) {
        // Prikaži dijalog sa porukom
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Obaveštenje")
            .setMessage(message)
            .setPositiveButton("Nazad na parking") { dialog, _ ->
                dialog.dismiss()
                notificationViewModel.dismissNotification()
                navigateToParkingDetailsActivity()
            }
            .setCancelable(false)
        val alertDialog = builder.create()
        alertDialog.show()
    }


    /**
     * Starts the Navigation SDK and sets the camera to follow the device's location. Calls the
     * navigateToPlace() method when the navigator is ready.
     */
    private fun initializeNavigationSdk() {
        /*
     * Request location permission, so that we can get the location of the
     * device. The result of the permission request is handled by a callback,
     * onRequestPermissionsResult.
     */
        if (ContextCompat.checkSelfPermission(
                this.applicationContext, Manifest.permission.ACCESS_FINE_LOCATION
            )
            == PackageManager.PERMISSION_GRANTED
        ) {
            mLocationPermissionGranted = true
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                PERMISSIONS_REQUEST_ACCESS_FINE_LOCATION
            )
        }

        if (!mLocationPermissionGranted) {
            displayMessage(
                "Error loading Navigation SDK: " + "The user has not granted location permission."
            )
            return
        }

        // Get a navigator.
        NavigationApi.getNavigator(
            this,
            object : NavigatorListener {
                /** Sets up the navigation UI when the navigator is ready for use.  */
                override fun onNavigatorReady(navigator: Navigator) {
                    displayMessage("Navigator ready.")
                    mNavigator = navigator
                    mNavFragment =
                        supportFragmentManager.findFragmentById(R.id.navigation_fragment) as SupportNavigationFragment?

                    // Set the last digit of the car's license plate to get route restrictions
                    // in supported countries. (optional)
                    // mNavigator.setLicensePlateRestrictionInfo(getLastDigit(), "BZ");

                    // Set the camera to follow the device location with 'TILTED' driving view.
                    mNavFragment!!.getMapAsync { googleMap: GoogleMap ->
                        if (ActivityCompat.checkSelfPermission(
                                applicationContext,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                                applicationContext,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            // TODO: Consider calling
                            //    ActivityCompat#requestPermissions
                            // here to request the missing permissions, and then overriding
                            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                            //                                          int[] grantResults)
                            // to handle the case where the user grants the permission. See the documentation
                            // for ActivityCompat#requestPermissions for more details.
                            return@getMapAsync
                        }
                        googleMap.followMyLocation(
                            CameraPerspective.TILTED
                        )
                    }

                    // Set the travel mode (DRIVING, WALKING, CYCLING, or TWO_WHEELER).
                    mRoutingOptions = RoutingOptions()
                    mRoutingOptions!!.travelMode(RoutingOptions.TravelMode.DRIVING)

                    Log.d("OVDEEEEEEEEEEEEEEEEEEEE", "SAAAAAAAAAAAAAAAAAAAAAAAAAM")

                    // Navigate to a place, specified by Place ID.
                    if (DEST_LOCATION != null) {
                        navigateToPlace(
                            DEST_LOCATION!!,
                            mRoutingOptions!!
                        )
                    }
                }

                /**
                 * Handles errors from the Navigation SDK.
                 *
                 * @param errorCode The error code returned by the navigator.
                 */
                override fun onError(@NavigationApi.ErrorCode errorCode: Int) {
                    when (errorCode) {
                        NavigationApi.ErrorCode.NOT_AUTHORIZED -> displayMessage(
                            "Error loading Navigation SDK: Your API key is "
                                    + "invalid or not authorized to use the Navigation SDK."
                        )

                        NavigationApi.ErrorCode.TERMS_NOT_ACCEPTED -> displayMessage(
                            "Error loading Navigation SDK: User did not accept "
                                    + "the Navigation Terms of Use."
                        )

                        NavigationApi.ErrorCode.NETWORK_ERROR -> displayMessage("Error loading Navigation SDK: Network error.")
                        NavigationApi.ErrorCode.LOCATION_PERMISSION_MISSING -> displayMessage(
                            "Error loading Navigation SDK: Location permission " + "is missing."
                        )

                        else -> displayMessage("Error loading Navigation SDK: $errorCode")
                    }
                }
            })
    }

    /**
     * Requests directions from the user's current location to a specific place (provided by the
     * Google Places API).
     */
    private fun navigateToPlace(placeId: String, travelMode: RoutingOptions) {
        val destination: Waypoint
        try {
            destination = Waypoint.builder().setPlaceIdString(placeId).build()
        } catch (e: UnsupportedPlaceIdException) {
            displayMessage("Error starting navigation: Place ID is not supported.")
            return
        }
        Log.d("SADDAAAAAAAAAAAAAAAAAAAAAAA", "SAAAAAAAAAAAAAM OVDEEEEEEEEEEEEEEEEE")
        // Create a future to await the result of the asynchronous navigator task.
        val pendingRoute =
            mNavigator!!.setDestination(destination, travelMode)

        // Define the action to perform when the SDK has determined the route.
        pendingRoute.setOnResultListener { code ->
            when (code) {
                RouteStatus.OK -> {
                    // Hide the toolbar to maximize the navigation UI.
                    if (actionBar != null) {
                        actionBar!!.hide()
                    }

                    // Register some listeners for navigation events.
                    registerNavigationListeners();

                    // Enable voice audio guidance (through the device speaker).
                    mNavigator!!.setAudioGuidance(Navigator.AudioGuidance.VOICE_ALERTS_AND_GUIDANCE)

                    // Simulate vehicle progress along the route for demo/debug builds.
                    if (BuildConfig.DEBUG) {
                        mNavigator!!
                            .getSimulator()
                            .simulateLocationsAlongExistingRoute(
                                SimulationOptions().speedMultiplier(5f)
                            )
                    }

                    // Start turn-by-turn guidance along the current route.
                    mNavigator!!.startGuidance()
                }

                RouteStatus.NO_ROUTE_FOUND -> displayMessage("Error starting navigation: No route found.")
                RouteStatus.NETWORK_ERROR -> displayMessage("Error starting navigation: Network error.")
                RouteStatus.ROUTE_CANCELED -> displayMessage("Error starting navigation: Route canceled.")
                else -> displayMessage("Error starting navigation: $code")
            }
        }
    }

    /**
     * Registers some event listeners to show a message and take other necessary steps when specific
     * navigation events occur.
     */
    private fun registerNavigationListeners() {
        mArrivalListener =
            Navigator.ArrivalListener { arrivalEvent ->
                displayMessage(
                    "onArrival: You've arrived at a waypoint: "
                            + mNavigator!!.currentRouteSegment.destinationWaypoint.title
                )
                // Start turn-by-turn guidance for the next leg of the route.
                if (arrivalEvent.isFinalDestination) {
                    displayMessage(
                        "onArrival: You've arrived at the final destination."
                    )
                    // Prebaciti na rate parking place
                    navigateToRateParkingPlace()

                } else {
                    mNavigator!!.continueToNextDestination()
                    mNavigator!!.startGuidance()
                }
            }
        // Listens for arrival at a waypoint.
        mNavigator!!.addArrivalListener(mArrivalListener)
    }

    /** Handles the result of the request for location permissions.  */
    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        mLocationPermissionGranted = false
        when (requestCode) {
            PERMISSIONS_REQUEST_ACCESS_FINE_LOCATION -> {
                // If request is canceled, the result arrays are empty.
                if (grantResults.size > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    mLocationPermissionGranted = true
                }
            }
        }
    }

    /**
     * Shows a message on screen and in the log. Used when something goes wrong.
     *
     * @param errorMessage The message to display.
     */
    private fun displayMessage(errorMessage: String) {
        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
        Log.d(TAG, errorMessage)
    }

    // verovatno ce morati i ovo da se menja kao navigateToHomeActivity
    // cet kaze da moze putExtra, ali mozda treba da se prilagodi i activityLauncher u AppNavHost-u
    private fun navigateToRateParkingPlace() {
        stopNavigation()
        val resultIntent = Intent()
        resultIntent.putExtra("navigationComplete", true)
        setResult(RESULT_OK, resultIntent)
        finish() // End the activity
    }

    private fun navigateToHomeActivity() {
        stopNavigation()
        val resultIntent = Intent()
        resultIntent.putExtra("navigationCancelled", true)
        setResult(RESULT_OK, resultIntent)
        finish() // End the activity
    }

    private fun navigateToParkingDetailsActivity() {
        stopNavigation()
        val resultIntent = Intent()
        resultIntent.putExtra("reservationCancelled", true)
        resultIntent.putExtra("parkingId", parkingId)
        setResult(RESULT_OK, resultIntent)
        finish() // End the activity
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.home -> {
                showExitConfirmationDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showExitConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Izlazak iz navigacije")
            .setMessage("Da li zaista želiš da izađeš?\nPritiskom na opciju 'Da' trenutna ruta će biti izgubljena i nećeš moći da se vratiš.")
            .setPositiveButton("Da") { dialog, _ ->
                dialog.dismiss()
                navigateToHomeActivity()
            }
            .setNegativeButton("Ne") { dialog, _ ->
                dialog.dismiss()
                // Ne radi ništa, samo zatvori dijalog
            }
            .create()
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.navigation_menu, menu)
        return true
    }

    private fun stopNavigation() {
        mNavigator?.stopGuidance()        // Zaustavi navigaciju

        mArrivalListener?.let {
            mNavigator?.removeArrivalListener(it)  // Ukloni listener
            mArrivalListener = null
        }

        mNavigator = null

        mNavFragment?.let {
            supportFragmentManager.beginTransaction().remove(it).commitAllowingStateLoss()
        }
        mNavFragment = null
    }

    companion object {
        private val TAG: String = NavigationActivity::class.java.simpleName

        // Define the Sydney Opera House by specifying its place ID.
        //private const val SYDNEY_OPERA_HOUSE = "EiJTZXN0cmUgSmFuamnEhywgS3JhZ3VqZXZhYywgU2VyYmlhIi4qLAoUChIJi73yVDohV0cRpd9ZeSLFV_0SFAoSCdkP4N7bIFdHEWi5JEV4d_oN

        // Set fields for requesting location permission.
        private const val PERMISSIONS_REQUEST_ACCESS_FINE_LOCATION = 1
    }
}