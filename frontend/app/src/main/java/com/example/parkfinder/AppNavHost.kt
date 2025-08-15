package com.example.parkfinder

import android.app.Activity.RESULT_OK
import android.content.Intent
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navOptions
import com.example.parkfinder.data.DTO.responses.BaseResponse
import com.example.parkfinder.data.DTO.responses.parking.ParkingResponse
import com.example.parkfinder.data.DTO.responses.parkingPlace.ParkingPlaceResponse
import com.example.parkfinder.data.DTO.responses.parkingPlaceStatus.ParkingPlaceStatusResponse
import com.example.parkfinder.data.models.ParkingPlace
import com.example.parkfinder.ui.addNewCar.AddNewCarActivity
import com.example.parkfinder.ui.addNewCar.AddNewCarViewModel
import com.example.parkfinder.ui.booking.BookingActivity
import com.example.parkfinder.ui.booking.BookingViewModel
import com.example.parkfinder.ui.carList.CarListActivity
import com.example.parkfinder.ui.carList.CarListViewModel
import com.example.parkfinder.ui.changePassword.ChangePasswordActivity
import com.example.parkfinder.ui.changePassword.ChangePasswordViewModel
import com.example.parkfinder.ui.confirmArrival.ConfirmArrivalActivity
import com.example.parkfinder.ui.confirmArrival.ConfirmArrivalViewModel
import com.example.parkfinder.ui.home.HomeActivity
import com.example.parkfinder.ui.home.HomeViewModel
import com.example.parkfinder.ui.login.LoginActivity
import com.example.parkfinder.ui.login.LoginViewModel
import com.example.parkfinder.ui.navigation.NavigationActivity
import com.example.parkfinder.ui.parkingDetails.ParkingDetailsActivity
import com.example.parkfinder.ui.parkingDetails.ParkingDetailsViewModel
import com.example.parkfinder.ui.parkingSearch.ParkingSearchActivity
import com.example.parkfinder.ui.parkingSearch.ParkingSearchViewModel
import com.example.parkfinder.ui.rateParkingPlace.RateParkingPlaceActivity
import com.example.parkfinder.ui.rateParkingPlace.RateParkingPlaceViewModel
import com.example.parkfinder.ui.registration.RegistrationActivity
import com.example.parkfinder.ui.registration.RegistrationViewModel
import com.example.parkfinder.ui.reservationList.ReservationListActivity
import com.example.parkfinder.ui.reservationList.ReservationListViewModel
import com.example.parkfinder.ui.startUp.StartUpActivity
import com.example.parkfinder.ui.updateCar.UpdateCarActivity
import com.example.parkfinder.ui.updateCar.UpdateCarViewModel
import com.example.parkfinder.ui.updateUser.UpdateProfileActivity
import com.example.parkfinder.ui.updateUser.UpdateProfileViewModel
import com.example.parkfinder.ui.user.ProfileActivity
import com.example.parkfinder.ui.user.ProfileViewModel
import com.example.parkfinder.ui.verification.VerificationActivity
import com.example.parkfinder.ui.verification.VerificationViewModel
import com.example.parkfinder.util.Availability
import com.example.parkfinder.util.HubViewModel
import com.example.parkfinder.util.SessionManager


@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    startDestination: String,
    hubViewModel: HubViewModel
) {
    val activityLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val navigationComplete =
                result.data?.getBooleanExtra("navigationComplete", false) ?: false

            val navigationCancelled =
                result.data?.getBooleanExtra("navigationCancelled", false) ?: false

            val reservationCancelled =
                result.data?.getBooleanExtra("reservationCancelled", false) ?: false

            if (navigationComplete) {
                navController.navigate(NavTarget.RateParkingPlaceActivity.label, navOptions = navOptions {
                    popUpTo(NavTarget.RateParkingPlaceActivity.label) { inclusive = false }
                    launchSingleTop = true
                })
            } else if (navigationCancelled) {
                navController.navigate(NavTarget.HomeActivity.label, navOptions = navOptions {
                    popUpTo(NavTarget.HomeActivity.label) { inclusive = false }
                    launchSingleTop = true
                })
            } else if (reservationCancelled) {
                val parkingId = result.data?.getStringExtra("parkingId") ?: "0"
                navController.navigate(NavTarget.ParkingDetailsActivity.label + "/" + parkingId, navOptions = navOptions {
                    popUpTo(NavTarget.ParkingDetailsActivity.label + "/" + parkingId) { inclusive = false }
                    launchSingleTop = true
                    restoreState = true
                })
            }
        }
    }

    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = startDestination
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

            val context = LocalContext.current
            val token = SessionManager.getToken(context)
            val userId = SessionManager.getUserIdFromToken(token)

            if (token != null) {
                Log.d("TOKEN", token)
            }
            Log.d("USERID", userId.toString())

            val isDataLoaded = remember { mutableStateOf(false) }

            LaunchedEffect(userId) {
                if (userId != 0L && !isDataLoaded.value) {
                    viewModel.getUser(userId)
                    viewModel.getFrequentlyVisitedParkings(userId)
                    viewModel.getReservationList(userId)
                    isDataLoaded.value = true
                }
            }

            HomeActivity(
                navigator = navController,
                reservationResult = viewModel.reservationResult,
                profileResult = viewModel.profileResult,
                frequentlyVisitedParkingsResult = viewModel.frequentlyVisitedParkingsResult
            )
        }

        composable( route = NavTarget.ParkingSearchActivity.label) {
            val viewModel = viewModel<ParkingSearchViewModel>()
            val parkingPlace = remember { mutableStateOf<ParkingPlace?>(null) }

            val isDataLoaded = remember { mutableStateOf(false) }

            LaunchedEffect(isDataLoaded) {
                if (!isDataLoaded.value) {
                    hubViewModel.onUpdateParkingSearch { updatedParkingPlace ->
                        parkingPlace.value = updatedParkingPlace
                        Log.d("PARKING PLACE UPDATE", parkingPlace.value.toString())
                    }
                    isDataLoaded.value = true
                }
            }

            DisposableEffect(Unit) {
                onDispose {
                    val result = viewModel.getNearestParkingsResult.value

                    if (result is BaseResponse.Content && result.isSuccess) {
                        result.data?.let { parkings ->
                            for (parking in parkings) {
                                hubViewModel.hubConnection.send("LeaveParkingSearchGroup", parking.id)
                                Log.d("PARKING SEARCH GROUP", "Disconnected from group: ${parking.id}")
                            }
                        }
                    }
                }
            }

            ParkingSearchActivity(
                navigator = navController,
                geocodingResult = viewModel.geocodingResult,
                getNearestParkingsResult = viewModel.getNearestParkingsResult,
                setLocation = { pair -> viewModel.setCurrentLocation(pair) },
                getNearestParkings = { lat, lng -> viewModel.getNearestParkings(lat, lng) },
                currentLocation = viewModel.currentLocation,
                onSearch = { address -> viewModel.search(address) },
                showDialog = viewModel.showDialog,
                setShowDialog = { item -> viewModel.setShowDialog( item ) },
                predictionsResult = viewModel.predictionsResult,
                onSearchWithPredictions = { address -> viewModel.searchWithPredictions(address) },
                hubViewModel = hubViewModel,
                parkingPlace = parkingPlace
            )
        }

        composable( route = NavTarget.ParkingDetailsActivity.label + "/{parkingId}") { backStackEntry ->
            val viewModel = viewModel<ParkingDetailsViewModel>()
            val parkingIdString = backStackEntry.arguments?.getString("parkingId")
            val parkingId = parkingIdString?.toLongOrNull()
            val parkingPlace = remember { mutableStateOf<ParkingPlace?>(null) }

            Log.d("PARKINGID", parkingId.toString())

            val isDataLoaded = remember { mutableStateOf(false) }

            LaunchedEffect(parkingId) {
                if (parkingId != null && parkingId != 0L && !isDataLoaded.value) {
                    viewModel.getFullDataAboutParking(parkingId)

                    hubViewModel.hubConnection.send("JoinParkingGroup", parkingId)
                    Log.d("SIGNAL R Details", "Povezan na grupu $parkingId")
                    hubViewModel.onUpdateParkingPlace { updatedParkingPlace ->
                        parkingPlace.value = updatedParkingPlace
                        Log.d("PARKING PLACE UPDATE", parkingPlace.value.toString())
                    }
                    isDataLoaded.value = true
                }
            }

            DisposableEffect(Unit) {
                onDispose {
                    if (parkingId != null && parkingId != 0L) {
                        hubViewModel.hubConnection.send("LeaveParkingGroup", parkingId)
                        Log.d("PARKING GROUP", "Disconnected from group: $parkingId")
                    }
                }
            }

            ParkingDetailsActivity(
                navigator = navController,
                getFullDataAboutParkingResult = viewModel.getFullDataAboutParkingResult,
                parkingId = parkingId,
                parkingPlace = parkingPlace.value
            )
        }

        composable( route = NavTarget.BookingActivity.label + "/{parkingPlaceId}/{parkingId}") { backStackEntry ->
            val context = LocalContext.current

            val token = SessionManager.getToken(context)
            val userId = SessionManager.getUserIdFromToken(token)

            val viewModel = viewModel<BookingViewModel>()
            val parkingPlaceIdString = backStackEntry.arguments?.getString("parkingPlaceId")
            val parkingPlaceId = parkingPlaceIdString?.toLongOrNull()
            val destLatLng = SessionManager.getValue(context, "destLatLng")
            val orgLatLng = SessionManager.getValue(context, "orgLatLng")
            val parkingIdString = backStackEntry.arguments?.getString("parkingId")
            val parkingId = parkingIdString?.toLongOrNull()
            val parkingPlace = remember { mutableStateOf<ParkingPlaceResponse?>(null) }

            Log.d("PARKING PLACE ID", parkingPlaceId.toString())

            val isDataLoaded = remember { mutableStateOf(false) }

            LaunchedEffect(parkingPlaceId, destLatLng, orgLatLng, userId, parkingId) {
                if (parkingPlaceId != null && parkingPlaceId != 0L
                    && destLatLng != null && orgLatLng != null
                    && userId != -1L
                    && parkingId != null && parkingId != 0L
                    && !isDataLoaded.value
                    ) {
                    viewModel.getParkingPlace(parkingPlaceId)
                    viewModel.getPlaceId(destLatLng)
                    viewModel.getDistanceBetweenPlaces(destLatLng, orgLatLng)
                    viewModel.getCarList(userId)

                    hubViewModel.hubConnection.send("JoinParkingPlaceGroup", parkingPlaceId)
                    Log.d("SIGNAL R BOOKING", "Povezan na grupu $parkingPlaceId")
                    hubViewModel.onUpdateStatusParkingPlace { updatedParkingPlace ->
//                        viewModel.setSelectedParkingPlace(
//                            ParkingPlaceResponse(
//                                id = updatedParkingPlace.id,
//                                name = updatedParkingPlace.name,
//                                floorNumber = updatedParkingPlace.floorNumber,
//                                status = ParkingPlaceStatusResponse(
//                                    id = updatedParkingPlace.statusId,
//                                    name = Availability.FREE.ordinal.toString()
//                                ),
//                                rate = updatedParkingPlace.rate
//                            )
//                        )

                        parkingPlace.value = ParkingPlaceResponse(
                            id = updatedParkingPlace.id,
                            name = updatedParkingPlace.name,
                            floorNumber = updatedParkingPlace.floorNumber,
                            status = ParkingPlaceStatusResponse(
                                id = updatedParkingPlace.statusId,
                                name = Availability.FREE.ordinal.toString()
                            ),
                            rate = updatedParkingPlace.rate
                        )

                        Log.d("SIGNAL R POSLE BOOKING", parkingPlace.value.toString())
                    }

                    isDataLoaded.value = true

                    SessionManager.saveString(context, "parkingId", parkingIdString)
                }
            }

            DisposableEffect(Unit) {
                onDispose {
                    if (parkingId != null && parkingId != 0L) {
                        hubViewModel.hubConnection.send("LeaveParkingPlaceGroup", parkingPlaceId)
                        Log.d("PARKING STATUS GROUP", "Disconnected from group: $parkingPlaceId")
                    }
                }
            }

            if (parkingId != null) {
                BookingActivity(
                    navigator = navController,
                    googleMapsResult = viewModel.googleMapsResult,
                    parkingPlaceResult = viewModel.parkingPlaceResult,
                    reservationResult = viewModel.reservationResult,
                    carResult = viewModel.carResult,
                    geocodingReverseResult = viewModel.geocodingReverseResult,
                    doReservation = {
                        if (parkingPlaceId != null) {
                            viewModel.doReservation(userId, parkingPlaceId)
                        }
                    },
                    saveSelectedCar = {
                            car -> viewModel.selectedCarItem.value = car;
                    },
                    isSelectedCar = { viewModel.selectedCarItem.value != null },
                    parkingId = parkingId,
                    parkingPlace = parkingPlace
                )
            }
        }

        composable( route = NavTarget.CarListActivity.label) {
            val viewModel = viewModel<CarListViewModel>()

            val context = LocalContext.current
            val token = SessionManager.getToken(context)
            val userId = SessionManager.getUserIdFromToken(token)

            if (token != null) {
                Log.d("TOKEN", token)
            }
            Log.d("USERID", userId.toString())

            val isDataLoaded = remember { mutableStateOf(false) }

            LaunchedEffect(userId) {
                if (userId != 0L && !isDataLoaded.value) {
                    viewModel.carsAll(userId)
                    isDataLoaded.value = true
                }
            }

            CarListActivity(
                navigator = navController,
                carResult = viewModel.carResult,
                deleteCar = { carId -> viewModel.deleteCar(carId) }
            )
        }

        composable( route = NavTarget.AddNewCarActivity.label) {
            val viewModel = viewModel<AddNewCarViewModel>()

            val context = LocalContext.current
            val token = SessionManager.getToken(context)
            val userId = SessionManager.getUserIdFromToken(token)

            if (token != null) {
                Log.d("TOKEN", token)
            }
            Log.d("USERID", userId.toString())

            val isDataLoaded = remember { mutableStateOf(false) }

            LaunchedEffect(userId) {
                if (userId != 0L && !isDataLoaded.value) {
                    isDataLoaded.value = true
                }
            }

            AddNewCarActivity(
                navigator = navController,
                addCarResult = viewModel.addCarResult,
                updateResult = viewModel.updateResult,
                addCar = { plateNumber, brand, imageUrl -> viewModel.addCar(userId = userId, plateNumber = plateNumber, brand = brand, imageUrl = imageUrl) },
                updateImage = { newCarId, uri -> viewModel.updateImage(newCarId, uri, context) }
            )
        }

        composable( route = NavTarget.ProfileActivity.label) {
            val viewModel = viewModel<ProfileViewModel>()

            val context = LocalContext.current
            val token = SessionManager.getToken(context)
            val userId = SessionManager.getUserIdFromToken(token)

            if (token != null) {
                Log.d("TOKEN", token)
            }
            Log.d("USERID", userId.toString())

            val isDataLoaded = remember { mutableStateOf(false) }

            LaunchedEffect(userId) {
                if (userId != 0L && !isDataLoaded.value) {
                    viewModel.profile(userId)
                    isDataLoaded.value = true
                }
            }

            ProfileActivity(
                navigator = navController,
                profileResult = viewModel.profileResult
            )
        }

        composable( route = NavTarget.UpdateProfileActivity.label) {
            val viewModel = viewModel<UpdateProfileViewModel>()

            val context = LocalContext.current
            val token = SessionManager.getToken(context)
            val userId = SessionManager.getUserIdFromToken(token)

            if (token != null) {
                Log.d("TOKEN", token)
            }
            Log.d("USERID", userId.toString())

            val isDataLoaded = remember { mutableStateOf(false) }

            LaunchedEffect(userId) {
                if (userId != 0L && !isDataLoaded.value) {
                    viewModel.profile(userId)
                    isDataLoaded.value = true
                }
            }

            UpdateProfileActivity(
                navigator = navController,
                profileResult = viewModel.profileResult,
                updateProfile = { id, name, lastName, password, number ->
                    viewModel.updateProfile(
                        id = id,
                        name = name,
                        lastName = lastName,
                        password = password,
                        phoneNumber = number
                    )
                },
                updateImage = { id, uri, context ->
                    viewModel.updateImage(
                        id = id,
                        fileUri = uri,
                        context = context
                    )
                },
                userId = userId
            )
        }

        composable( route = NavTarget.ChangePasswordActivity.label) {
            val viewModel = viewModel<ChangePasswordViewModel>()

            val context = LocalContext.current
            val token = SessionManager.getToken(context)
            val userId = SessionManager.getUserIdFromToken(token)

            if (token != null) {
                Log.d("TOKEN", token)
            }
            Log.d("USERID", userId.toString())

            val isDataLoaded = remember { mutableStateOf(false) }

            LaunchedEffect(userId) {
                if (userId != 0L && !isDataLoaded.value) {
                    isDataLoaded.value = true
                }
            }

            ChangePasswordActivity(
                navigator = navController,
                userId = userId,
                updateResult = viewModel.updateResult,
                verifyPassword = { id, password -> viewModel.verifyPassword(id = id, password = password) },
                verifyResult = viewModel.verifyResult,
                updatePassword = { id, name, lastName, password, phoneNumber ->
                    viewModel.UpdateUserPassword(id = id, name = name, lastName = lastName, password = password, phoneNumber = phoneNumber)}
            )
        }

        composable( route = NavTarget.RateParkingPlaceActivity.label + "/{parkingPlaceId}/{parkingId}") { backStackEntry ->
            val viewModel = viewModel<RateParkingPlaceViewModel>()

            val context = LocalContext.current
            val token = SessionManager.getToken(context)
            val userId = SessionManager.getUserIdFromToken(token)

            val parkingIdString = backStackEntry.arguments?.getString("parkingId")
            val parkingId = parkingIdString?.toLongOrNull()

            val parkingPlaceIdString = backStackEntry.arguments?.getString("parkingPlaceId")
            val parkingPlaceId = parkingPlaceIdString?.toLongOrNull()

            Log.d("RATE PARKING PLACE: PARKING ID", parkingId.toString())
            Log.d("RATE PARKING PLACE: PARKING PLACE ID", parkingPlaceId.toString())

            if (token != null) {
                Log.d("TOKEN", token)
            }
            Log.d("USERID", userId.toString())

            val isDataLoaded = remember { mutableStateOf(false) }

            LaunchedEffect(userId) {
                if (userId != 0L && parkingId != null && parkingPlaceId != null && !isDataLoaded.value) {
                    viewModel.getParking(parkingId)
                    viewModel.getParkingPlace(parkingPlaceId)
                    isDataLoaded.value = true
                }
            }

            RateParkingPlaceActivity(
                navigator = navController,
                getParkingResult = viewModel.getParkingResult,
                getParkingPlaceResult = viewModel.getParkingPlaceResult,
                updateParkingPlaceRateResult = viewModel.updateParkingPlaceRateResult,
                onUpdateRate = { placeId, rate -> viewModel.updateParkingPlaceRate(placeId, rate) }
            )
        }

        composable( route = NavTarget.ReservationListActivity.label) {
            val viewModel = viewModel<ReservationListViewModel>()

            val context = LocalContext.current
            val token = SessionManager.getToken(context)
            val userId = SessionManager.getUserIdFromToken(token)

            if (token != null) {
                Log.d("TOKEN", token)
            }
            Log.d("USERID", userId.toString())

            val isDataLoaded = remember { mutableStateOf(false) }

            LaunchedEffect(userId) {
                if (userId != 0L && !isDataLoaded.value) {
                    viewModel.reservationAll(userId)
                    isDataLoaded.value = true
                }
            }

            ReservationListActivity(
                navigator = navController,
                reservationResult = viewModel.reservationResult,
                onDelete = { id -> viewModel.deleteReservation(id) },
                deleteReservationResult = viewModel.deleteReservationResult
            )
        }

        composable( route = NavTarget.UpdateCarActivity.label + "/{carId}") { backStackEntry ->
            val viewModel = viewModel<UpdateCarViewModel>()

            val context = LocalContext.current
            val carIdString = backStackEntry.arguments?.getString("carId")
            val carId = carIdString?.toLongOrNull()

            val isDataLoaded = remember { mutableStateOf(false) }

            LaunchedEffect(carId) {
                if (carId != null  && !isDataLoaded.value) {
                    viewModel.getCar(carId)
                    isDataLoaded.value = true
                }
            }

            UpdateCarActivity(
                navigator = navController,
                carResult = viewModel.carResult,
                updateResult = viewModel.updateResult,
                updateCar = { id, plateNumber, brand, url -> viewModel.updateCar(id = id, plateNumber = plateNumber, brand = brand, imageUrl = url, context = context)},
                updateCarWithImage = { id, plateNumber, brand, url -> viewModel.updateCarWithImage(id = id, plateNumber = plateNumber, brand = brand, imageUrl = url, context = context)}
            )
        }

        composable( route = NavTarget.NavigationActivity.label) {
            val context = LocalContext.current
            LaunchedEffect(Unit) {
                val intent = Intent(context, NavigationActivity::class.java)
                activityLauncher.launch(intent)
            }
        }

        composable( route = NavTarget.ConfirmArrivalActivity.label + "/{parkingPlaceId}/{parkingId}/{reservationId}") { backStackEntry ->
            val viewModel = viewModel<ConfirmArrivalViewModel>()

            val context = LocalContext.current
            val token = SessionManager.getToken(context)
            val userId = SessionManager.getUserIdFromToken(token)

            val parkingIdString = backStackEntry.arguments?.getString("parkingId")
            val parkingId = parkingIdString?.toLongOrNull()

            val parkingPlaceIdString = backStackEntry.arguments?.getString("parkingPlaceId")
            val parkingPlaceId = parkingPlaceIdString?.toLongOrNull()

            val reservationIdString = backStackEntry.arguments?.getString("reservationId")
            val reservationId = reservationIdString?.toLongOrNull()

            Log.d("RATE PARKING PLACE: PARKING ID", parkingId.toString())
            Log.d("RATE PARKING PLACE: PARKING PLACE ID", parkingPlaceId.toString())
            Log.d("RATE PARKING PLACE: PARKING PLACE ID", reservationId.toString())

            if (token != null) {
                Log.d("TOKEN", token)
            }
            Log.d("USERID", userId.toString())

            val isDataLoaded = remember { mutableStateOf(false) }

            LaunchedEffect(userId) {
                if (userId != 0L && parkingId != null && reservationId != null && parkingPlaceId != null && !isDataLoaded.value) {
                    viewModel.getParking(parkingId)
                    viewModel.getParkingPlace(parkingPlaceId)
                    viewModel.getReservationById(reservationId)
                    isDataLoaded.value = true
                }
            }

            ConfirmArrivalActivity(
                navigator = navController,
                getParkingResult = viewModel.getParkingResult,
                getParkingPlaceResult = viewModel.getParkingPlaceResult,
                getReservationResult = viewModel.reservationResult,
                updateParkingPlaceRateResult = viewModel.updateParkingPlaceRateResult,
                onUpdateRate = { placeId, rate -> viewModel.updateParkingPlaceRate(placeId, rate) }
            )
        }
    }
}
