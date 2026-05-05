package com.example.miruta.features.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.miruta.notifications.NotificationPrefs


private val OrangeApp = Color(0xFFF57C00)
private val BgLight = Color(0xFFFDFBFA)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSettingsScreen(navController: NavController) {
    // Obtenemos el rol actual (0: Pasajero, 1: Chofer, 2: Checador)
    val currentRoleIndex = SessionManager.currentRoleIndex

    // Estados de los interruptores (En un proyecto real, se guardan en Firebase o SharedPreferences)
    var switch1 by remember { mutableStateOf(true) }
    var switch2 by remember { mutableStateOf(true) }
    var switch3 by remember { mutableStateOf(false) }
    val prefs = NotificationPrefs(LocalContext.current)
    var switchTrafico by remember { mutableStateOf(prefs.isTraficoEnabled()) }
    var switchPromos by remember { mutableStateOf(prefs.isPromosEnabled()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notificaciones", fontWeight = FontWeight.Bold) },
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
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Administra tus alertas",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // --- LÓGICA DINÁMICA POR ROL ---
            when (currentRoleIndex) {
                0 -> { // PASAJERO
                    NotificationToggleCard(
                        title = "Llegadas de Favoritos",
                        description = "Avisarme cuando mis rutas estén a 5 minutos de distancia.",
                        checked = switch1,
                        onCheckedChange = { switch1 = it }
                    )
                        NotificationToggleCard(
                            title = "Alertas de Tráfico / Retrasos",
                            description = "Recibir avisos si la ruta que espero reporta un contratiempo.",
                            checked = switchTrafico,
                            onCheckedChange = {
                                switchTrafico = it
                                prefs.setTraficoEnabled(it) // Guarda en memoria al instante
                            }
                        )
                        NotificationToggleCard(
                            title = "Promociones y Novedades",
                            description = "Noticias sobre la aplicación y nuevas líneas de transporte.",
                            checked = switchPromos,
                            onCheckedChange = {
                                switchPromos = it
                                prefs.setPromosEnabled(it) // Guarda en memoria al instante
                            }
                        )
                    }

                1 -> { // CHOFER
                    Text("Solo alertas operativas", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OrangeApp, modifier = Modifier.padding(bottom = 8.dp))
                    NotificationToggleCard(
                        title = "Avisos de Base / Checador",
                        description = "Indicaciones sobre tiempos, minutos y ajustes de ruta.",
                        checked = switch1,
                        onCheckedChange = { switch1 = it }
                    )
                    NotificationToggleCard(
                        title = "Alertas de Tráfico de Compañeros",
                        description = "Avisos si otra unidad de mi ruta reporta calles cerradas.",
                        checked = switch2,
                        onCheckedChange = { switch2 = it }
                    )
                    // Nota: No les ponemos switch 3 para mantener su pantalla limpia y sin distracciones.
                }

                2 -> { // CHECADOR
                    NotificationToggleCard(
                        title = "Llegadas Inminentes a Base",
                        description = "Aviso cuando una unidad está a punto de llegar a mi punto de control.",
                        checked = switch1,
                        onCheckedChange = { switch1 = it }
                    )
                    NotificationToggleCard(
                        title = "Indisciplina / Retrasos Graves",
                        description = "Alertas si una unidad apaga su GPS o se retrasa más de 10 minutos.",
                        checked = switch2,
                        onCheckedChange = { switch2 = it }
                    )

                    // Tarjeta Fija de Emergencia (No se puede apagar)
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Emergencias de Choferes", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                                Text("Esta alerta no se puede desactivar por protocolos de seguridad.", fontSize = 12.sp, color = Color(0xFFD32F2F), lineHeight = 16.sp)
                            }
                            Switch(checked = true, onCheckedChange = null, colors = SwitchDefaults.colors(disabledCheckedThumbColor = Color.Red, disabledCheckedTrackColor = Color(0xFFFFCDD2)), enabled = false)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// Componente reutilizable para dibujar los interruptores de forma elegante
@Composable
fun NotificationToggleCard(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = description, fontSize = 13.sp, color = Color.Gray, lineHeight = 18.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = OrangeApp,
                    uncheckedThumbColor = Color.Gray,
                    uncheckedTrackColor = Color(0xFFEEEEEE)
                )
            )
        }
    }
}