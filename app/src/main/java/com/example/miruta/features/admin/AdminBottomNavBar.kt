package com.example.miruta.features.admin

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Monitor
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.miruta.core.theme.ui.OrangeApp

@Composable
fun AdminBottomNavBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = Color.White,
        contentColor = Color.Gray
    ) {
        NavigationBarItem(
            selected = currentRoute == "admin_monitor" || currentRoute == "admin_home",
            onClick = {
                if (currentRoute != "admin_monitor" && currentRoute != "admin_home") {
                    navController.navigate("admin_monitor") {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
            label = { Text("Monitor") },
            colors = NavigationBarItemDefaults.colors(selectedIconColor = OrangeApp, selectedTextColor = OrangeApp, indicatorColor = Color(0xFFFFF3E0))
        )

        NavigationBarItem(
            selected = currentRoute == "admin_reports",
            onClick = {
                if (currentRoute != "admin_reports") {
                    navController.navigate("admin_reports") {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            icon = { Icon(Icons.Default.Assessment, contentDescription = "Reportes") },
            label = { Text("Reportes") },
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
                    navController.navigate("profile_settings") {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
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
