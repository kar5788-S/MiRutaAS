package com.example.miruta.features.driver

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Parada(
    val nombre: String,
    val completada: Boolean = false
)

class ControlPanelViewModel : ViewModel() {
    var enRuta by mutableStateOf(false)
        private set

    var rutaActual by mutableStateOf("")
        private set

    // Solo las dos direcciones de la ruta fija
    val rutasDisponibles = listOf(
        "Zacatlán - Huauchinango",
        "Huauchinango - Zacatlán"
    )

    private val _paradas = MutableStateFlow(
        listOf(
            Parada("Terminal Norte"),
            Parada("Plaza Central"),
            Parada("Estación Este"),
            Parada("Terminal Sur")
        )
    )
    val paradas: StateFlow<List<Parada>> = _paradas.asStateFlow()

    fun iniciarViaje() {
        if (rutaActual.isNotEmpty()) {
            enRuta = true
        }
    }

    fun finalizarViaje() {
        enRuta = false
        rutaActual = "" // Opcional: Limpia la ruta para la siguiente vuelta
    }

    fun seleccionarRuta(ruta: String) {
        rutaActual = ruta
    }

    fun reportarRetraso() {
        // Lógica para notificar tráfico a la base de datos
    }

    fun activarEmergencia() {
        // Lógica de emergencia (911 o alerta al checador)
    }

    fun irARegistrarParada() { }

    fun toggleParada(index: Int) {
        val currentList = _paradas.value.toMutableList()
        if (index in currentList.indices) {
            val parada = currentList[index]
            currentList[index] = parada.copy(completada = !parada.completada)
            _paradas.value = currentList
        }
    }

    fun volverARuta() { }

    fun abrirConfirmacion() {
        iniciarViaje()
    }
}