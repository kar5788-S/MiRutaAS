package com.example.miruta.features.admin

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

val OrangeApp = Color(0xFFF57C00)
val BgLight = Color(0xFFFDFBFA)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMonitorScreen(
    navController: NavController,
    viewModel: AdminViewModel = viewModel()
) {
    val context = LocalContext.current

    val alertas by viewModel.alertas.collectAsState()
    val proximaLlegada by viewModel.proximaLlegada.collectAsState()
    val busesEnMapa by viewModel.busesEnMapa.collectAsState()
    // ¡AQUÍ ESTÁ LA SOLUCIÓN DEL MAPA EN BLANCO! Ahora la pantalla sí escucha a la ruta.
    val rutaFija by viewModel.rutaFija.collectAsState()

    var mostrarTodasAlertas by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Punto de Control", fontSize = 14.sp, color = Color.Gray)
                        Text("Base Ahuazotepec", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = Color.Black)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgLight)
            )
        },
        bottomBar = { AdminBottomNavBar(navController) }
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(BgLight)
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp)
        ) {
            // 1. PRÓXIMA LLEGADA
            item {
                Text("Siguiente en llegar", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray, modifier = Modifier.padding(bottom = 8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(48.dp).background(OrangeApp, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.DirectionsBus, contentDescription = null, tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("Unidad ${proximaLlegada.unidad} (${proximaLlegada.linea})", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
                                Text("Ruta Principal", fontSize = 14.sp, color = Color.DarkGray)
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(proximaLlegada.tiempo, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = OrangeApp)
                            val colorEstado = if (proximaLlegada.estado == "Retrasado") Color.Red else Color(0xFF388E3C)
                            Text(proximaLlegada.estado, fontSize = 12.sp, color = colorEstado, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 2. RADAR EN VIVO
            item {
                Text("Radar en vivo", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray, modifier = Modifier.padding(bottom = 8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .padding(bottom = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    androidx.compose.ui.viewinterop.AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            org.osmdroid.views.MapView(ctx).apply {
                                setTileSource(org.osmdroid.tileprovider.tilesource.TileSourceFactory.MAPNIK)
                                setMultiTouchControls(true)
                                setTilesScaledToDpi(true) // Mapa en Alta Resolución
                                controller.setZoom(11.0)
                                controller.setCenter(org.osmdroid.util.GeoPoint(20.099, -97.964)) // Centro de la ruta
                            }
                        },
                        update = { mapView ->
                            mapView.overlays.clear()

                            // 1. Trazamos la línea (ahora sí se actualiza cuando descarga)
                            if (rutaFija.isNotEmpty()) {
                                val polyline = org.osmdroid.views.overlay.Polyline().apply {
                                    setPoints(rutaFija)
                                    outlinePaint.color = android.graphics.Color.parseColor("#F57C00")
                                    outlinePaint.strokeWidth = 12f
                                }
                                mapView.overlays.add(polyline)
                            }

                            // 2. Pintamos los autobuses sobre la carretera
                            busesEnMapa.forEach { bus ->
                                val busMarker = org.osmdroid.views.overlay.Marker(mapView).apply {
                                    position = bus.posicionActual
                                    setAnchor(org.osmdroid.views.overlay.Marker.ANCHOR_CENTER, org.osmdroid.views.overlay.Marker.ANCHOR_CENTER)
                                    title = "Unidad ${bus.id}"
                                    val shape = android.graphics.drawable.ShapeDrawable(android.graphics.drawable.shapes.OvalShape()).apply {
                                        paint.color = android.graphics.Color.parseColor("#1565C0")
                                        intrinsicWidth = 40
                                        intrinsicHeight = 40
                                    }
                                    icon = shape
                                }
                                mapView.overlays.add(busMarker)
                            }

                            mapView.invalidate() // Forzamos al mapa a redibujarse
                        }
                    )
                }
            }

            // 3. BOTÓN DE REGISTRO
            item {
                Button(
                    onClick = {
                        Toast.makeText(context, "Paso de la Unidad ${proximaLlegada.unidad} registrado con éxito", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeApp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Registrar Llegada", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(32.dp))
            }

            // 4. ALERTAS RECIENTES
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Alertas Recientes", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Text(
                        text = if (mostrarTodasAlertas) "Ocultar" else "Ver Todas",
                        fontSize = 14.sp, fontWeight = FontWeight.Bold, color = OrangeApp,
                        modifier = Modifier.clickable { mostrarTodasAlertas = !mostrarTodasAlertas }
                    )
                }
            }

            // Mostramos todas o solo las primeras 3
            val alertasAMostrar = if (mostrarTodasAlertas) alertas else alertas.take(3)
            items(alertasAMostrar) { alerta ->
                AlertaChecadorItem(alerta)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun AlertaChecadorItem(alerta: AlertaChecador) {
    val icon = when (alerta.nivel) {
        "ALTA" -> Icons.Default.Warning
        "MEDIA" -> Icons.Default.Info
        else -> Icons.Default.Notifications
    }
    val colorNivel = when (alerta.nivel) {
        "ALTA" -> Color(0xFFD32F2F)
        "MEDIA" -> Color(0xFFF57C00)
        else -> Color(0xFF388E3C)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colorNivel,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = alerta.titulo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.Black
                )
                Text(
                    text = alerta.descripcion,
                    fontSize = 13.sp,
                    color = Color.Gray,
                    lineHeight = 18.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = alerta.tiempo,
                fontSize = 11.sp,
                color = Color.LightGray,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
