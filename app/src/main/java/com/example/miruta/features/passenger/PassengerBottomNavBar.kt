package com.example.miruta.features.passenger

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

import com.example.miruta.core.navigation.Screen

@Composable
fun PassengerBottomNavBar(navController: NavController) {
    val OrangeApp = Color(0xFFF57C00)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = Color.White,
        contentColor = Color.Gray
    ) {
        NavigationBarItem(
            selected = currentRoute == Screen.PassengerHome.route,
            onClick = {
                if (currentRoute != Screen.PassengerHome.route) {
                    navController.navigate(Screen.PassengerHome.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
            label = { Text("Inicio") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = OrangeApp,
                selectedTextColor = OrangeApp,
                indicatorColor = Color(0xFFFFF3E0)
            )
        )

        NavigationBarItem(
            selected = currentRoute == Screen.FavoriteRoutes.route,
            onClick = {
                if (currentRoute != Screen.FavoriteRoutes.route) {
                    navController.navigate(Screen.FavoriteRoutes.route) {
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            icon = { Icon(Icons.Default.Favorite, contentDescription = "Favoritos") },
            label = { Text("Favoritos") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = OrangeApp,
                selectedTextColor = OrangeApp,
                indicatorColor = Color(0xFFFFF3E0)
            )
        )

        NavigationBarItem(
            selected = currentRoute == Screen.Profile.route,
            onClick = {
                if (currentRoute != Screen.Profile.route) {
                    navController.navigate(Screen.Profile.route) {
                        launchSingleTop = true
                        restoreState = true
                    }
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
