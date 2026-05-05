package com.example.miruta.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.miruta.MainActivity // Cambia esto si tu actividad principal se llama diferente
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlin.random.Random

class MyFirebaseMessagingService : FirebaseMessagingService() {

    // Esta función se dispara cada vez que llega una notificación y la app está en PRIMER PLANO
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.d("FCM_TAG", "Mensaje recibido de: ${remoteMessage.from}")

        // Verificamos si el mensaje contiene datos
        if (remoteMessage.data.isNotEmpty()) {
            Log.d("FCM_TAG", "Datos del mensaje: ${remoteMessage.data}")
        }

        // Verificamos si el mensaje contiene una notificación (título y cuerpo)
        remoteMessage.notification?.let {
            Log.d("FCM_TAG", "Cuerpo de la notificación: ${it.body}")
            mostrarNotificacion(it.title ?: "Mi Ruta", it.body ?: "Tienes un nuevo mensaje")
        }
    }

    // Esta función se dispara cuando Firebase le asigna un "Token" único a este teléfono
    override fun onNewToken(token: String) {
        Log.d("FCM_TAG", "Nuevo token generado: $token")
        // Aquí en el futuro puedes guardar este token en tu Realtime Database
        // para saber a qué celular exacto mandarle un mensaje.
    }

    // Función para dibujar la notificación en la pantalla del celular
    private fun mostrarNotificacion(titulo: String, mensaje: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )

        val canalId = "mi_ruta_alertas"

        val notificacionBuilder = NotificationCompat.Builder(this, canalId)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Pon aquí tu icono: R.drawable.ic_tu_icono
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // En Android 8.0 (Oreo) o superior, es obligatorio crear un "Canal de Notificaciones"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                canalId,
                "Alertas de Mi Ruta",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Canal para avisos de tráfico, llegadas y emergencias"
            }
            notificationManager.createNotificationChannel(canal)
        }

        // Mostramos la notificación con un ID aleatorio para que no se sobreescriban
        notificationManager.notify(Random.nextInt(), notificacionBuilder.build())
    }
}