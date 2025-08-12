package com.example.parkfinder

enum class Screen {
    STARTUP,
    LOGIN,
    REGISTRATION,
    HOME,
    ADDNEWCAR,
    BOOKING,
    CARLIST,
    UPDATECAR,
    CHANGEPASSWORD,
    NAVIGATION,
    PARKINGDETAILS,
    PARKINGSEARCH,
    RATEPARKINGPLACE,
    RESERVATIONLIST,
    UPDATEPROFILE,
    PROFILE,
    VERIFICATION,
    CONFIRM_ARRIVAL
}

sealed class NavTarget(val label: String) {
    object HomeActivity : NavTarget(Screen.HOME.name)
    object LoginActivity : NavTarget(Screen.LOGIN.name)
    object StartUpActivity : NavTarget(Screen.STARTUP.name)
    object RegistrationActivity : NavTarget(Screen.REGISTRATION.name)
    object AddNewCarActivity : NavTarget(Screen.ADDNEWCAR.name)
    object BookingActivity : NavTarget(Screen.BOOKING.name)
    object CarListActivity : NavTarget(Screen.CARLIST.name)
    object UpdateCarActivity : NavTarget(Screen.UPDATECAR.name)
    object ChangePasswordActivity : NavTarget(Screen.CHANGEPASSWORD.name)
    object NavigationActivity : NavTarget(Screen.NAVIGATION.name)
    object ParkingDetailsActivity : NavTarget(Screen.PARKINGDETAILS.name)
    object ParkingSearchActivity : NavTarget(Screen.PARKINGSEARCH.name)
    object RateParkingPlaceActivity : NavTarget(Screen.RATEPARKINGPLACE.name)
    object ReservationListActivity : NavTarget(Screen.RESERVATIONLIST.name)
    object UpdateProfileActivity : NavTarget(Screen.UPDATEPROFILE.name)
    object ProfileActivity : NavTarget(Screen.PROFILE.name)
    object VerificationActivity : NavTarget(Screen.VERIFICATION.name)
    object ConfirmArrivalActivity: NavTarget(Screen.CONFIRM_ARRIVAL.name)
}