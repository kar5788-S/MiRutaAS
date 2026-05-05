package com.example.miruta.features.admin

import android.content.Context
import android.os.Environment
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.miruta.core.theme.ui.BgLight
import com.example.miruta.core.theme.ui.OrangeApp
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminReportsScreen(navController: NavController) {
    val context = LocalContext.current

    // Estados de los menús y selecciones
    var expandedMenu by remember { mutableStateOf(false) }
    var tipoReporte by remember { mutableStateOf("Operaciones Diarias") }
    val tiposDeReporte = listOf("Operaciones Diarias", "Desempeño de Choferes", "Eficiencia de Rutas", "Análisis de Puntualidad")

    // Estado para los chips de filtro rápido
    var filtroRapido by remember { mutableStateOf("Esta Semana") }

    // Estados para los switches automáticos
    var autoSemanal by remember { mutableStateOf(false) }
    var autoQuincenal by remember { mutableStateOf(false) }
    var autoMensual by remember { mutableStateOf(true) }

    // Estados para el Calendario (Date Picker)
    var mostrarCalendario by remember { mutableStateOf(false) }
    var fechaSeleccionada by remember { mutableStateOf<String?>(null) }
    val datePickerState = rememberDatePickerState()

    // Lógica para mostrar el diálogo del calendario
    if (mostrarCalendario) {
        DatePickerDialog(
            onDismissRequest = { mostrarCalendario = false },
            confirmButton = {
                TextButton(onClick = {
                    mostrarCalendario = false
                    datePickerState.selectedDateMillis?.let { millis ->
                        // Convertir los milisegundos a una fecha legible
                        val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        fechaSeleccionada = formato.format(Date(millis))
                        filtroRapido = "Personalizado" // Quitamos la selección de Hoy/Semana/Mes
                    }
                }) { Text("Aceptar", color = OrangeApp, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCalendario = false }) { Text("Cancelar", color = Color.Gray) }
            },
            colors = DatePickerDefaults.colors(containerColor = Color.White)
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    selectedDayContainerColor = OrangeApp,
                    todayDateBorderColor = OrangeApp,
                    todayContentColor = OrangeApp
                )
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Generación de Reportes", fontWeight = FontWeight.Bold, fontSize = 28.sp) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BgLight)
            )
        },
        bottomBar = { AdminBottomNavBar(navController) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BgLight)
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // --- TIPO DE REPORTE ---
            Text("Tipo de Reporte", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 8.dp))
            ExposedDropdownMenuBox(
                expanded = expandedMenu,
                onExpandedChange = { expandedMenu = !expandedMenu }
            ) {
                OutlinedTextField(
                    value = tipoReporte,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMenu) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = OrangeApp)
                )
                ExposedDropdownMenu(
                    expanded = expandedMenu,
                    onDismissRequest = { expandedMenu = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    tiposDeReporte.forEach { seleccion ->
                        DropdownMenuItem(
                            text = { Text(seleccion) },
                            onClick = {
                                tipoReporte = seleccion
                                expandedMenu = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- RANGO DE FECHAS ---
            Text("Rango de Fechas", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChipCustom(text = "Hoy", selected = filtroRapido == "Hoy", onClick = { filtroRapido = "Hoy"; fechaSeleccionada = null })
                FilterChipCustom(text = "Esta Semana", selected = filtroRapido == "Esta Semana", onClick = { filtroRapido = "Esta Semana"; fechaSeleccionada = null })
                FilterChipCustom(text = "Este Mes", selected = filtroRapido == "Este Mes", onClick = { filtroRapido = "Este Mes"; fechaSeleccionada = null })
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Botón de Calendario Personalizado
            OutlinedButton(
                onClick = { mostrarCalendario = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.DateRange, contentDescription = null, tint = OrangeApp)
                Spacer(modifier = Modifier.width(8.dp))
                // Si el usuario seleccionó una fecha, la mostramos en el botón
                Text(
                    text = fechaSeleccionada ?: "Seleccionar fechas personalizadas",
                    color = if (fechaSeleccionada != null) Color.Black else Color.DarkGray,
                    fontWeight = if (fechaSeleccionada != null) FontWeight.Bold else FontWeight.Normal
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- REPORTES AUTOMÁTICOS ---
            Text("Reportes Automáticos", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 8.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SwitchRow(label = "Reporte Semanal", checked = autoSemanal, onCheckedChange = { autoSemanal = it })
                    Divider(color = Color(0xFFEEEEEE))
                    SwitchRow(label = "Reporte Quincenal", checked = autoQuincenal, onCheckedChange = { autoQuincenal = it })
                    Divider(color = Color(0xFFEEEEEE))
                    SwitchRow(label = "Reporte Mensual", checked = autoMensual, onCheckedChange = { autoMensual = it })
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- BOTÓN DESCARGAR ---
            Button(
                onClick = {
                    val fechaReporte = fechaSeleccionada ?: filtroRapido
                    generarYDescargarReporteMock(context, tipoReporte, fechaReporte)
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = OrangeApp)
            ) {
                Icon(Icons.Default.Download, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generar y Descargar", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// Función que crea el archivo CSV (Excel) con datos falsos simulando la Base de Datos
fun generarYDescargarReporteMock(context: Context, tipoReporte: String, fecha: String) {
    try {
        // Creamos un nombre de archivo bonito y único
        val nombreLimpio = tipoReporte.replace(" ", "_")
        val timestamp = SimpleDateFormat("HHmmss", Locale.getDefault()).format(Date())
        val fileName = "Reporte_${nombreLimpio}_${timestamp}.csv"

        // Generamos el contenido del archivo CSV (Valores separados por comas, legibles por Excel)
        val contenidoCSV = StringBuilder()
        contenidoCSV.append("Reporte: $tipoReporte\n")
        contenidoCSV.append("Fecha/Periodo: $fecha\n\n")

        contenidoCSV.append("Unidad,Linea,Estado,Hora Registro,Notas\n")
        // Datos Ficticios
        contenidoCSV.append("120,USSA,A tiempo,08:15 AM,Sin novedades\n")
        contenidoCSV.append("123,USSA,Retrasado,08:30 AM,Tráfico en el centro\n")
        contenidoCSV.append("005,Tec,A tiempo,09:00 AM,Fin de turno matutino\n")
        contenidoCSV.append("205,ODT,Retrasado,09:45 AM,Desvío por obras\n")

        // Guardamos el archivo en la carpeta "Documentos" de la aplicación en el teléfono
        val directorio = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
        val archivo = File(directorio, fileName)

        FileOutputStream(archivo).use { output ->
            output.write(contenidoCSV.toString().toByteArray())
        }

        // Le avisamos al usuario que fue un éxito
        Toast.makeText(context, "¡Descarga Exitosa! Guardado en Documentos como $fileName", Toast.LENGTH_LONG).show()

    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Error al generar el reporte", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun FilterChipCustom(text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (selected) OrangeApp else Color(0xFFEEEEEE),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = text,
            color = if (selected) Color.White else Color.Gray,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 16.sp, color = Color.DarkGray)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = OrangeApp,
                uncheckedThumbColor = Color.Gray,
                uncheckedTrackColor = Color(0xFFEEEEEE)
            )
        )
    }
}