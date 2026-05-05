package com.example.miruta.features.profile

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.io.File
import java.io.FileOutputStream

private val OrangeApp = Color(0xFFF57C00)
private val BgLight = Color(0xFFFDFBFA)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPersonalDataScreen(navController: NavController) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val userId = auth.currentUser?.uid
    val database = FirebaseDatabase.getInstance().getReference("Usuarios")

    // Estados
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var currentPhotoPath by remember { mutableStateOf("") }
    var newImageUri by remember { mutableStateOf<Uri?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    // Lanzador para abrir la galería
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        newImageUri = uri // Guardamos la nueva foto si el usuario selecciona una
    }

    // Cargar datos actuales de Firebase al abrir la pantalla
    LaunchedEffect(userId) {
        if (userId != null) {
            database.child(userId).get().addOnSuccessListener { snapshot ->
                name = snapshot.child("nombre").value?.toString() ?: ""
                phone = snapshot.child("telefono").value?.toString() ?: ""
                currentPhotoPath = snapshot.child("fotoRuta").value?.toString() ?: ""
                isLoading = false
            }.addOnFailureListener {
                isLoading = false
                Toast.makeText(context, "Error al cargar datos", Toast.LENGTH_SHORT).show()
            }
        } else {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar Perfil", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgLight)
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = OrangeApp)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BgLight)
                    .padding(paddingValues)
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                // --- SECCIÓN DE LA FOTO DE PERFIL ---
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEEEEEE))
                        .clickable { launcher.launch("image/*") }, // Abrir galería al hacer clic
                    contentAlignment = Alignment.Center
                ) {
                    // Si seleccionó una foto nueva, la mostramos. Si no, mostramos la actual de Firebase.
                    val imageToShow = newImageUri ?: if (currentPhotoPath.isNotEmpty()) File(currentPhotoPath) else null

                    if (imageToShow != null) {
                        AsyncImage(
                            model = imageToShow,
                            contentDescription = "Foto de Perfil",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(60.dp)
                        )
                    }

                    // Icono de cámara superpuesto
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = "Cambiar Foto", tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }

                Text(
                    text = "Toca para cambiar la foto",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
                )

                // --- SECCIÓN DE CAMPOS DE TEXTO ---
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre Completo", color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OrangeApp, unfocusedBorderColor = Color.LightGray
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Número Telefónico", color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OrangeApp, unfocusedBorderColor = Color.LightGray
                    )
                )

                Spacer(modifier = Modifier.height(48.dp))

                // --- BOTÓN GUARDAR ---
                Button(
                    onClick = {
                        if (name.isNotEmpty() && phone.isNotEmpty() && userId != null) {

                            val updates = hashMapOf<String, Any>(
                                "nombre" to name,
                                "telefono" to phone
                            )

                            // Si el usuario seleccionó una foto nueva, la guardamos y actualizamos la ruta
                            if (newImageUri != null) {
                                val nuevaRuta = actualizarFotoLocalmente(context, newImageUri!!, userId)
                                if (nuevaRuta.isNotEmpty()) {
                                    updates["fotoRuta"] = nuevaRuta
                                }
                            }

                            // Actualizar en Firebase
                            database.child(userId).updateChildren(updates)
                                .addOnSuccessListener {
                                    Toast.makeText(context, "Información actualizada", Toast.LENGTH_SHORT).show()
                                    navController.popBackStack()
                                }
                                .addOnFailureListener {
                                    Toast.makeText(context, "Error al guardar", Toast.LENGTH_SHORT).show()
                                }
                        } else {
                            Toast.makeText(context, "Los campos no pueden estar vacíos", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeApp)
                ) {
                    Text("Guardar Cambios", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

// Función auxiliar para guardar la nueva foto
fun actualizarFotoLocalmente(context: Context, uri: Uri, userId: String): String {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        // Le ponemos un timestamp al nombre para que la app sepa que es una foto nueva y no use el caché viejo
        val file = File(context.filesDir, "perfil_${userId}_${System.currentTimeMillis()}.jpg")
        val outputStream = FileOutputStream(file)

        inputStream?.use { input ->
            outputStream.use { output ->
                input.copyTo(output)
            }
        }
        file.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        ""
    }
}