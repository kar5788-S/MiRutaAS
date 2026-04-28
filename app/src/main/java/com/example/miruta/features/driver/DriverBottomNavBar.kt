package com.example.miruta.features.driver.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun DriverBottomNavBar(navController: NavController) {
    val OrangeApp = Color(0xFFF57C00)

    // Obtenemos la ruta actual para saber qué botón iluminar
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = Color.White,
        contentColor = Color.Gray
    ) {
        NavigationBarItem(
            selected = currentRoute == "driver_panel",
            onClick = {
                if (currentRoute != "driver_panel") {
                    navController.navigate("driver_panel") {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            icon = { Icon(Icons.Default.Dashboard, contentDescription = "Panel") },
            label = { Text("Panel") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = OrangeApp,
                selectedTextColor = OrangeApp,
                indicatorColor = Color(0xFFFFF3E0)
            )
        )

        NavigationBarItem(
            selected = currentRoute == "driver_history",
            onClick = {
                if (currentRoute != "driver_history") {
                    navController.navigate("driver_history")
                }
            },
            icon = { Icon(Icons.Default.History, contentDescription = "Historial") },
            label = { Text("Historial") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = OrangeApp,
                selectedTextColor = OrangeApp,
                indicatorColor = Color(0xFFFFF3E0)
            )
        )

        NavigationBarItem(
            selected = currentRoute == "profile_settings",
            onClick = {
                if (currentRoute != "profile_settings") {
                    navController.navigate("profile_settings")
                }
            },
            icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
            label = { Text("Perfil") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = OrangeApp,
                selectedTextColor = OrangeApp,
                indicatorColor = Color(0xFFFFF3E0)
            )
        )
    }
}