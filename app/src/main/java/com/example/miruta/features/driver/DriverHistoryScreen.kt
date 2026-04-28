package com.example.miruta.features.driver

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

// Colores consistentes
private val OrangeApp = Color(0xFFF57C00)
private val BgLight = Color(0xFFFDFBFA)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverHistoryScreen(navController: NavController) {
    // Datos simulados según tu imagen
    val viajes = listOf(
        ViajeHistorial("Zacatlán - Huauchinango", "15/10/2023", "08:30 AM - 09:45 AM", "Finalizado"),
        ViajeHistorial("Huauchinango - Zacatlán", "15/10/2023", "10:30 AM - 11:45 AM", "Finalizado"),
        ViajeHistorial("Zacatlán - Chignahuapan", "14/10/2023", "07:00 AM - 07:45 AM", "Cancelado"),
        ViajeHistorial("Chignahuapan - Zacatlán", "14/10/2023", "08:15 AM - 09:00 AM", "Finalizado")
    )

    Scaffold(
        topBar = {
            Text(
                text = "Historial de Viajes",
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )
        },
        bottomBar = { DriverBottomNavBar(navController) } // Barra específica del chofer
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(BgLight)
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            items(viajes) { viaje ->
                CardViajeHistorial(viaje)
            }
        }
    }
}

@Composable
fun CardViajeHistorial(viaje: ViajeHistorial) {
    val statusColor = if (viaje.status == "Finalizado") Color(0xFF2E7D32) else Color.Red

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFFFFF3E0), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Route, contentDescription = null, tint = OrangeApp)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(viaje.ruta, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("${viaje.fecha} • ${viaje.horario}", color = Color.Gray, fontSize = 12.sp)
            }

            Text(
                text = viaje.status,
                color = statusColor,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier
                    .background(statusColor.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

data class ViajeHistorial(val ruta: String, val fecha: String, val horario: String, val status: String)

@Composable
fun DriverBottomNavBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(containerColor = Color.White) {
        NavigationBarItem(
            selected = currentRoute == "driver_panel",
            onClick = { navController.navigate("driver_panel") { launchSingleTop = true } },
            icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
            label = { Text("Panel") }
        )
        NavigationBarItem(
            selected = currentRoute == "driver_history",
            onClick = { navController.navigate("driver_history") { launchSingleTop = true } },
            icon = { Icon(Icons.Default.History, contentDescription = null) },
            label = { Text("Historial") }
        )
        NavigationBarItem(
            selected = currentRoute == "profile_settings",
            onClick = { navController.navigate("profile_settings") { launchSingleTop = true } },
            icon = { Icon(Icons.Default.Person, contentDescription = null) },
            label = { Text("Perfil") }
        )
    }
}