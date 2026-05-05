package com.example.miruta.features.data

import org.osmdroid.util.GeoPoint

object RutasRepository {

    // Ruta 1: Huauchinango a Zacatlán
    val rutaZacatlan = RutaTransporte(
        id = "R01",
        nombre = "Zacatlán - Huauchinango",
        inicio = GeoPoint(20.177111, -98.053278), // Base Huauchinango
        fin = GeoPoint(19.922127, -97.969466),    // Zacatlán
        colorHex = "#F57C00" // Naranja
    )

    // Ruta 2: Centro al Tec (Coordenadas de ejemplo, puedes poner las reales)
    val rutaTec = RutaTransporte(
        id = "R02",
        nombre = "Centro - ITSH",
        inicio = GeoPoint(20.1750, -98.0500), // Centro
        fin = GeoPoint(20.1880, -98.0400),    // Tec de Huauchinango (Ejemplo)
        colorHex = "#2196F3" // Azul
    )

    // Lista con todas las rutas disponibles
    val todasLasRutas = listOf(rutaZacatlan, rutaTec)
}