package com.example.miruta.features.passenger

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

// --- 1. BARRA DE BÚSQUEDA FLOTANTE SOBRE EL MAPA ---
@Composable
fun FloatingSearchBar(
    searchQuery: String,
    onSearchChange: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(50),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Menu, contentDescription = "Menú", tint = Color.Gray)
            Spacer(modifier = Modifier.width(12.dp))

            Box(modifier = Modifier.weight(1f)) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "¿A dónde quieres ir?",
                        color = Color.Gray,
                        fontSize = 15.sp
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = TextStyle(color = Color.Black, fontSize = 15.sp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))
            Icon(Icons.Default.Search, contentDescription = "Buscar", tint = OrangeApp)
        }
    }
}

// --- 2. SECCIÓN DE PARADAS CERCANAS ---
@Composable
fun ParadasCercanasSection(
    paradas: List<ParadaCercana>,
    onRefresh: () -> Unit,
    onParadaClick: (ParadaCercana) -> Unit // NUEVO: Acción al hacer clic en la parada
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Paradas cercanas", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            IconButton(onClick = onRefresh) {
                Icon(Icons.Default.Refresh, contentDescription = "Actualizar", tint = OrangeApp)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        paradas.forEach { parada ->
            ItemParadaCercana(parada, onClick = { onParadaClick(parada) })
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun ItemParadaCercana(parada: ParadaCercana, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }, // AHORA ES CLICABLE
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F7F7)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.LocationOn, contentDescription = null, tint = OrangeApp)
            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = parada.destino, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = "${parada.distancia} • ${parada.unidad}", color = Color.Gray, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row {
                    parada.rutas.forEach { ruta ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color.LightGray),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(text = ruta, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                }
            }
            Surface(color = Color(0xFFFFF3E0), shape = RoundedCornerShape(8.dp)) {
                Text(text = "${parada.tiempoMinutos} min", color = OrangeApp, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
            }
        }
    }
}

// --- 3. SECCIÓN DE FAVORITOS CERCANOS ---
@Composable
fun FavoritosCercanosSection(favoritos: List<RutaFavorita>, onFavoritoSelected: (RutaFavorita) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
        Text("Tus favoritos cerca de ti", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 12.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(favoritos) { fav ->
                ItemFavorito(fav, onFavoritoSelected)
            }
        }
    }
}

@Composable
fun ItemFavorito(favorito: RutaFavorita, onClick: (RutaFavorita) -> Unit) {
    Card(
        modifier = Modifier.width(220.dp).clickable { onClick(favorito) },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F7F7))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Surface(color = Color(0xFFFFF3E0), shape = RoundedCornerShape(8.dp)) {
                    Text(text = favorito.nombre, color = OrangeApp, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
                Icon(Icons.Default.Favorite, contentDescription = "Favorito", tint = Color.Gray, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = favorito.trayecto, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = favorito.ubicacionActual, color = Color.Gray, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, contentDescription = null, tint = OrangeApp, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Llega en ${favorito.tiempoLlegada} min", color = OrangeApp, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

// --- 4. DIÁLOGO DETALLADO (DISEÑO DE TU CAPTURA) ---
@Composable
fun RouteDetailDialog(
    parada: ParadaCercana,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onDismiss: () -> Unit,
    onViewOnMap: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                // Cabecera: Etiqueta R-101 y Botones (Corazón y X)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color(0xFFFFF3E0),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = parada.rutas.firstOrNull() ?: "Ruta",
                            color = OrangeApp,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Row {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Guardar Favorito",
                                tint = if (isFavorite) Color.Red else Color.Gray
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.Gray)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Título principal
                Text(
                    text = "${parada.rutas.firstOrNull() ?: "Ruta"} - ${parada.destino}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Ubicación Destino
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = OrangeApp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Destino", fontSize = 12.sp, color = Color.Gray)
                        Text(parada.destino, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Alerta de Tiempo Estimado
                Surface(
                    color = Color(0xFFFFF3E0),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = OrangeApp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Tiempo estimado de llegada: ${parada.tiempoMinutos} minutos",
                            color = OrangeApp,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Botón Ver en Mapa
                Button(
                    onClick = {
                        onViewOnMap()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeApp)
                ) {
                    Text("Ver en el mapa", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}