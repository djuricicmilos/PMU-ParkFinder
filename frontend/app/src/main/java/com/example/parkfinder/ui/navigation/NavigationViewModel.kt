package com.example.parkfinder.ui.navigation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.google.android.libraries.navigation.NavigationApi
import com.google.android.libraries.navigation.Navigator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class NavigationViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    private var navigator: Navigator? = null

    init {
        initializeNavigator()
    }

    private fun initializeNavigator() {
        NavigationApi.getNavigator(Application(), object : NavigationApi.NavigatorListener {
            override fun onNavigatorReady(navigator: Navigator) {
                this@NavigationViewModel.navigator = navigator
                _uiState.value = UiState(message = "Navigator ready.", navigatorState = NavigatorState.Ready)
            }

            override fun onError(errorCode: Int) {
                val errorMessage = when (errorCode) {
                    NavigationApi.ErrorCode.NOT_AUTHORIZED -> "API key is invalid or not authorized."
                    NavigationApi.ErrorCode.TERMS_NOT_ACCEPTED -> "User did not accept the terms of use."
                    NavigationApi.ErrorCode.NETWORK_ERROR -> "Network error."
                    NavigationApi.ErrorCode.LOCATION_PERMISSION_MISSING -> "Location permission is missing."
                    else -> "Error code: $errorCode"
                }
                _uiState.value = UiState(errorMessage = errorMessage, navigatorState = NavigatorState.Error)
            }
        })
    }

    fun navigateToPlace(placeId: String) {
//        navigator?.navigateToPlace(placeId, RoutingOptions().apply {
//            travelMode(RoutingOptions.TravelMode.DRIVING)
//        })
    }
}

data class UiState(
    val message: String? = null,
    val errorMessage: String? = null,
    val navigatorState: NavigatorState = NavigatorState.Loading
)

enum class NavigatorState {
    Loading,
    Ready,
    Error
}
