package com.example.miruta.features.privacy

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.navigation.NavController

private val OrangeApp = Color(0xFFF57C00)
private val BgLight = Color(0xFFFDFBFA)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySecurityScreen(navController: NavController) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Privacidad y Seguridad", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgLight)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BgLight)
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // --- SECCIÓN 1: SEGURIDAD ---
            SectionTitle("Seguridad de la Cuenta")
            SecurityItemRow(
                icon = Icons.Default.VpnKey,
                title = "Cambiar Contraseña",
                subtitle = "Actualiza tu clave de acceso regularmente",
                onClick = {
                    navController.navigate("forgot_password")
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // --- SECCIÓN 2: PERMISOS Y DATOS ---
            SectionTitle("Permisos del Dispositivo")
            SecurityItemRow(
                icon = Icons.Default.LocationOn,
                title = "Servicios de Ubicación (GPS)",
                subtitle = "Mi Ruta requiere tu ubicación para mostrar los trayectos en tiempo real.",
                onClick = { Toast.makeText(context, "Abre la configuración de tu teléfono", Toast.LENGTH_SHORT).show() }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // --- SECCIÓN 3: LEGAL ---
            SectionTitle("Legal y Políticas")
            SecurityItemRow(
                icon = Icons.Default.Description,
                title = "Términos y Condiciones",
                subtitle = "Reglas de uso de la aplicación Mi Ruta",
                onClick = { navController.navigate("terms_conditions") } // Enlace a la nueva pantalla
            )
            SecurityItemRow(
                icon = Icons.Default.PrivacyTip,
                title = "Aviso de Privacidad",
                subtitle = "Cómo protegemos y usamos tus datos",
                onClick = { navController.navigate("terms_conditions") } // Por ahora mandamos a la misma pantalla
            )

            Spacer(modifier = Modifier.height(32.dp))

            // --- SECCIÓN 4: ZONA DE PELIGRO ---
            Text(
                text = "Zona de Peligro",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Red,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .clickable {
                        Toast.makeText(context, "Contacta a soporte para eliminar tu cuenta", Toast.LENGTH_LONG).show()
                    },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(40.dp).background(Color(0xFFFFEBEE), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null, tint = Color.Red)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Eliminar Cuenta", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                        Text("Borrar permanentemente tus datos", fontSize = 13.sp, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = Color.DarkGray,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
    )
}

@Composable
fun SecurityItemRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).background(Color(0xFFEEEEEE), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = Color.DarkGray)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Text(text = subtitle, fontSize = 13.sp, color = Color.Gray, lineHeight = 16.sp)
        }
        Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Ir", tint = Color.LightGray)
    }
}