package com.example.miruta.features.passenger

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.miruta.core.navigation.Screen
import androidx.navigation.compose.currentBackStackEntryAsState
import org.osmdroid.util.GeoPoint

val OrangeApp = Color(0xFFF57C00)
val BgLight = Color(0xFFFDFBFA)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassengerHomeScreen(
    navController: NavController,
    viewModel: PassengerViewModel = viewModel()
) {
    val rutaActual by viewModel.rutaSeleccionada.collectAsState()
    val posicionBus by viewModel.posicionBus.collectAsState()
    val paradas by viewModel.paradasCercanas.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val lineasFiltradas by viewModel.lineasFiltradas.collectAsState()
    val favoritos by viewModel.favoritosIds.collectAsState()

    var paradaSeleccionada by remember { mutableStateOf<ParadaCercana?>(null) }

    // DIÁLOGO DE PARADA
    if (paradaSeleccionada != null) {
        val isFav = favoritos.contains(paradaSeleccionada!!.idLinea)
        RouteDetailDialog(
            parada = paradaSeleccionada!!,
            isFavorite = isFav,
            onToggleFavorite = {
                viewModel.toggleFavorito(paradaSeleccionada!!.idLinea)
                // Si el usuario quiere ir a favoritos al dar clic, podemos navegar
                navController.navigate(Screen.FavoriteRoutes.route) {
                    launchSingleTop = true
                }
            },
            onDismiss = { paradaSeleccionada = null },
            onViewOnMap = {
                val lineaReal = RutasData.todasLasLineas.find { it.id == paradaSeleccionada!!.idLinea }
                if (lineaReal != null) {
                    viewModel.verEnMapa(lineaReal)
                }
            }
        )
    }

    Scaffold(
        bottomBar = { PassengerBottomNavBar(navController) }
    ) { paddingValues ->

        val sheetState = rememberStandardBottomSheetState(initialValue = SheetValue.PartiallyExpanded)
        val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)

        BottomSheetScaffold(
            scaffoldState = scaffoldState,
            sheetContainerColor = Color.White,
            sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            sheetPeekHeight = 280.dp,
            sheetDragHandle = { BottomSheetDefaults.DragHandle(color = Color.LightGray) },
            sheetContent = {
                Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.85f).padding(horizontal = 16.dp)) {

                    // --- SECCIÓN 1: BÚSQUEDA (Si el usuario escribe algo) ---
                    if (searchQuery.isNotEmpty()) {
                        Text("Resultados de búsqueda", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                        LazyColumn {
                            items(lineasFiltradas) { linea ->
                                val isFav = favoritos.contains(linea.id)
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).clickable { viewModel.verEnMapa(linea) },
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F7F7)),
                                ) {
                                    Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.DirectionsBus, contentDescription = null, tint = Color(android.graphics.Color.parseColor(linea.colorHex)))
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(linea.nombre, fontWeight = FontWeight.Bold)
                                            Text(linea.trayecto, fontSize = 12.sp, color = Color.Gray)
                                        }
                                        IconButton(onClick = { viewModel.toggleFavorito(linea.id) }) {
                                            Icon(if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = null, tint = if (isFav) Color.Red else Color.Gray)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // --- SECCIÓN 2: PARADAS CERCANAS (Si no está buscando nada) ---
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Paradas cercanas", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                            IconButton(onClick = { viewModel.actualizarParadas() }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Actualizar", tint = OrangeApp)
                            }
                        }

                        LazyColumn {
                            items(paradas) { parada ->
                                ItemParadaCercana(parada, onClick = { paradaSeleccionada = parada })
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        ) { innerPadding ->

            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                // 1. EL MAPA
                val context = LocalContext.current
                val mapView = remember {
                    org.osmdroid.views.MapView(context).apply {
                        setTileSource(org.osmdroid.tileprovider.tilesource.TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)
                        setTilesScaledToDpi(true)
                        controller.setZoom(12.0)
                        controller.setCenter(GeoPoint(20.1735, -98.0496)) // Huauchinango
                    }
                }

                // Centrar solo cuando cambia la ruta
                LaunchedEffect(rutaActual) {
                    rutaActual?.let { ruta ->
                        if (ruta.puntosCarretera.isNotEmpty()) {
                            mapView.controller.animateTo(ruta.puntosCarretera[ruta.puntosCarretera.size / 2])
                            mapView.controller.setZoom(12.5)
                        }
                    }
                }

                androidx.compose.ui.viewinterop.AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { mapView },
                    update = { mv ->
                        mv.overlays.clear()
                        rutaActual?.let { ruta ->
                            if (ruta.puntosCarretera.isNotEmpty()) {
                                val polyline = org.osmdroid.views.overlay.Polyline().apply {
                                    setPoints(ruta.puntosCarretera)
                                    outlinePaint.color = android.graphics.Color.parseColor(ruta.colorHex)
                                    outlinePaint.strokeWidth = 12f
                                }
                                mv.overlays.add(polyline)
                            }
                        }
                        posicionBus?.let { posicion ->
                            val busMarker = org.osmdroid.views.overlay.Marker(mv).apply {
                                position = posicion
                                setAnchor(org.osmdroid.views.overlay.Marker.ANCHOR_CENTER, org.osmdroid.views.overlay.Marker.ANCHOR_CENTER)
                                val shapeDrawable = android.graphics.drawable.ShapeDrawable(android.graphics.drawable.shapes.OvalShape()).apply {
                                    paint.color = android.graphics.Color.parseColor("#1565C0"); intrinsicWidth = 45; intrinsicHeight = 45
                                }
                                icon = shapeDrawable
                            }
                            mv.overlays.add(busMarker)
                        }
                        mv.invalidate()
                    }
                )

                // 2. BUSCADOR FLOTANTE
                Column(modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().statusBarsPadding()) {
                    Text("Mi Ruta", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black, modifier = Modifier.padding(start = 24.dp, top = 16.dp, bottom = 4.dp))
                    FloatingSearchBar(searchQuery = searchQuery, onSearchChange = { viewModel.searchQuery.value = it })
                }
            }
        }
    }
}