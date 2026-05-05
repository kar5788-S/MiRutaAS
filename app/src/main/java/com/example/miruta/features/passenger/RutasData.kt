package com.example.miruta.features.passenger

import androidx.compose.ui.graphics.Color
import com.example.miruta.R
import org.osmdroid.util.GeoPoint

// Modelo central para toda la app
data class LineaTransporte(
    val id: String,
    val nombre: String,
    val trayecto: String,
    val origenLat: Double,
    val origenLon: Double,
    val destinoLat: Double,
    val destinoLon: Double,
    val colorHex: String,
    val fotoResId: Int?,
    var puntosCarretera: List<GeoPoint> = emptyList()
)

data class ParadaCercana(
    val idLinea: String,
    val nombreParada: String,
    val destino: String,
    val unidad: String,
    val tiempoMinutos: Int,
    val rutas: List<String>,
    val distancia: String
)

data class RutaFavorita(
    val id: String,
    val nombre: String,
    val trayecto: String,
    val ubicacionActual: String,
    val tiempoLlegada: Int
)

object RutasData {
    val todasLasLineas = listOf(
        LineaTransporte("1", "USSA", "Zacatlán - Xicotepec", 19.922058, -97.969894, 20.276014, -97.959519, "#2196F3", R.drawable.ussa),
        LineaTransporte("2", "ASUP", "Zacatlán - Huauchinango", 19.923658, -97.967439, 20.177375, -98.052443, "#FF9800", R.drawable.asup),
        LineaTransporte("3", "ODT", "Tulancingo - Poza Rica", 20.098661, -98.356633, 20.542185, -97.469469, "#388E3C", null), // Pon tu foto si la tienes
        LineaTransporte("4", "AUS", "Tulancingo - Tuxtan", 20.098661, -98.356633, 20.951054, -97.395755, "#E91E63", R.drawable.aus),
        LineaTransporte("5", "Jaguar", "Tulancingo - Chignahuapan", 20.097955, -98.357357, 19.821640, -98.028860, "#7B1FA2", null),
        LineaTransporte("6", "TECNM", "Huauchinango - Centro", 20.173569, -98.049617, 20.160943, -98.043059, "#00796B", R.drawable.centro_tec)
    )
}