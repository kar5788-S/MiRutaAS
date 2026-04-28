package com.example.miruta.features.driver

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.miruta.features.driver.components.SeccionEstadisticas
import com.example.miruta.features.driver.components.VistaEnRuta
import com.example.miruta.features.driver.components.VistaInactiva
import com.example.miruta.features.driver.components.DriverBottomNavBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ControlPanelScreen(
    navController: NavController,
    viewModel: ControlPanelViewModel = viewModel()
) {
    Scaffold(
        topBar = {
            Text(
                text = "Panel de Control",
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )
        },
        // AQUÍ CONECTAMOS LA BARRA DE NAVEGACIÓN
        bottomBar = { DriverBottomNavBar(navController) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Lógica de vistas que ya tienes en tu ViewModel
            if (viewModel.enRuta) {
                VistaEnRuta(viewModel)
            } else {
                VistaInactiva(viewModel.rutaActual, viewModel)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Sección de estadísticas del día
            SeccionEstadisticas(viajes = 5) // El número vendrá de tu historial

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
