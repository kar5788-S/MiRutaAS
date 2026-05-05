package com.example.miruta.features.driver

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.miruta.features.driver.components.DriverBottomNavBar

private val OrangeApp = Color(0xFFF57C00)
private val BgLight = Color(0xFFFDFBFA)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ControlPanelScreen(
    navController: NavController,
    viewModel: ControlPanelViewModel = viewModel()
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Panel de Control",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 28.sp,
                        color = Color.Black
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgLight)
            )
        },
        bottomBar = { DriverBottomNavBar(navController) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BgLight)
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Lógica original de estados respetada
            if (viewModel.enRuta) {
                VistaEnRuta(viewModel)
            } else {
                VistaInactiva(viewModel)
            }

            Spacer(modifier = Modifier.weight(1f))

            // Estadísticas fijas al fondo
            SeccionEstadisticasNueva()

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// --- VISTA 1: CHOFER INACTIVO (ESPERANDO EN LA BASE) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VistaInactiva(viewModel: ControlPanelViewModel) {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.DirectionsBus, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.LightGray)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Inactivo", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Text("Selecciona el sentido para comenzar", fontSize = 14.sp, color = Color.Gray)
        }
    }

    Spacer(modifier = Modifier.height(24.dp))

    Text(
        text = "Seleccionar Ruta",
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = Color.DarkGray,
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
    )

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = viewModel.rutaActual.ifEmpty { "Sentido de la ruta..." },
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color.LightGray,
                focusedBorderColor = OrangeApp,
                unfocusedTextColor = if (viewModel.rutaActual.isEmpty()) Color.Gray else Color.Black
            )
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            viewModel.rutasDisponibles.forEach { seleccion ->
                DropdownMenuItem(
                    text = { Text(seleccion) },
                    onClick = {
                        viewModel.seleccionarRuta(seleccion)
                        expanded = false
                    }
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(24.dp))

    Button(
        onClick = {
            if (viewModel.rutaActual.isNotEmpty()) viewModel.iniciarViaje()
            else Toast.makeText(context, "Selecciona una ruta primero", Toast.LENGTH_SHORT).show()
        },
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = if (viewModel.rutaActual.isNotEmpty()) OrangeApp else Color.LightGray)
    ) {
        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Iniciar Vuelta", fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Emergencia siempre visible
    BotonEmergencia(viewModel)
}

// --- VISTA 2: CHOFER EN RUTA (MANEJANDO) ---
@Composable
fun VistaEnRuta(viewModel: ControlPanelViewModel) {
    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)), // Fondo verde claro
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.DirectionsBus, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color(0xFF4CAF50))
            Spacer(modifier = Modifier.height(8.dp))
            Text("En Ruta", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
            Text(viewModel.rutaActual, fontSize = 14.sp, color = Color(0xFF388E3C), fontWeight = FontWeight.Medium)
        }
    }

    Spacer(modifier = Modifier.height(24.dp))

    // Botón de Tráfico / Retraso (Solo aparece manejando)
    Button(
        onClick = {
            viewModel.reportarRetraso()
            Toast.makeText(context, "Aviso de tráfico enviado a pasajeros", Toast.LENGTH_SHORT).show()
        },
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB300)) // Amarillo Ambar
    ) {
        Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Black)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Reportar Tráfico / Retraso", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Botón Finalizar Vuelta
    Button(
        onClick = { viewModel.finalizarViaje() },
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0)), // Gris neutro para no competir con el rojo
    ) {
        Icon(Icons.Default.Stop, contentDescription = null, tint = Color.Black)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Finalizar Vuelta", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Emergencia
    BotonEmergencia(viewModel)
}

@Composable
fun BotonEmergencia(viewModel: ControlPanelViewModel) {
    val context = LocalContext.current
    Button(
        onClick = {
            viewModel.activarEmergencia()
            Toast.makeText(context, "Activando protocolo de emergencia", Toast.LENGTH_LONG).show()
        },
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)) // Rojo intenso
    ) {
        Icon(Icons.Default.Emergency, contentDescription = null, tint = Color.White)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Emergencia", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

// --- ESTADÍSTICAS DEL DÍA ---
@Composable
fun SeccionEstadisticasNueva() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.BarChart, contentDescription = null, tint = OrangeApp)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Estadísticas del Día", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DashboardStatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Sync, iconTint = Color(0xFF1976D2), iconBg = Color(0xFFE3F2FD),
                value = "2", label = "Vueltas Hoy"
            )
            DashboardStatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Timer, iconTint = OrangeApp, iconBg = Color(0xFFFFF3E0),
                value = "3.5h", label = "Tiempo Activo"
            )
        }
    }
}

@Composable
fun DashboardStatCard(modifier: Modifier = Modifier, icon: ImageVector, iconTint: Color, iconBg: Color, value: String, label: String) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(modifier = Modifier.size(36.dp).background(iconBg, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = label, fontSize = 12.sp, color = Color.Gray)
        }
    }
}