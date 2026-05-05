package com.example.miruta.features.driver

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.miruta.features.driver.components.DriverBottomNavBar

private val OrangeApp = Color(0xFFF57C00)
private val BgLight = Color(0xFFFDFBFA)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverHistoryScreen(navController: NavController) {
    var selectedPeriod by remember { mutableStateOf(0) }
    val periods = listOf("Hoy", "Semana", "Mes")

    // Datos simulados adaptados a la realidad de las "Vueltas"
    val viajes = listOf(
        ViajeHistorial("Vuelta 4", "Unidad 120", "15/10/2023", "02:30 PM - 04:00 PM", "En Ruta"),
        ViajeHistorial("Vuelta 3", "Unidad 120", "15/10/2023", "12:00 PM - 01:45 PM", "Finalizado"),
        ViajeHistorial("Vuelta 2", "Unidad 120", "15/10/2023", "09:30 AM - 11:15 AM", "Finalizado"),
        ViajeHistorial("Vuelta 1", "Unidad 125", "15/10/2023", "06:00 AM - 07:45 AM", "Finalizado") // Aquí usamos otra unidad de ejemplo
    )

    Scaffold(
        topBar = {
            // TopBar ultra limpio, sin iconos que estorben
            TopAppBar(
                title = { Text("Historial de Vueltas", fontWeight = FontWeight.ExtraBold, fontSize = 28.sp) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BgLight)
            )
        },
        bottomBar = { DriverBottomNavBar(navController) }
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(BgLight)
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp)
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SummaryCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Sync, iconTint = Color(0xFF1976D2), iconBg = Color(0xFFE3F2FD),
                            value = "3", label = "Vueltas Completas" // Cambiamos Viajes por Vueltas
                        )
                        SummaryCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Schedule, iconTint = OrangeApp, iconBg = Color(0xFFFFF3E0),
                            value = "1h 45m", label = "Tiempo por Vuelta"
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SummaryCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.CheckCircle, iconTint = Color(0xFF388E3C), iconBg = Color(0xFFE8F5E9),
                            value = "100%", label = "Puntualidad Bases" // Útil para que sepa si los checadores lo penalizan
                        )
                        SummaryCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Timer, iconTint = Color(0xFF009688), iconBg = Color(0xFFE0F2F1),
                            value = "5.5 hrs", label = "Horas Manejadas" // Mejor que "Distancia" para un trabajador
                        )
                    }
                }
            }

            // 2. PERÍODO (Filtro para la lista de abajo)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    periods.forEachIndexed { index, title ->
                        val isSelected = selectedPeriod == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) OrangeApp else Color.White)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) OrangeApp else Color.LightGray,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedPeriod = index }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                color = if (isSelected) Color.White else Color.Gray,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            // 3. TÍTULO DE LA LISTA
            item {
                Text(
                    text = "Detalle de Vueltas",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 12.dp, top = 8.dp)
                )
            }

            // 4. LISTA DE VUELTAS
            items(viajes) { viaje ->
                CardViajeHistorial(viaje)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

// Componente del Resumen
@Composable
fun SummaryCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    value: String,
    label: String
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier.size(32.dp).background(iconBg, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = label, fontSize = 12.sp, color = Color.Gray, lineHeight = 14.sp)
        }
    }
}

// Tarjeta Adaptada a Vueltas y Unidades
@Composable
fun CardViajeHistorial(viaje: ViajeHistorial) {
    val isEnRuta = viaje.status == "En Ruta"
    val statusColor = if (isEnRuta) OrangeApp else if (viaje.status == "Finalizado") Color(0xFF2E7D32) else Color.Red
    val statusBg = statusColor.copy(alpha = 0.1f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp),
        shape = RoundedCornerShape(12.dp),
        border = if (isEnRuta) BorderStroke(1.dp, OrangeApp) else null // Resalta si está en ruta actualmente
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono
            Box(
                modifier = Modifier.size(40.dp).background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.DirectionsBus, contentDescription = null, tint = Color.DarkGray)
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Textos centrales
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(viaje.vuelta, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    // Pequeña etiqueta gris para la Unidad
                    Text(
                        text = viaje.unidad,
                        fontSize = 11.sp,
                        color = Color.DarkGray,
                        modifier = Modifier.background(Color(0xFFEEEEEE), RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text("${viaje.fecha} • ${viaje.horario}", color = Color.Gray, fontSize = 12.sp)
            }

            // Status
            Text(
                text = viaje.status,
                color = statusColor,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier
                    .background(statusBg, RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

// El modelo de datos cambia para reflejar la realidad del chofer
data class ViajeHistorial(
    val vuelta: String, // Ej: "Vuelta 1"
    val unidad: String, // Ej: "Unidad 120"
    val fecha: String,
    val horario: String,
    val status: String
)
