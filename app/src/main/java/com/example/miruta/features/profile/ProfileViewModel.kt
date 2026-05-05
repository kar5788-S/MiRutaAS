package com.example.miruta.features.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.launch

// Modelo de datos para manejar todo el perfil en un solo paquete
data class UserProfile(
    val nombre: String = "",
    val telefono: String = "",
    val correo: String = "",
    val rol: Int = 0, // 0: Pasajero, 1: Chofer, 2: Checador
    // Datos Chofer (Solo lectura)
    val unidad: String = "",
    val lineaRuta: String = "",
    val placas: String = "",
    val licencia: String = "",
    // Datos Checador (Solo lectura)
    val baseAsignada: String = ""
)

class ProfileViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().getReference("Usuarios")

    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        cargarDatosUsuario()
    }

    private fun cargarDatosUsuario() {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            viewModelScope.launch {
                try {
                    _isLoading.value = true
                    val snapshot = database.child(userId).get().await()

                    if (snapshot.exists()) {
                        val perfil = UserProfile(
                            nombre = snapshot.child("nombre").getValue(String::class.java) ?: "",
                            telefono = snapshot.child("telefono").getValue(String::class.java) ?: "",
                            correo = snapshot.child("correo").getValue(String::class.java) ?: "",
                            rol = snapshot.child("rol").getValue(Int::class.java) ?: 0,
                            unidad = snapshot.child("unidad").getValue(String::class.java) ?: "",
                            lineaRuta = snapshot.child("lineaRuta").getValue(String::class.java) ?: "",
                            placas = snapshot.child("placas").getValue(String::class.java) ?: "",
                            licencia = snapshot.child("licencia").getValue(String::class.java) ?: "",
                            baseAsignada = snapshot.child("baseAsignada").getValue(String::class.java) ?: ""
                        )
                        _userProfile.value = perfil
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                } finally {
                    _isLoading.value = false
                }
            }
        } else {
            _isLoading.value = false
        }
    }

    // Solo actualizamos Nombre y Teléfono. Correo y Datos Operativos están bloqueados.
    fun actualizarDatosPersonales(nuevoNombre: String, nuevoTelefono: String, onResult: (Boolean) -> Unit) {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            _isLoading.value = true
            val updates = mapOf(
                "nombre" to nuevoNombre,
                "telefono" to nuevoTelefono
            )

            database.child(userId).updateChildren(updates)
                .addOnSuccessListener {
                    // Actualizamos el estado local
                    _userProfile.value = _userProfile.value.copy(nombre = nuevoNombre, telefono = nuevoTelefono)
                    _isLoading.value = false
                    onResult(true)
                }
                .addOnFailureListener {
                    _isLoading.value = false
                    onResult(false)
                }
        }
    }
}