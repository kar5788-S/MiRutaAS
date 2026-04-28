package com.example.miruta.features.driver.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.miruta.features.driver.ControlPanelViewModel

@Composable
fun VistaEnRuta(viewModel: ControlPanelViewModel) {
    val RedApp = Color(0xFFD32F2F)
    val OrangeApp = Color(0xFFF57C00)

    Column {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
            border = BorderStroke(1.dp, Color(0xFFC8E6C9))
        ) {
            Column(
                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.DirectionsBus, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color(0xFF2E7D32))
                Text("En Ruta", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                Text("Viaje en progreso", color = Color(0xFF2E7D32))
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { viewModel.finalizarViaje() },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RedApp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Stop, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Finalizar Viaje", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(16.dp))

        OutlinedButton(
            onClick = { viewModel.irARegistrarParada() },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(Icons.Default.LocationOn, contentDescription = null, tint = OrangeApp)
            Spacer(Modifier.width(8.dp))
            Text("Registrar Parada", color = Color.Black)
        }
    }
}