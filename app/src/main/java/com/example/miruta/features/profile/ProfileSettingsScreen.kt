package com.example.miruta.features.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.miruta.features.passenger.PassengerBottomNavBar // Importamos la barra si entramos como pasajero
import com.example.miruta.features.driver.DriverBottomNavBar

private val OrangeApp = Color(0xFFF57C00)
private val BgLight = Color(0xFFFDFBFA)

// Objeto global para simular la sesión (En la Fase 2 esto vendrá de tu base de datos)
object SessionManager {
    var currentRoleIndex = 0 // 0=Pasajero, 1=Chofer, 2=Admin
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSettingsScreen(navController: NavController) {
    // Leemos el rol dinámicamente desde nuestro SessionManager
    val currentRoleIndex = SessionManager.currentRoleIndex

    val roleName = when (currentRoleIndex) {
        0 -> "Pasajero"
        1 -> "Chofer"
        else -> "Administrador"
    }

    Scaffold(
        bottomBar = {
            // Mostramos la barra correcta según el rol
            when (currentRoleIndex) {
                0 -> PassengerBottomNavBar(navController)
                1 -> DriverBottomNavBar(navController)
                // 2 -> AdminBottomNavBar(navController) // Se agregará cuando hagamos la del admin
            }
        },
        topBar = {
            TopAppBar(
                title = { Text("Mi Perfil", fontWeight = FontWeight.Bold, fontSize = 22.sp) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BgLight,
                    titleContentColor = Color.Black
                )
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
            // --- SECCIÓN 1: INFORMACIÓN DEL PERFIL ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Foto de Perfil
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEEEEEE)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Avatar",
                        modifier = Modifier.size(60.dp),
                        tint = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Nombre en la interfaz
                Text(
                    text = "Karol Salvador Rodríguez",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                // Etiqueta de Rol Dinámica
                Box(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .background(Color(0xFFFFF3E0), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = roleName,
                        color = OrangeApp,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Text(
                    text = "karol.salvador@correo.com",
                    color = Color.Gray,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Divider(color = Color(0xFFEEEEEE), thickness = 8.dp)

            // --- SECCIÓN 2: CONFIGURACIÓN GENERAL ---
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Configuración de Cuenta",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 8.dp, start = 8.dp)
                )

                SettingsItemRow(
                    icon = Icons.Default.Edit,
                    title = "Editar Información",
                    subtitle = "Nombre, teléfono, contraseña",
                    onClick = { /* Navegar a editar perfil */ }
                )

                SettingsItemRow(
                    icon = Icons.Default.Notifications,
                    title = "Notificaciones",
                    subtitle = "Alertas de rutas y actualizaciones",
                    onClick = { /* Navegar a notificaciones */ }
                )

                // --- OPCIONES DINÁMICAS POR ROL ---
                if (currentRoleIndex == 1) { // Si es Chofer
                    SettingsItemRow(
                        icon = Icons.Default.DirectionsCar,
                        title = "Mi Vehículo",
                        subtitle = "Placas, modelo y licencia",
                        onClick = { /* Navegar a editar vehículo */ }
                    )
                }

                SettingsItemRow(
                    icon = Icons.Default.Security,
                    title = "Privacidad y Seguridad",
                    subtitle = "Términos de uso y permisos",
                    onClick = { /* Navegar a privacidad */ }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Botón de Cerrar Sesión
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            // Lógica de cerrar sesión y regresar al Login
                            navController.navigate("login") {
                                popUpTo(0)
                            }
                        },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Salir", tint = Color.Red)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = "Cerrar Sesión",
                            color = Color.Red,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun SettingsItemRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFFEEEEEE), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = Color.DarkGray)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                Text(text = subtitle, fontSize = 13.sp, color = Color.Gray)
            }
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Ir",
            tint = Color.LightGray
        )
    }
}