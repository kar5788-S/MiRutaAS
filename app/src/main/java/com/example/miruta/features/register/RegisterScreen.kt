package com.example.miruta.features.register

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.miruta.features.login.BgLight
import com.example.miruta.features.login.OrangeApp
import com.example.miruta.features.profile.SessionManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.io.File
import java.io.FileOutputStream


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(navController: NavController) {
    // Estados base
    var selectedRole by remember { mutableStateOf(0) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var acceptedTerms by remember { mutableStateOf(false) }

    // Estados para la foto
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    // Estados Chofer (NUEVOS Y CONSERVADOS)
    var license by remember { mutableStateOf("") }
    var vehicleBrand by remember { mutableStateOf("") }
    var vehicleModel by remember { mutableStateOf("") }
    var vehiclePlates by remember { mutableStateOf("") }
    var unidad by remember { mutableStateOf("") }
    var rutaSeleccionada by remember { mutableStateOf("") }
    var expandirRutas by remember { mutableStateOf(false) }
    val opcionesRuta = listOf("USSA", "ATAH", "ODT", "Ruta Universitaria")

    // Estados Checador (NUEVOS)
    var baseSeleccionada by remember { mutableStateOf("") }
    var expandirBases by remember { mutableStateOf(false) }
    var codigoBase by remember { mutableStateOf("") }
    val opcionesBase = listOf("Base Ahuazotepec", "Terminal Zacatlán", "Centro Xicotepec")

    // Diccionario de seguridad para el Checador
    val codigosDeSeguridad = mapOf(
        "Base Ahuazotepec" to "AHUAZO-123",
        "Terminal Zacatlán" to "ZACA-456",
        "Centro Xicotepec" to "XICO-789"
    )

    val roles = listOf("Pasajero", "Chofer", "Checador")
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar al Login",
                            tint = Black
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BgLight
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 32.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Crear Cuenta",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = OrangeApp,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                // Selector de Roles
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFEEEEEE), RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    roles.forEachIndexed { index, role ->
                        val isSelected = selectedRole == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) OrangeApp else Color.Transparent)
                                .clickable { selectedRole = index }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = role,
                                color = if (isSelected) Color.White else Color.Gray,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))

                // Interfaz de la foto
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEEEEEE))
                        .clickable { launcher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (imageUri != null) {
                        AsyncImage(
                            model = imageUri,
                            contentDescription = "Foto seleccionada",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.AddAPhoto,
                            contentDescription = "Agregar foto",
                            tint = Color.Gray,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
                Text(
                    text = "Foto de perfil / Tarjetón",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                )

                // Campos comunes
                CustomTextField(value = name, onValueChange = { name = it }, label = "Nombre completo", icon = Icons.Default.Person)
                Spacer(modifier = Modifier.height(12.dp))
                CustomTextField(value = phone, onValueChange = { phone = it }, label = "Número telefónico", icon = Icons.Default.Phone, keyboardType = KeyboardType.Phone)
                Spacer(modifier = Modifier.height(12.dp))
                CustomTextField(value = email, onValueChange = { email = it }, label = "Correo electrónico", icon = Icons.Default.Email, keyboardType = KeyboardType.Email)
                Spacer(modifier = Modifier.height(12.dp))

                // --- CAMPOS CHOFER (Rol 1) ---
                if (selectedRole == 1) {
                    Divider(modifier = Modifier.padding(vertical = 16.dp), color = Color(0xFFEEEEEE))
                    Text("Información Operativa", fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.align(Alignment.Start).padding(bottom = 12.dp))

                    // Dropdown de Ruta
                    ExposedDropdownMenuBox(expanded = expandirRutas, onExpandedChange = { expandirRutas = !expandirRutas }) {
                        OutlinedTextField(
                            value = rutaSeleccionada.ifEmpty { "Selecciona tu Línea/Ruta" },
                            onValueChange = {}, readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandirRutas) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = OrangeApp, unfocusedBorderColor = Color.LightGray)
                        )
                        ExposedDropdownMenu(expanded = expandirRutas, onDismissRequest = { expandirRutas = false }) {
                            opcionesRuta.forEach { ruta ->
                                DropdownMenuItem(text = { Text(ruta) }, onClick = { rutaSeleccionada = ruta; expandirRutas = false })
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            CustomTextField(value = unidad, onValueChange = { unidad = it }, label = "No. Económico", icon = Icons.Default.Numbers, keyboardType = KeyboardType.Number)
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            CustomTextField(value = vehiclePlates, onValueChange = { vehiclePlates = it }, label = "Placas", icon = Icons.Default.DirectionsCar)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            CustomTextField(value = vehicleBrand, onValueChange = { vehicleBrand = it }, label = "Marca", icon = Icons.Default.DirectionsCar)
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            CustomTextField(value = vehicleModel, onValueChange = { vehicleModel = it }, label = "Modelo", icon = Icons.Default.DirectionsCar, keyboardType = KeyboardType.Number)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    CustomTextField(value = license, onValueChange = { license = it }, label = "Número de Licencia", icon = Icons.Default.Badge)
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // --- CAMPOS CHECADOR (Rol 2) ---
                if (selectedRole == 2) {
                    Divider(modifier = Modifier.padding(vertical = 16.dp), color = Color(0xFFEEEEEE))
                    Text("Validación de Base", fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.align(Alignment.Start).padding(bottom = 12.dp))

                    // Dropdown de Base
                    ExposedDropdownMenuBox(expanded = expandirBases, onExpandedChange = { expandirBases = !expandirBases }) {
                        OutlinedTextField(
                            value = baseSeleccionada.ifEmpty { "Selecciona tu Base Asignada" },
                            onValueChange = {}, readOnly = true,
                            leadingIcon = { Icon(Icons.Default.Storefront, contentDescription = null, tint = OrangeApp) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandirBases) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = OrangeApp, unfocusedBorderColor = Color.LightGray)
                        )
                        ExposedDropdownMenu(expanded = expandirBases, onDismissRequest = { expandirBases = false }) {
                            opcionesBase.forEach { base ->
                                DropdownMenuItem(text = { Text(base) }, onClick = { baseSeleccionada = base; expandirBases = false })
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    CustomTextField(value = codigoBase, onValueChange = { codigoBase = it }, label = "Código Secreto de la Base", icon = Icons.Default.Key, keyboardType = KeyboardType.Password)
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Contraseñas
                Divider(modifier = Modifier.padding(vertical = 16.dp), color = Color(0xFFEEEEEE))
                OutlinedTextField(
                    value = password, onValueChange = { password = it }, label = { Text("Contraseña", color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Gray) },
                    trailingIcon = { IconButton(onClick = { passwordVisible = !passwordVisible }) { Icon(imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = null, tint = Color.Gray) } },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = OrangeApp, unfocusedBorderColor = Color.LightGray, cursorColor = OrangeApp, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black)
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = confirmPassword, onValueChange = { confirmPassword = it }, label = { Text("Confirmar Contraseña", color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Gray) },
                    trailingIcon = { IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) { Icon(imageVector = if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = null, tint = Color.Gray) } },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), singleLine = true,
                    visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = OrangeApp, unfocusedBorderColor = Color.LightGray, cursorColor = OrangeApp, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black)
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Checkbox(
                        checked = acceptedTerms,
                        onCheckedChange = { acceptedTerms = it },
                        colors = CheckboxDefaults.colors(checkedColor = OrangeApp)
                    )

                    val annotatedString = androidx.compose.ui.text.buildAnnotatedString {
                        append("Acepto los ")

                        pushStringAnnotation(tag = "TERMS", annotation = "terms_conditions")
                        withStyle(style = androidx.compose.ui.text.SpanStyle(color = OrangeApp, fontWeight = FontWeight.Bold)) {
                            append("Términos y Condiciones")
                        }
                        pop()
                    }

                    androidx.compose.foundation.text.ClickableText(
                        text = annotatedString,
                        onClick = { offset ->
                            annotatedString.getStringAnnotations(tag = "TERMS", start = offset, end = offset)
                                .firstOrNull()?.let {
                                    navController.navigate(it.item) // Navega a la pantalla de términos
                                }
                        },
                        style = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, color = Color.Gray)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))

                // Botón de Registro Final
                Button(
                    onClick = {
                        if (email.isNotEmpty() && password.isNotEmpty() && password == confirmPassword) {
                            if (!acceptedTerms) {
                                Toast.makeText(context, "Debes aceptar los términos y condiciones", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            // --- VALIDACIÓN DE SEGURIDAD (NUEVO) ---
                            if (selectedRole == 1 && (rutaSeleccionada.isEmpty() || unidad.isEmpty())) {
                                Toast.makeText(context, "Faltan datos operativos del chofer", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            if (selectedRole == 2) {
                                if (baseSeleccionada.isEmpty()) {
                                    Toast.makeText(context, "Debes seleccionar una base", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                val codigoCorrecto = codigosDeSeguridad[baseSeleccionada]
                                if (codigoBase != codigoCorrecto) {
                                    Toast.makeText(context, "El código secreto es incorrecto", Toast.LENGTH_LONG).show()
                                    return@Button
                                }
                            }

                            // 1. Creamos el usuario en Firebase Auth (Solo si pasó las validaciones)
                            auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    val userId = auth.currentUser?.uid
                                    val database = FirebaseDatabase.getInstance().getReference("Usuarios")

                                    if (userId != null) {

                                        // 2. Guardamos la foto de forma segura
                                        var rutaLocal = ""
                                        if (imageUri != null) {
                                            rutaLocal = guardarFotoLocalmenteSeguro(context, imageUri!!, userId)
                                        }

                                        // 3. Preparamos los datos incluyendo la foto
                                        val userData = hashMapOf<String, Any>(
                                            "nombre" to name,
                                            "telefono" to phone,
                                            "correo" to email,
                                            "rol" to selectedRole,
                                            "fotoRuta" to rutaLocal
                                        )
                                        // Agregamos los datos del Chofer
                                        if (selectedRole == 1) {
                                            userData["licencia"] = license
                                            userData["marcaVehiculo"] = vehicleBrand
                                            userData["modeloVehiculo"] = vehicleModel
                                            userData["placas"] = vehiclePlates
                                            userData["unidad"] = unidad
                                            userData["lineaRuta"] = rutaSeleccionada
                                        }
                                        // Agregamos los datos del Checador
                                        if (selectedRole == 2) {
                                            userData["baseAsignada"] = baseSeleccionada
                                            // Nota: El código secreto NO se guarda en la BD del usuario por seguridad
                                        }

                                        // 4. Guardamos en BD y navegamos
                                        database.child(userId).setValue(userData)
                                            .addOnSuccessListener {
                                                Toast.makeText(context, "Registro exitoso. ¡Bienvenido!", Toast.LENGTH_SHORT).show()

                                                SessionManager.currentRoleIndex = selectedRole

                                                when (selectedRole) {
                                                    0 -> navController.navigate("passenger_home") { popUpTo(0) }
                                                    1 -> navController.navigate("driver_panel") { popUpTo(0) }
                                                    2 -> navController.navigate("checador_monitor") { popUpTo(0) } // Ajustado a tu nueva ruta de checador
                                                }
                                            }
                                            .addOnFailureListener { e ->
                                                Toast.makeText(context, "Error BD: ${e.message}", Toast.LENGTH_LONG).show()
                                            }
                                    }
                                } else {
                                    Toast.makeText(context, "Error Auth: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        } else {
                            Toast.makeText(context, "Verifica tus datos y contraseñas", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeApp)
                ) {
                    Text("Registrarse", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 32.dp, top = 16.dp)) {
                    Text("¿Ya tienes una cuenta?", color = Color.Gray, fontSize = 14.sp)
                    TextButton(onClick = { navController.popBackStack() }) {
                        Text("Inicia Sesión", color = OrangeApp, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

// Función antibalas para guardar la foto
fun guardarFotoLocalmenteSeguro(context: Context, uri: Uri, userId: String): String {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val file = File(context.filesDir, "perfil_$userId.jpg")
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

@Composable
fun CustomTextField(value: String, onValueChange: (String) -> Unit, label: String, icon: ImageVector, keyboardType: KeyboardType = KeyboardType.Text) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange, label = { Text(label, color = Color.Gray) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = Color.Gray) }, modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = OrangeApp, unfocusedBorderColor = Color.LightGray, cursorColor = OrangeApp, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black)
    )
}