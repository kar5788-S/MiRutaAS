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
import coil.compose.AsyncImage
import com.example.miruta.features.admin.AdminBottomNavBar
import com.example.miruta.features.passenger.PassengerBottomNavBar
import com.example.miruta.features.driver.components.DriverBottomNavBar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.io.File

private val OrangeApp = Color(0xFFF57C00)
private val BgLight = Color(0xFFFDFBFA)

object SessionManager {
    var currentRoleIndex = 0
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSettingsScreen(navController: NavController) {
    val currentRoleIndex = SessionManager.currentRoleIndex
    val roleName = when (currentRoleIndex) {
        0 -> "Pasajero"
        1 -> "Chofer"
        else -> "Checador"
    }

    // Variables que se llenarán desde Firebase
    var nombreReal by remember { mutableStateOf("Cargando...") }
    var correoReal by remember { mutableStateOf("Cargando...") }
    var fotoRutaRecuperada by remember { mutableStateOf("") }

    // Este bloque se ejecuta una sola vez al abrir la pantalla de forma segura
    LaunchedEffect(Unit) {
        val currentUser = FirebaseAuth.getInstance().currentUser

        if (currentUser != null) {
            correoReal = currentUser.email ?: "Sin correo"
            val db = FirebaseDatabase.getInstance().getReference("Usuarios").child(currentUser.uid)

            // Usamos Listener para lectura robusta y a prueba de fallos
            db.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        nombreReal = snapshot.child("nombre").value?.toString() ?: "Usuario"
                        fotoRutaRecuperada = snapshot.child("fotoRuta").value?.toString() ?: ""
                    } else {
                        nombreReal = "Datos no encontrados"
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    nombreReal = "Error de red"
                }
            })
        } else {
            nombreReal = "Sin sesión activa"
            correoReal = "Por favor, inicia sesión"
        }
    }

    Scaffold(
        bottomBar = {
            when (currentRoleIndex) {
                0 -> PassengerBottomNavBar(navController)
                1 -> DriverBottomNavBar(navController)
                2 -> AdminBottomNavBar(navController)
            }
        },
        topBar = {
            TopAppBar(
                title = { Text("Mi Perfil", fontWeight = FontWeight.Bold, fontSize = 28.sp) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgLight, titleContentColor = Color.Black)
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
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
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
                    // Si encontramos una ruta de foto válida y el archivo existe, la pintamos
                    if (fotoRutaRecuperada.isNotEmpty() && File(fotoRutaRecuperada).exists()) {
                        AsyncImage(
                            model = File(fotoRutaRecuperada),
                            contentDescription = "Foto de perfil",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                    } else {
                        // Si no hay foto, ponemos el icono gris por defecto
                        Icon(imageVector = Icons.Default.Person, contentDescription = "Avatar", modifier = Modifier.size(60.dp), tint = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Pintamos los datos reales descargados
                Text(text = nombreReal, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black)

                Box(modifier = Modifier.padding(top = 8.dp).background(Color(0xFFFFF3E0), RoundedCornerShape(16.dp)).padding(horizontal = 12.dp, vertical = 4.dp)) {
                    Text(text = roleName, color = OrangeApp, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Text(text = correoReal, color = Color.Gray, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
            }

            Divider(color = Color(0xFFEEEEEE), thickness = 8.dp)

            Column(modifier = Modifier.padding(16.dp)) {
                Text("Configuración de Cuenta", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.padding(bottom = 8.dp, start = 8.dp))

                // --- AQUÍ ESTÁN LOS ENLACES DE NAVEGACIÓN ---
                SettingsItemRow(
                    icon = Icons.Default.Edit,
                    title = "Editar Información",
                    subtitle = "Nombre, teléfono, datos operativos",
                    onClick = { navController.navigate("edit_personal_data") } // Conecta con la pantalla de edición
                )
                SettingsItemRow(
                    icon = Icons.Default.Notifications,
                    title = "Notificaciones",
                    subtitle = "Alertas de rutas y actualizaciones",
                    onClick = {
                        navController.navigate("notifications_settings")
                    }
                )

                SettingsItemRow(
                    icon = Icons.Default.Security,
                    title = "Privacidad y Seguridad",
                    subtitle = "Términos de uso y permisos",
                    onClick = { navController.navigate("privacy_settings") }
                )

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth().clickable {
                        // Cerramos sesión en Firebase para que no se quede guardada al salir
                        FirebaseAuth.getInstance().signOut()
                        navController.navigate("login") { popUpTo(0) }
                    },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Salir", tint = Color.Red)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Cerrar Sesión", color = Color.Red, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun SettingsItemRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).background(Color(0xFFEEEEEE), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = title, tint = Color.DarkGray)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                Text(text = subtitle, fontSize = 13.sp, color = Color.Gray)
            }
        }
        Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Ir", tint = Color.LightGray)
    }
}