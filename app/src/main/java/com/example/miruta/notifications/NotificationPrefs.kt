package com.example.miruta.notifications

import android.content.Context

class NotificationPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("NotifPrefs", Context.MODE_PRIVATE)

    // Alertas de Tráfico (Por defecto en true)
    fun isTraficoEnabled(): Boolean = prefs.getBoolean("trafico", true)
    fun setTraficoEnabled(enabled: Boolean) = prefs.edit().putBoolean("trafico", enabled).apply()

    // Promociones y Novedades (Por defecto en true)
    fun isPromosEnabled(): Boolean = prefs.getBoolean("promos", true)
    fun setPromosEnabled(enabled: Boolean) = prefs.edit().putBoolean("promos", enabled).apply()
}