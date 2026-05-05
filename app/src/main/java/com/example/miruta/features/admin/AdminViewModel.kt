package com.example.miruta.features.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import org.osmdroid.util.GeoPoint
import java.net.URL

// Modelos de datos
data class AlertaChecador(val titulo: String, val descripcion: String, val tiempo: String, val nivel: String)
data class UnidadProxima(val unidad: String, val linea: String, val tiempo: String, val estado: String)
data class UnidadSimulada(val id: String, var indiceTramo: Int, var posicionActual: GeoPoint)

class AdminViewModel : ViewModel() {

    private val _alertas = MutableStateFlow<List<AlertaChecador>>(emptyList())
    val alertas = _alertas.asStateFlow()

    private val _proximaLlegada = MutableStateFlow(UnidadProxima("120", "USSA", "2 min", "A tiempo"))
    val proximaLlegada = _proximaLlegada.asStateFlow()

    private val _busesEnMapa = MutableStateFlow<List<UnidadSimulada>>(emptyList())
    val busesEnMapa = _busesEnMapa.asStateFlow()

    private val _rutaFija = MutableStateFlow<List<GeoPoint>>(emptyList())
    val rutaFija = _rutaFija.asStateFlow()

    // PLAN B: Esta es la carretera 119 trazada a mano.
    // Si falla el internet, los camiones usarán este camino de emergencia para no detener la app.
    private val rutaDeEmergencia = listOf(
        GeoPoint(20.276031, -97.959526), // Xicotepec
        GeoPoint(20.2600, -97.9680),
        GeoPoint(20.2450, -97.9800),
        GeoPoint(20.2250, -97.9950), // Nuevo Necaxa
        GeoPoint(20.2050, -98.0150),
        GeoPoint(20.1850, -98.0350),
        GeoPoint(20.1760, -98.0490), // Huauchinango
        GeoPoint(20.1600, -98.0580),
        GeoPoint(20.1400, -98.0680),
        GeoPoint(20.1200, -98.0800),
        GeoPoint(20.1000, -98.0950),
        GeoPoint(20.0800, -98.1100),
        GeoPoint(20.0600, -98.1200),
        GeoPoint(20.0450, -98.1250), // Ahuazotepec
        GeoPoint(20.0250, -98.1150),
        GeoPoint(20.0050, -98.0950),
        GeoPoint(19.9850, -98.0650),
        GeoPoint(19.9650, -98.0350),
        GeoPoint(19.9450, -98.0050),
        GeoPoint(19.922058, -97.969894) // Zacatlán
    )

    init {
        cargarAlertas()
        iniciarSimulacionLlegadas()
        descargarRutaExacta()
    }

    private fun descargarRutaExacta() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Intentamos descargar las curvas reales y perfectas de la carretera
                val url = "https://router.project-osrm.org/route/v1/driving/-97.959526,20.276031;-97.969894,19.922058?overview=full&geometries=geojson"
                val respuestaJson = URL(url).readText()
                val jsonObject = JSONObject(respuestaJson)
                val coordinates = jsonObject.getJSONArray("routes")
                    .getJSONObject(0)
                    .getJSONObject("geometry")
                    .getJSONArray("coordinates")

                val puntosCarretera = mutableListOf<GeoPoint>()
                for (i in 0 until coordinates.length()) {
                    val coord = coordinates.getJSONArray(i)
                    puntosCarretera.add(GeoPoint(coord.getDouble(1), coord.getDouble(0)))
                }

                _rutaFija.value = puntosCarretera
                iniciarSimulacionMapa(puntosCarretera) // Soltamos los camiones en la ruta perfecta

            } catch (e: Exception) {
                // ¡Fallo el internet o el servidor! No pasa nada, activamos el Plan B.
                e.printStackTrace()
                _rutaFija.value = rutaDeEmergencia
                iniciarSimulacionMapa(rutaDeEmergencia) // Soltamos los camiones en el Plan B
            }
        }
    }

    private fun iniciarSimulacionMapa(ruta: List<GeoPoint>) {
        if (ruta.isEmpty()) return

        viewModelScope.launch {
            var buses = listOf(
                UnidadSimulada("120", 0, ruta[0]),
                UnidadSimulada("123", ruta.size / 3, ruta[ruta.size / 3]),
                UnidadSimulada("125", (ruta.size / 3) * 2, ruta[(ruta.size / 3) * 2])
            )
            _busesEnMapa.value = buses

            while (true) {
                delay(1000)
                buses = buses.map { bus ->
                    // Si descargó miles de puntos de la API avanza de 10 en 10. Si es el plan B, avanza de 1 en 1.
                    val avance = if (ruta.size > 100) 10 else 1
                    var nuevoTramo = bus.indiceTramo + avance

                    if (nuevoTramo >= ruta.size) nuevoTramo = 0

                    bus.copy(
                        indiceTramo = nuevoTramo,
                        posicionActual = ruta[nuevoTramo]
                    )
                }
                _busesEnMapa.value = buses
            }
        }
    }

    private fun cargarAlertas() {
        _alertas.value = listOf(
            AlertaChecador("Autobús Retrasado", "Ruta 5 - 15 minutos de retraso en Zacatlán", "Hace 2 min", "ALTA"),
            AlertaChecador("Emergencia", "Unidad 122 - Presionó botón de pánico", "Hace 5 min", "ALTA"),
            AlertaChecador("GPS Desconectado", "Unidad 120 - Sin señal GPS desde las 14:30", "Hace 12 min", "MEDIA"),
            AlertaChecador("Desvío de Ruta", "Unidad 205 (ODT) - Tomó calle alterna por tráfico", "Hace 15 min", "MEDIA"),
            AlertaChecador("Parada Registrada", "USSA - Unidad 126 pasó a tiempo", "Hace 25 min", "BAJA"),
            AlertaChecador("Fin de Turno", "Unidad 05 (Tec) finalizó operaciones", "Hace 30 min", "BAJA"),
            AlertaChecador("Parada Registrada", "USSA - Unidad 121 pasó a tiempo", "Hace 45 min", "BAJA"),
            AlertaChecador("Aviso de Base", "Se requiere limpieza en andén 2", "Hace 1 hora", "MEDIA"),
            AlertaChecador("Retraso Menor", "Unidad 01 (Tec) - 5 min tarde por lluvia", "Hace 2 horas", "BAJA"),
            AlertaChecador("Parada Registrada", "AUS - Unidad 009 pasó a tiempo", "Hace 2 horas", "BAJA")
        )
    }

    private fun iniciarSimulacionLlegadas() {
        viewModelScope.launch {
            val unidadesUSSA = (120..126).map { it.toString() }
            while (true) {
                delay(15000)
                val unidadRandom = unidadesUSSA.random()
                val minRandom = (1..6).random()
                val estado = if (minRandom > 4) "Retrasado" else "A tiempo"
                _proximaLlegada.value = UnidadProxima(unidadRandom, "USSA", "$minRandom min", estado)
            }
        }
    }
}