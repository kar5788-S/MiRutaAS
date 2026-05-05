package com.example.miruta.features.passenger

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.osmdroid.util.GeoPoint
import java.net.HttpURLConnection
import java.net.URL

// --- MODELOS EXTRA PARA LA UI ---

class PassengerViewModel : ViewModel() {

    // 1. Memoria GLOBAL de favoritos (Para que no se borren al cambiar de pantalla)
    companion object {
        private val _favoritosIdsGlobal = MutableStateFlow<Set<String>>(emptySet())
    }
    val favoritosIds = _favoritosIdsGlobal.asStateFlow()

    // 2. Buscador y Filtro
    val searchQuery = MutableStateFlow("")
    val lineasFiltradas = combine(MutableStateFlow(RutasData.todasLasLineas), searchQuery) { lineas, query ->
        if (query.isBlank()) lineas
        else lineas.filter {
            it.trayecto.contains(query, ignoreCase = true) ||
                    it.nombre.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, RutasData.todasLasLineas)

    // 3. Mapa y Simulación
    private val _rutaSeleccionada = MutableStateFlow<LineaTransporte?>(null)
    val rutaSeleccionada = _rutaSeleccionada.asStateFlow()

    private val _posicionBus = MutableStateFlow<GeoPoint?>(null)
    val posicionBus = _posicionBus.asStateFlow()
    private var simulacionJob: Job? = null

    // 4. Paradas Aleatorias
    private val _paradasCercanas = MutableStateFlow<List<ParadaCercana>>(emptyList())
    val paradasCercanas = _paradasCercanas.asStateFlow()

    init {
        actualizarParadas()
    }

    // --- FAVORITOS ---
    fun toggleFavorito(id: String) {
        val actuales = _favoritosIdsGlobal.value.toMutableSet()
        if (actuales.contains(id)) actuales.remove(id) else actuales.add(id)
        _favoritosIdsGlobal.value = actuales
    }

    // --- PARADAS ---
    fun actualizarParadas() {
        val nombresFicticios = listOf("Terminal Base", "Crucero Principal", "Mercado Sur", "Plaza Central", "Hospital", "Centro")
        val cantidad = (1..4).random()
        val nuevasParadas = mutableListOf<ParadaCercana>()

        for (i in 0 until cantidad) {
            val lineaRandom = RutasData.todasLasLineas.random()
            nuevasParadas.add(
                ParadaCercana(
                    idLinea = lineaRandom.id,
                    nombreParada = nombresFicticios.random(),
                    destino = lineaRandom.trayecto,
                    unidad = "Unidad ${(10..200).random()}",
                    tiempoMinutos = (10..15).random(),
                    rutas = listOf(lineaRandom.nombre),
                    distancia = "${(1..5).random()} km"
                )
            )
        }
        _paradasCercanas.value = nuevasParadas
    }

    // --- MAPA, CARRETERA Y ANIMACIÓN ---
    fun verEnMapa(linea: LineaTransporte) {
        viewModelScope.launch(Dispatchers.IO) {
            simulacionJob?.cancel() // Detenemos el camión anterior

            if (linea.puntosCarretera.isEmpty()) {
                try {
                    // Descargamos la carretera detallada
                    val urlString = "https://router.project-osrm.org/route/v1/driving/${linea.origenLon},${linea.origenLat};${linea.destinoLon},${linea.destinoLat}?geometries=geojson&overview=full"
                    val url = URL(urlString)
                    val connection = url.openConnection() as HttpURLConnection
                    // ¡EL TRUCO! Le decimos al servidor que somos una App válida para que no nos bloquee
                    connection.setRequestProperty("User-Agent", "MiRutaApp/1.0")
                    connection.requestMethod = "GET"

                    val response = connection.inputStream.bufferedReader().readText()
                    val coordinates = JSONObject(response).getJSONArray("routes").getJSONObject(0).getJSONObject("geometry").getJSONArray("coordinates")

                    val puntosRuta = mutableListOf<GeoPoint>()
                    for (i in 0 until coordinates.length()) {
                        val coord = coordinates.getJSONArray(i)
                        puntosRuta.add(GeoPoint(coord.getDouble(1), coord.getDouble(0)))
                    }
                    linea.puntosCarretera = puntosRuta
                } catch (e: Exception) {
                    // PLAN B: Si no hay internet, creamos 100 puntos en línea recta para que la animación funcione sí o sí
                    linea.puntosCarretera = generarRutaRectaSimulada(linea.origenLat, linea.origenLon, linea.destinoLat, linea.destinoLon)
                }
            }

            _rutaSeleccionada.value = linea

            // SIMULACIÓN: Animación lenta de IDA Y VUELTA
            simulacionJob = launch(Dispatchers.Main) {
                var index = 0
                var vaDeIda = true

                while (true) {
                    if (linea.puntosCarretera.isNotEmpty()) {
                        _posicionBus.value = linea.puntosCarretera[index]

                        if (vaDeIda) {
                            index += 1 // Avanza lento de 1 en 1
                            if (index >= linea.puntosCarretera.size - 1) {
                                vaDeIda = false // Llegó al destino, ahora regresa
                            }
                        } else {
                            index -= 1 // Regresa lento
                            if (index <= 0) {
                                vaDeIda = true // Llegó al origen, vuelve a ir
                            }
                        }
                    }
                    delay(300) // Se mueve suavemente cada 300 milisegundos
                }
            }
        }
    }

    // Crea puntos falsos si falla el internet para que el camión pueda animarse
    private fun generarRutaRectaSimulada(lat1: Double, lon1: Double, lat2: Double, lon2: Double): List<GeoPoint> {
        val puntos = mutableListOf<GeoPoint>()
        val pasos = 100
        for (i in 0..pasos) {
            val fraccion = i.toFloat() / pasos
            val lat = lat1 + (lat2 - lat1) * fraccion
            val lon = lon1 + (lon2 - lon1) * fraccion
            puntos.add(GeoPoint(lat, lon))
        }
        return puntos
    }
}