package com.example.miruta.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.miruta.features.admin.AdminMonitorScreen
import com.example.miruta.features.admin.AdminReportsScreen
import com.example.miruta.features.driver.ControlPanelScreen
import com.example.miruta.features.driver.DriverHistoryScreen
import com.example.miruta.features.forgot.ForgotPasswordScreen
import com.example.miruta.features.login.LoginScreen
import com.example.miruta.features.passenger.PassengerFavoritesScreen
import com.example.miruta.features.passenger.PassengerHomeScreen
import com.example.miruta.features.passenger.PassengerViewModel
import com.example.miruta.features.privacy.PrivacySecurityScreen
import com.example.miruta.features.privacy.TermsAndConditionsScreen
import com.example.miruta.features.profile.EditPersonalDataScreen
import com.example.miruta.features.profile.NotificationsSettingsScreen
import com.example.miruta.features.profile.ProfileSettingsScreen
import com.example.miruta.features.register.RegisterScreen
import com.example.miruta.features.splash.SplashScreen

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    // Instancia única compartida del ViewModel para Pasajeros
    val passengerViewModel: PassengerViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController)
        }
        composable(Screen.Login.route) {
            LoginScreen(navController)
        }
        composable(Screen.Register.route) {
            RegisterScreen(navController)
        }
        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(navController)
        }
        
        // Pasajero
        composable(Screen.PassengerHome.route) {
            PassengerHomeScreen(navController, passengerViewModel)
        }
        composable(Screen.FavoriteRoutes.route) {
            PassengerFavoritesScreen(navController, passengerViewModel)
        }
        
        // Conductor
        composable(Screen.DriverHome.route) {
            ControlPanelScreen(navController)
        }
        composable(Screen.DriverHistory.route) {
            DriverHistoryScreen(navController)
        }
        
        // Administrador
        composable(Screen.AdminHome.route) {
            AdminMonitorScreen(navController)
        }
        composable(Screen.AdminReports.route) {
            AdminReportsScreen(navController)
        }
        
        // Perfil y Ajustes
        composable(Screen.Profile.route) {
            ProfileSettingsScreen(navController)
        }
        composable(Screen.EditPersonalData.route) {
            EditPersonalDataScreen(navController)
        }
        composable(Screen.NotificationsSettings.route) {
            NotificationsSettingsScreen(navController)
        }
        composable(Screen.PrivacySettings.route) {
            PrivacySecurityScreen(navController)
        }
        composable(Screen.TermsConditions.route) {
            TermsAndConditionsScreen(navController)
        }
    }
}
