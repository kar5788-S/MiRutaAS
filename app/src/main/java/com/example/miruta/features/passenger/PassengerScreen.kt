package com.example.miruta.features.passenger

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.compose.currentBackStackEntryAsState

val OrangeApp = Color(0xFFF57C00)
val BgLight = Color(0xFFFDFBFA)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassengerHomeScreen(navController: NavController) {
    // Scaffold principal para mantener la barra de navegación inferior estática
    Scaffold(
        bottomBar = { PassengerBottomNavBar(navController) }
    ) { paddingValues ->

        // BottomSheetScaffold controla el panel deslizable sobre el mapa
        val sheetState = rememberStandardBottomSheetState(
            initialValue = SheetValue.PartiallyExpanded
        )
        val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)

        BottomSheetScaffold(
            scaffoldState = scaffoldState,
            sheetContainerColor = Color.White,
            sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            sheetPeekHeight = 160.dp, // Altura del panel cuando está colapsado
            sheetDragHandle = { BottomSheetDefaults.DragHandle(color = Color.LightGray) },
            sheetContent = {
                PanelDeslizableContent()
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) { innerPadding ->
            val context = androidx.compose.ui.platform.LocalContext.current

            // 1. Coordenadas reales
            // Huauchinango (Convertido a decimal)
            val huauchinango = org.osmdroid.util.GeoPoint(20.177111, -98.053278)
            // Zacatlán
            val zacatlan = org.osmdroid.util.GeoPoint(19.922127, -97.969466)

            // Estado para guardar los puntos de la carretera real
            var rutaCarretera by remember { mutableStateOf<List<org.osmdroid.util.GeoPoint>>(emptyList()) }

            // 2. Efecto para descargar la ruta de internet sin congelar la app
            LaunchedEffect(Unit) {
                org.osmdroid.config.Configuration.getInstance().load(
                    context, androidx.preference.PreferenceManager.getDefaultSharedPreferences(context)
                )
                org.osmdroid.config.Configuration.getInstance().userAgentValue = context.packageName

                // Llamamos a la función que calcula las curvas
                rutaCarretera = obtenerRutaOSRM(huauchinango, zacatlan)
            }

            // 3. Contenedor del Mapa
            androidx.compose.ui.viewinterop.AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                factory = { ctx ->
                    org.osmdroid.views.MapView(ctx).apply {
                        setTileSource(org.osmdroid.tileprovider.tilesource.TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)

                        // Centramos la cámara a la mitad del camino con un zoom más alejado (11.0)
                        controller.setZoom(11.0)
                        controller.setCenter(huauchinango)

                        // Agregamos Marcador Huauchinango
                        overlays.add(org.osmdroid.views.overlay.Marker(this).apply {
                            position = huauchinango
                            setAnchor(org.osmdroid.views.overlay.Marker.ANCHOR_CENTER, org.osmdroid.views.overlay.Marker.ANCHOR_BOTTOM)
                            title = "Base Huauchinango"
                        })

                        // Agregamos Marcador Zacatlán
                        overlays.add(org.osmdroid.views.overlay.Marker(this).apply {
                            position = zacatlan
                            setAnchor(org.osmdroid.views.overlay.Marker.ANCHOR_CENTER, org.osmdroid.views.overlay.Marker.ANCHOR_BOTTOM)
                            title = "Base Zacatlán"
                        })
                    }
                },
                update = { mapView ->
                    // Cuando termine de descargar la ruta, la dibujamos en el mapa
                    if (rutaCarretera.isNotEmpty()) {
                        // Limpiamos líneas anteriores para que no se encimen
                        mapView.overlays.removeAll { it is org.osmdroid.views.overlay.Polyline }

                        val lineaReal = org.osmdroid.views.overlay.Polyline().apply {
                            setPoints(rutaCarretera) // Le pasamos cientos de puntitos curvos
                            outlinePaint.color = android.graphics.Color.parseColor("#F57C00") // Tu naranja
                            outlinePaint.strokeWidth = 12f
                        }
                        mapView.overlays.add(lineaReal)
                        mapView.invalidate() // Forzamos a que se redibuje
                    }
                }
            )
        }
    }
}

@Composable
fun PanelDeslizableContent() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.85f)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        // --- SECCIÓN: PARADAS CERCANAS ---
        Text(
            text = "Paradas cercanas",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        ParadaCercanaItem(nombre = "Centro Médico", tiempo = "2 min", icono = Icons.Default.DirectionsBus)
        ParadaCercanaItem(nombre = "Plaza Principal", tiempo = "5 min", icono = Icons.Default.DirectionsBus)
        ParadaCercanaItem(nombre = "Universidad Tecnológica", tiempo = "12 min", icono = Icons.Default.DirectionsBus)

        Divider(modifier = Modifier.padding(vertical = 24.dp), color = Color(0xFFEEEEEE))

        // --- SECCIÓN: OTRAS RUTAS ---
        Text(
            text = "Otras rutas disponibles",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        RutaDisponibleItem(destino = "Zacatlán Centro", compania = "Transportes Serranos")
        RutaDisponibleItem(destino = "Huauchinango Terminal", compania = "Autobuses ATAH")
        RutaDisponibleItem(destino = "Chignahuapan Baños", compania = "Ruta 3")

        Spacer(modifier = Modifier.height(32.dp)) // Espacio final para que no quede pegado al borde
    }
}

@Composable
fun ParadaCercanaItem(nombre: String, tiempo: String, icono: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFFFF3E0)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icono, contentDescription = null, tint = OrangeApp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = nombre, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color.Black)
        }
        Text(text = tiempo, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = OrangeApp)
    }
}

@Composable
fun RutaDisponibleItem(destino: String, compania: String) {
    // Estado para saber si esta ruta tiene "Me gusta"
    var isFavorite by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.AltRoute,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = destino, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                Text(text = compania, fontSize = 12.sp, color = Color.Gray)
            }
        }

        // Botón de Favorito
        IconButton(onClick = { isFavorite = !isFavorite }) {
            Icon(
                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "Favorito",
                tint = if (isFavorite) Color.Red else Color.LightGray
            )
        }
    }
}

@Composable
fun PassengerBottomNavBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val rutaMapa = "passenger_home"
    NavigationBar(
        containerColor = Color.White,
        contentColor = Color.Gray
    ) {
        NavigationBarItem(
            selected = currentRoute == rutaMapa,
            onClick = {
                if (currentRoute != rutaMapa) {
                    navController.navigate(rutaMapa) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            icon = { Icon(Icons.Default.Map, contentDescription = "Mapa") },
            label = { Text("Mapa") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = OrangeApp,
                selectedTextColor = OrangeApp,
                indicatorColor = Color(0xFFFFF3E0)
            )
        )
        NavigationBarItem(
            selected = currentRoute == "passenger_favorites",
            onClick = {
                if (currentRoute != "passenger_favorites") {
                    navController.navigate("passenger_favorites") {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            icon = { Icon(Icons.Default.Favorite, contentDescription = "Favoritos") },
            label = { Text("Favoritos") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = OrangeApp,
                selectedTextColor = OrangeApp,
                indicatorColor = Color(0xFFFFF3E0)
            )
        )
        NavigationBarItem(
            selected = currentRoute == "profile_settings",
            onClick = {
                if (currentRoute != "profile_settings") {
                    navController.navigate("profile_settings") {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
            label = { Text("Perfil") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = OrangeApp,
                selectedTextColor = OrangeApp,
                indicatorColor = Color(0xFFFFF3E0)
            )
        )
    }
}

// Función que se conecta a internet para descargar la ruta curva de la carretera
suspend fun obtenerRutaOSRM(inicio: org.osmdroid.util.GeoPoint, fin: org.osmdroid.util.GeoPoint): List<org.osmdroid.util.GeoPoint> {
    return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try {
            // OSRM pide primero la Longitud y luego la Latitud
            val urlString = "https://router.project-osrm.org/route/v1/driving/${inicio.longitude},${inicio.latitude};${fin.longitude},${fin.latitude}?geometries=geojson"
            val url = java.net.URL(urlString)
            val connection = url.openConnection() as java.net.HttpURLConnection
            connection.requestMethod = "GET"

            val response = connection.inputStream.bufferedReader().readText()
            val jsonObject = org.json.JSONObject(response)
            val routes = jsonObject.getJSONArray("routes")
            val geometry = routes.getJSONObject(0).getJSONObject("geometry")
            val coordinates = geometry.getJSONArray("coordinates")

            val puntosRuta = mutableListOf<org.osmdroid.util.GeoPoint>()

            // Leemos todos los micro-puntos que forman las curvas
            for (i in 0 until coordinates.length()) {
                val coord = coordinates.getJSONArray(i)
                val lon = coord.getDouble(0)
                val lat = coord.getDouble(1)
                puntosRuta.add(org.osmdroid.util.GeoPoint(lat, lon))
            }
            puntosRuta
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
