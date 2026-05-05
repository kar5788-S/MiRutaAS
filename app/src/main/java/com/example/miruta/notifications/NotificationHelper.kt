package com.example.miruta.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import kotlin.random.Random

object NotificationHelper {
    private const val CANAL_ID = "canal_miruta_alertas"

    // 1. Crear el canal (Obligatorio en Android modernos)
    fun inicializar(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL_ID,
                "Alertas de Mi Ruta",
                NotificationManager.IMPORTANCE_HIGH // IMPORTANCE_HIGH hace que salte en la pantalla
            ).apply {
                description = "Avisos de llegadas y emergencias"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(canal)
        }
    }

    // 2. Función para lanzar la alerta visual
    fun lanzarNotificacion(context: Context, titulo: String, mensaje: String) {
        // Verificamos si el usuario dio permiso en Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return // Si no hay permiso, no hacemos nada
            }
        }

        val builder = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Icono por defecto
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(context)) {
            notify(Random.nextInt(), builder.build()) // ID aleatorio para que no se borren entre sí
        }
    }
}