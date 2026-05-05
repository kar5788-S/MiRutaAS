package com.example.miruta.core.navigation

sealed class Screen(val route: String) {
    // Auth
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")

    // Passenger
    object PassengerHome : Screen("passenger_home")
    object FavoriteRoutes : Screen("passenger_favorites")

    // Driver
    object DriverHome : Screen("driver_panel")
    object DriverHistory : Screen("driver_history")

    // Admin
    object AdminHome : Screen("admin_monitor")
    object AdminReports : Screen("admin_reports")

    // Profile (shared)
    object Profile : Screen("profile_settings")
    object EditPersonalData : Screen("edit_personal_data")
    object NotificationsSettings : Screen("notifications_settings")
    object PrivacySettings : Screen("privacy_settings")
    object TermsConditions : Screen("terms_conditions")
}