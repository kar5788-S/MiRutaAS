package com.example.miruta.features.data

import org.osmdroid.util.GeoPoint

data class RutaTransporte(
    val id: String,
    val nombre: String,
    val inicio: GeoPoint,
    val fin: GeoPoint,
    val colorHex: String, // Para que cada ruta tenga un color distinto (Naranja, Azul, etc.)
    var puntosTrazo: List<GeoPoint> = emptyList() // Aquí guardaremos las curvas de la calle
)