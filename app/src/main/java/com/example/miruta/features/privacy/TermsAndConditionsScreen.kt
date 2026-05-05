package com.example.miruta.features.privacy

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

private val BgLight = Color(0xFFFDFBFA)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermsAndConditionsScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Legal", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgLight)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BgLight)
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Términos y Condiciones de Uso",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Text(
                text = "Última actualización: Mayo 2026",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Contenido Legal Simulado
            LegalSection("1. Uso de la Aplicación", "Bienvenido a Mi Ruta. Al utilizar esta aplicación, aceptas regirte por estos términos. La aplicación está diseñada para facilitar la localización de transporte público en la región. El uso indebido del sistema, como generar falsas alertas o manipular el GPS, resultará en la suspensión de la cuenta.")

            LegalSection("2. Privacidad y GPS", "Para el correcto funcionamiento de Mi Ruta, requerimos acceso a la ubicación de tu dispositivo en tiempo real. Los datos de ubicación de los pasajeros son anónimos, mientras que la ubicación de las unidades operativas (Choferes) se comparte de manera pública dentro de la red para fines logísticos.")

            LegalSection("3. Responsabilidad", "Mi Ruta actúa únicamente como un servicio de información tecnológica. No somos dueños de las unidades de transporte (Ej. USSA, ATAH, ODT) y no nos hacemos responsables por retrasos, cambios de ruta de último momento, accidentes o pérdida de objetos dentro de las unidades.")

            LegalSection("4. Cuentas de Operadores", "Las cuentas de Chofer y Checador son propiedad administrativa. El Administrador se reserva el derecho de modificar rutas, bases asignadas o revocar el acceso si se detecta un incumplimiento de las normativas del sindicato o ruta correspondiente.")

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun LegalSection(title: String, content: String) {
    Column(modifier = Modifier.padding(bottom = 24.dp)) {
        Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray, modifier = Modifier.padding(bottom = 8.dp))
        Text(text = content, fontSize = 14.sp, color = Color.Gray, lineHeight = 22.sp)
    }
}