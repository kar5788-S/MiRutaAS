package com.example.miruta.features.driver.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SeccionEstadisticas(viajes: Int = 0) {
    val OrangeApp = Color(0xFFF57C00)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.BarChart, contentDescription = null, tint = OrangeApp, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Estadísticas del Día", fontWeight = FontWeight.Bold, color = Color.Black)
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TarjetaMiniStats("Viajes", viajes.toString(), Icons.Default.DirectionsBus, Modifier.weight(1f))
            TarjetaMiniStats("Distancia", "87.5", Icons.Default.Timeline, Modifier.weight(1f), "km")
        }
    }
}

@Composable
fun TarjetaMiniStats(titulo: String, valor: String, icono: ImageVector, modifier: Modifier, unidad: String = "") {
    Card(
        modifier = modifier.height(100.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icono, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(text = valor, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                if (unidad.isNotEmpty()) {
                    Text(text = " $unidad", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 3.dp))
                }
            }
            Text(text = titulo, fontSize = 12.sp, color = Color.Gray)
        }
    }
}