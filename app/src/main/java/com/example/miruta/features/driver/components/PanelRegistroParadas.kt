package com.example.miruta.features.driver.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.miruta.features.driver.ControlPanelViewModel
import com.example.miruta.features.driver.Parada

@Composable
fun PanelRegistroParadas(viewModel: ControlPanelViewModel) {
    val paradas by viewModel.paradas.collectAsState()
    val OrangeApp = Color(0xFFF57C00)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = OrangeApp)
                Spacer(Modifier.width(8.dp))
                Text("Registrar Parada", fontWeight = FontWeight.Bold, color = Color.Black)
            }
            Text("Próximas Paradas", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(16.dp))

            paradas.forEachIndexed { index, parada ->
                OutlinedCard(
                    onClick = { viewModel.toggleParada(index) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = Color.White,
                        contentColor = Color.Black
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if(parada.completada) OrangeApp else Color(0xFFEEEEEE)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        Modifier.padding(12.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = parada.completada,
                            onClick = { viewModel.toggleParada(index) },
                            colors = RadioButtonDefaults.colors(selectedColor = OrangeApp)
                        )
                        Text(
                            text = parada.nombre,
                            color = Color.Black,
                            fontWeight = if(parada.completada) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.volverARuta() },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = OrangeApp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text("Volver al Panel", fontWeight = FontWeight.Bold)
            }
        }
    }
}