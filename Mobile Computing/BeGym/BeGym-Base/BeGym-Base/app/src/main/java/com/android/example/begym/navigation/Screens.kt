package com.android.example.begym.navigation

sealed class Screens(val route: String) {
    object Login : Screens("login_screen")
    object BeGym : Screens("home_screen/{username}")
    object Signup : Screens("signup_screen")
    object Profile : Screens("profile_screen/{username}")
    object Records : Screens("records_screen/{username}")
    object TopRecords : Screens("topRecords_screen/{username}")
}