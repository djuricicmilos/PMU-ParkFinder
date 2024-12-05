package com.example.parkfinder

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.parkfinder.ui.home.HomeActivity
import com.example.parkfinder.ui.home.HomeViewModel
import com.example.parkfinder.ui.login.LoginActivity
import com.example.parkfinder.ui.login.LoginViewModel
import com.example.parkfinder.ui.parkingSearch.ParkingSearchActivity
import com.example.parkfinder.ui.parkingSearch.ParkingSearchViewModel
import com.example.parkfinder.ui.registration.RegistrationActivity
import com.example.parkfinder.ui.registration.RegistrationViewModel
import com.example.parkfinder.ui.startUp.StartUpActivity
import com.example.parkfinder.ui.verification.VerificationActivity
import com.example.parkfinder.ui.verification.VerificationViewModel
import com.example.parkfinder.util.SessionManager


@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController
) {

    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = NavTarget.StartUpActivity.label
    ) {
        composable(route = NavTarget.StartUpActivity.label) {
            StartUpActivity(
                navigator = navController
            )
        }

        composable(route = NavTarget.LoginActivity.label) {
            val viewModel = viewModel<LoginViewModel>()
            LoginActivity(
                navigator = navController,
                doLogin = { email, password -> viewModel.login( email, password ) },
                loginResult = viewModel._loginResult
            )
        }

        composable(route = NavTarget.RegistrationActivity.label) {
            val viewModel = viewModel<RegistrationViewModel>()
            RegistrationActivity(
                navigator = navController,
                doRegister = { firstName, lastName, email, password -> viewModel.register( firstName, lastName, email, password ) },
                registerResult = viewModel.registerResult
            )
        }

        composable( route = NavTarget.VerificationActivity.label + "/{userEmail}") { backStackEntry ->
            val viewModel = viewModel<VerificationViewModel>()
            val userEmail = backStackEntry.arguments?.getString("userEmail")

            VerificationActivity(
                navigator = navController,
                verifyResult = viewModel.verifyResult,
                userEmail = userEmail,
                doVerify = { email, code -> viewModel.verify(email, code) }
            )
        }

        composable( route = NavTarget.HomeActivity.label) {
            val viewModel = viewModel<HomeViewModel>()

            val token = SessionManager.getToken(LocalContext.current)
            val userId = SessionManager.getUserIdFromToken(token)

            if(userId != 0L) {
                viewModel.getUser(userId)
                viewModel.getCarList(userId)
                viewModel.getReservationList(userId)
            }

            HomeActivity(
                navigator = navController,
                reservationResult = viewModel.reservationResult,
                profileResult = viewModel.profileResult,
                carListResult = viewModel.carResult
            )
        }

        composable( route = NavTarget.ParkingSearchActivity.label) {
            val viewModel = viewModel<ParkingSearchViewModel>()

            ParkingSearchActivity(
                navigator = navController,
                geocodingResult = viewModel.geocodingResult,
                getNearestParkingsResult = viewModel.getNearestParkingsResult,
                setLocation = { pair -> viewModel.setCurrentLocation(pair) },
                getNearestParkings = { lat, lng -> viewModel.getNearestParkings(lat, lng) },
                onSearch = { address -> viewModel.search(address) },
            )
        }
    }
}
