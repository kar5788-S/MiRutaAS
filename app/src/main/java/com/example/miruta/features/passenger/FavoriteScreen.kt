package com.example.miruta.features.passenger

import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.miruta.core.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassengerFavoritesScreen(
    navController: NavController,
    viewModel: PassengerViewModel = viewModel()
) {
    // Escuchamos la lista global de favoritos del ViewModel
    val favoritosIds by viewModel.favoritosIds.collectAsState()

    // Filtramos para mostrar solo las rutas a las que les diste corazón
    val misFavoritos = RutasData.todasLasLineas.filter { favoritosIds.contains(it.id) }

    Scaffold(
        bottomBar = { PassengerBottomNavBar(navController) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF9F9F9)) // Fondo gris claro, NO MAPA
                .padding(innerPadding)
        ) {
            Text(
                text = "Mis Favoritos",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 16.dp)
            )

            // ESTADO VACÍO: Lo que querías implementar si no hay favoritos
            if (misFavoritos.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.FavoriteBorder, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Aún no tienes rutas favoritas.", color = Color.Gray, fontSize = 16.sp)
                    }
                }
            } else {
                // LISTA DE FAVORITOS
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(misFavoritos) { ruta ->
                        ItemRutaFavoritaVisual(
                            ruta = ruta,
                            onRemove = { viewModel.toggleFavorito(ruta.id) },
                            onVerEnMapa = {
                                viewModel.verEnMapa(ruta)
                                // Te regresa a la pantalla de Inicio (Mapa) para ver el recorrido
                                navController.navigate(Screen.PassengerHome.route) { popUpTo(0) }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ItemRutaFavoritaVisual(ruta: LineaTransporte, onRemove: () -> Unit, onVerEnMapa: () -> Unit) {
    val colorBase = Color(android.graphics.Color.parseColor(ruta.colorHex))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.width(6.dp).fillMaxHeight().background(colorBase))

            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {

                // FOTO LOCAL
                Box(
                    modifier = Modifier.size(80.dp).clip(RoundedCornerShape(8.dp)).background(colorBase.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (ruta.fotoResId != null) {
                        Image(
                            painter = painterResource(id = ruta.fotoResId),
                            contentDescription = "Foto de la ruta",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(Icons.Default.DirectionsBus, contentDescription = null, tint = colorBase, modifier = Modifier.size(40.dp))
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(text = ruta.nombre, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)

                        // Botón para Quitar Favorito
                        IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Favorite, contentDescription = "Quitar", tint = Color.Red)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFFF57C00), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = ruta.trayecto, fontSize = 12.sp, color = Color.Gray, maxLines = 2)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Botón para ver en Mapa
                    Text(
                        text = "VER EN MAPA",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF57C00),
                        modifier = Modifier.clickable { onVerEnMapa() }
                    )
                }
            }
        }
    }
}