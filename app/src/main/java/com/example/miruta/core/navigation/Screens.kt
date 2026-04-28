package com.example.miruta.core.navigation

sealed class Screen(val route: String) {
    // Auth
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")

    // Passenger
    object PassengerHome : Screen("passenger_home")
    object FavoriteRoutes : Screen("favorite_routes")

    // Driver
    object DriverHome : Screen("driver_home")
    object DriverHistory : Screen("driver_history")

    // Admin
    object AdminHome : Screen("admin_home")
    object AdminReports : Screen("admin_reports")

    // Profile (shared)
    object Profile : Screen("profile")
}