package com.example.miruta.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.miruta.features.splash.SplashScreen
import com.example.miruta.features.login.LoginScreen
import com.example.miruta.features.register.RegisterScreen
import com.example.miruta.features.forgot.ForgotPasswordScreen
import com.example.miruta.features.passenger.PassengerHomeScreen
import com.example.miruta.features.passenger.PassengerFavoritesScreen
import com.example.miruta.features.driver.ControlPanelScreen as DriverHomeScreen
import com.example.miruta.features.admin.AdminMonitorScreen as AdminHomeScreen
import com.example.miruta.features.profile.ProfileSettingsScreen
import com.example.miruta.core.navigation.Screen
import com.example.miruta.features.driver.ControlPanelScreen
import com.example.miruta.features.driver.DriverHistoryScreen

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        // Pantallas de autenticación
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

        // Pantallas de pasajero
        composable(Screen.PassengerHome.route) {
            PassengerHomeScreen(navController)
        }

        // 2. Rutas exactas para que la barra inferior funcione sin errores
        composable("passenger_favorites") {
            PassengerFavoritesScreen(navController)
        }
        composable("profile_settings") { // <-- 3. Pantalla de perfil integrada
            ProfileSettingsScreen(navController)
        }

        // Pantallas de conductor
        composable(Screen.DriverHome.route) {
            DriverHomeScreen(navController)
        }

        // Pantallas de administrador
        composable(Screen.AdminHome.route) {
            AdminHomeScreen(navController)
        }
        composable("driver_panel") {
            ControlPanelScreen(navController)
        }
        composable("driver_history") {
            DriverHistoryScreen(navController) // La pantalla con la lista de viajes que diseñamos
        }
    }
}