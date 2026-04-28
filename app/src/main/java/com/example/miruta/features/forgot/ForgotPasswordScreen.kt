package com.example.miruta.features.forgot

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import com.example.miruta.features.login.BgLight
import com.example.miruta.features.login.OrangeApp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(navController: NavController) {
    // Controla en qué parte del proceso estamos (1 = Pedir datos, 2 = Código, 3 = Nueva Contraseña)
    var currentStep by remember { mutableStateOf(1) }

    // Variables de estado
    var selectedRole by remember { mutableStateOf(0) }
    val roles = listOf("Pasajero", "Chofer", "Admin")
    var emailOrPhone by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("") },
                navigationIcon = {
                    IconButton(onClick = {
                        // Si está en el paso 1, regresa al Login. Si no, retrocede un paso.
                        if (currentStep == 1) navController.popBackStack() else currentStep--
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar", tint = OrangeApp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgLight)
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
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // El Crossfade hace que el cambio entre pasos se vea animado y profesional
                Crossfade(targetState = currentStep, label = "PasosRecuperacion") { step ->
                    when (step) {
                        1 -> PasoSolicitarCodigo(
                            selectedRole = selectedRole,
                            onRoleChange = { selectedRole = it },
                            roles = roles,
                            emailOrPhone = emailOrPhone,
                            onEmailOrPhoneChange = { emailOrPhone = it },
                            onNext = { currentStep = 2 }
                        )
                        2 -> PasoVerificarCodigo(
                            emailOrPhone = emailOrPhone,
                            otpCode = otpCode,
                            onOtpChange = { otpCode = it },
                            onNext = { currentStep = 3 }
                        )
                        3 -> PasoNuevaContrasena(
                            newPassword = newPassword,
                            onNewPasswordChange = { newPassword = it },
                            confirmPassword = confirmPassword,
                            onConfirmPasswordChange = { confirmPassword = it },
                            passwordVisible = passwordVisible,
                            onPasswordVisibilityChange = { passwordVisible = it },
                            confirmPasswordVisible = confirmPasswordVisible, // <-- Pasamos el valor
                            onConfirmPasswordVisibilityChange = { confirmPasswordVisible = it }, // <-- Pasamos la función de cambio
                            onFinish = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PasoSolicitarCodigo(
    selectedRole: Int, onRoleChange: (Int) -> Unit, roles: List<String>,
    emailOrPhone: String, onEmailOrPhoneChange: (String) -> Unit, onNext: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.LockReset, contentDescription = null, modifier = Modifier.size(80.dp), tint = OrangeApp)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Recuperar Contraseña", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Text(
            text = "Selecciona tu tipo de cuenta e ingresa tu correo o teléfono para recibir un código de recuperación.",
            color = Color.Gray, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 16.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth().background(Color(0xFFEEEEEE), RoundedCornerShape(12.dp)).padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            roles.forEachIndexed { index, role ->
                val isSelected = selectedRole == index
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(if (isSelected) OrangeApp else Color.Transparent).clickable { onRoleChange(index) }.padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(role, color = if (isSelected) Color.White else Color.Gray, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(
            value = emailOrPhone, onValueChange = onEmailOrPhoneChange,
            label = { Text("Correo o Teléfono", color = Color.Gray) },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color.Gray) },
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = OrangeApp, unfocusedBorderColor = Color.LightGray, cursorColor = OrangeApp)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onNext, modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = OrangeApp)
        ) {
            Text("Enviar Código", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun PasoVerificarCodigo(emailOrPhone: String, otpCode: String, onOtpChange: (String) -> Unit, onNext: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.MarkEmailRead, contentDescription = null, modifier = Modifier.size(80.dp), tint = OrangeApp)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Verifica tu Identidad", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Text(
            text = "Ingresa el código de 6 dígitos que enviamos a:\n$emailOrPhone",
            color = Color.Gray, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 16.dp)
        )
        OutlinedTextField(
            value = otpCode, onValueChange = { if (it.length <= 6) onOtpChange(it) }, // Limita a 6 caracteres
            label = { Text("Código de 6 dígitos", color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontSize = 24.sp, letterSpacing = 8.sp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = OrangeApp, unfocusedBorderColor = Color.LightGray, cursorColor = OrangeApp)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onNext, modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = OrangeApp)
        ) {
            Text("Verificar", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun PasoNuevaContrasena(
    newPassword: String, onNewPasswordChange: (String) -> Unit,
    confirmPassword: String, onConfirmPasswordChange: (String) -> Unit,
    passwordVisible: Boolean, onPasswordVisibilityChange: (Boolean) -> Unit,
    confirmPasswordVisible: Boolean, onConfirmPasswordVisibilityChange: (Boolean) -> Unit, // <-- Añadido aquí
    onFinish: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.VpnKey, contentDescription = null, modifier = Modifier.size(80.dp), tint = OrangeApp)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Nueva Contraseña", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Text("Crea una nueva contraseña segura para tu cuenta.", color = Color.Gray, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 16.dp))

        OutlinedTextField(
            value = newPassword, onValueChange = onNewPasswordChange,
            label = { Text("Nueva Contraseña", color = Color.Gray) },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Gray) },
            trailingIcon = {
                IconButton(onClick = { onPasswordVisibilityChange(!passwordVisible) }) {
                    Icon(if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = null, tint = Color.Gray)
                }
            },
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = OrangeApp, unfocusedBorderColor = Color.LightGray, cursorColor = OrangeApp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { onConfirmPasswordChange(it) }, // <-- Cambio aquí
            label = { Text("Confirmar Contraseña", color = Color.Gray) },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Gray) },
            trailingIcon = {
                IconButton(onClick = { onConfirmPasswordVisibilityChange(!confirmPasswordVisible) }) { // <-- Cambio aquí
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
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onFinish, modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = OrangeApp)
        ) {
            Text("Restablecer y Entrar", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}