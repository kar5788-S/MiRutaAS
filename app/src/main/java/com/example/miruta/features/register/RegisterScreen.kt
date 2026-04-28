package com.example.miruta.features.register

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.miruta.features.login.BgLight
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.VisualTransformation
import com.example.miruta.features.login.OrangeApp
import com.google.firebase.auth.FirebaseAuth
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext


@Composable
fun RegisterScreen(navController: NavController) {
    // Estados base para todos los usuarios
    var selectedRole by remember { mutableStateOf(0) } // 0=Pasajero, 1=Chofer, 2=Checador
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var acceptedTerms by remember { mutableStateOf(false) }

    // Estados específicos para Chofer
    var license by remember { mutableStateOf("") }
    var vehicleBrand by remember { mutableStateOf("") }
    var vehicleModel by remember { mutableStateOf("") }
    var vehiclePlates by remember { mutableStateOf("") }

    // Estado específico para Administrador
    var adminCode by remember { mutableStateOf("") }

    val roles = listOf("Pasajero", "Chofer", "Admin")

    //Firebase
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgLight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Crear Cuenta",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = OrangeApp,
                modifier = Modifier.padding(bottom = 24.dp, top = 16.dp)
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

            // Foto de perfil (Opcional)
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEEEEEE))
                    .clickable { /* Lógica para abrir galería */ },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AddAPhoto,
                    contentDescription = "Agregar foto",
                    tint = Color.Gray,
                    modifier = Modifier.size(40.dp)
                )
            }
            Text(
                text = "Foto de perfil (Opcional)",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )

            // --- CAMPOS COMUNES ---
            CustomTextField(value = name, onValueChange = { name = it }, label = "Nombre completo", icon = Icons.Default.Person)
            Spacer(modifier = Modifier.height(12.dp))
            CustomTextField(value = phone, onValueChange = { phone = it }, label = "Número telefónico", icon = Icons.Default.Phone, keyboardType = KeyboardType.Phone)
            Spacer(modifier = Modifier.height(12.dp))
            CustomTextField(value = email, onValueChange = { email = it }, label = "Correo electrónico", icon = Icons.Default.Email, keyboardType = KeyboardType.Email)
            Spacer(modifier = Modifier.height(12.dp))

            // --- CAMPOS DINÁMICOS SEGÚN EL ROL ---

            // Si es Chofer (1)
            if (selectedRole == 1) {
                Divider(modifier = Modifier.padding(vertical = 16.dp), color = Color(0xFFEEEEEE))
                Text("Información del Vehículo y Licencia", fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.align(Alignment.Start).padding(bottom = 12.dp))

                CustomTextField(value = license, onValueChange = { license = it }, label = "Número de Licencia", icon = Icons.Default.Badge)
                Spacer(modifier = Modifier.height(12.dp))
                CustomTextField(value = vehicleBrand, onValueChange = { vehicleBrand = it }, label = "Marca del Vehículo", icon = Icons.Default.DirectionsCar)
                Spacer(modifier = Modifier.height(12.dp))
                CustomTextField(value = vehicleModel, onValueChange = { vehicleModel = it }, label = "Modelo del Vehículo", icon = Icons.Default.DirectionsCar)
                Spacer(modifier = Modifier.height(12.dp))
                CustomTextField(value = vehiclePlates, onValueChange = { vehiclePlates = it }, label = "Placas", icon = Icons.Default.Numbers)
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Si es Administrador (2)
            if (selectedRole == 2) {
                Divider(modifier = Modifier.padding(vertical = 16.dp), color = Color(0xFFEEEEEE))
                Text("Seguridad Administrativa", fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.align(Alignment.Start).padding(bottom = 12.dp))

                CustomTextField(value = adminCode, onValueChange = { adminCode = it }, label = "Código de Super Admin", icon = Icons.Default.Key, keyboardType = KeyboardType.Password)
                Spacer(modifier = Modifier.height(12.dp))
            }

            // --- CONTRASEÑAS ---
            Divider(modifier = Modifier.padding(vertical = 16.dp), color = Color(0xFFEEEEEE))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Gray) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = null, tint = Color.Gray)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = OrangeApp, unfocusedBorderColor = Color.LightGray, cursorColor = OrangeApp, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("Confirmar Contraseña", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Gray) },
                trailingIcon = {
                    IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                        Icon(
                            imageVector = if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = null,
                            tint = Color.Gray
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = OrangeApp, unfocusedBorderColor = Color.LightGray, cursorColor = OrangeApp, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Términos y condiciones
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = acceptedTerms,
                    onCheckedChange = { acceptedTerms = it },
                    colors = CheckboxDefaults.colors(checkedColor = OrangeApp)
                )
                Text(text = "Acepto los Términos y Condiciones", fontSize = 14.sp, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Botón de Registro
            // Botón Principal de Acceso
            // Botón de Registro
            Button(
                onClick = {
                    // 1. Validamos que los campos no estén vacíos y las contraseñas coincidan
                    if (email.isNotEmpty() && password.isNotEmpty() && password == confirmPassword) {

                        // 2. Le pedimos a Firebase que cree el usuario
                        auth.createUserWithEmailAndPassword(email, password)
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    // ¡Éxito!
                                    Toast.makeText(context, "Registro exitoso", Toast.LENGTH_SHORT).show()
                                    navController.popBackStack() // Lo regresamos al Login
                                } else {
                                    // Falló (por ejemplo, correo ya registrado o contraseña muy corta)
                                    Toast.makeText(context, "Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                    } else {
                        Toast.makeText(context, "Verifica tus datos y contraseñas", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = OrangeApp)
            ) {
                Text(
                    text = "Registrarse",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // Volver al Login
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 32.dp)) {
                Text(text = "¿Ya tienes una cuenta?", color = Color.Gray, fontSize = 14.sp)
                TextButton(onClick = { navController.popBackStack() }) {
                    Text(text = "Inicia Sesión", color = OrangeApp, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

// Función auxiliar para no repetir código en los campos de texto normales
@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = Color.Gray) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = Color.Gray) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = OrangeApp,
            unfocusedBorderColor = Color.LightGray,
            cursorColor = OrangeApp,
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black
        )
    )
}
