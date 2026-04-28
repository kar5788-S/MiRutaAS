package com.example.miruta.features.passenger

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassengerFavoritesScreen(navController: NavController) {
    // Lista simulada de favoritos para poder ver el diseño
    val misFavoritos = listOf(
        RutaFavorita(id = 1, nombre = "Ruta 3", trayecto = "Centro - Hospital", tiempo = "15 min"),
        RutaFavorita(id = 2, nombre = "Autobuses ATAH", trayecto = "Zacatlán - Huauchinango", tiempo = "45 min"),
        RutaFavorita(id = 3, nombre = "Ruta 1", trayecto = "Terminal - Universidad", tiempo = "10 min")
    )

    Scaffold(
        bottomBar = {
            // Reutilizamos la barra de navegación que creamos en la pantalla anterior
            PassengerBottomNavBar(navController)
        },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Mis Favoritos",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BgLight,
                    titleContentColor = Color.Black
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BgLight)
                .padding(paddingValues)
        ) {
            if (misFavoritos.isEmpty()) {
                // Mensaje por si la lista está vacía
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = Color.LightGray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Aún no tienes rutas favoritas",
                        color = Color.Gray,
                        fontSize = 16.sp
                    )
                }
            } else {
                // Lista de favoritos usando LazyColumn para mejor rendimiento
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(misFavoritos) { ruta ->
                        ItemRutaFavorita(ruta = ruta)
                    }
                }
            }
        }
    }
}

@Composable
fun ItemRutaFavorita(ruta: RutaFavorita) {
    // Estado para manejar si el usuario decide quitarlo de favoritos
    var isFavorite by remember { mutableStateOf(true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Círculo con el ícono del autobús
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFFFFF3E0), shape = RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsBus,
                        contentDescription = "Autobús",
                        tint = OrangeApp
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Textos de la ruta
                Column {
                    Text(
                        text = ruta.nombre,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = ruta.trayecto,
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "Llega en aprox. ${ruta.tiempo}",
                        fontSize = 12.sp,
                        color = OrangeApp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // Botón de corazón
            IconButton(onClick = { isFavorite = !isFavorite }) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Quitar de favoritos",
                    tint = if (isFavorite) Color.Red else Color.LightGray,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

// Data class local para simular los datos (Fase 1)
data class RutaFavorita(
    val id: Int,
    val nombre: String,
    val trayecto: String,
    val tiempo: String
)