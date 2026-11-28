package com.nexus.ai

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat

object Notificador {
    private const val CANAL_ID = "nexus_vivo"

    private fun crearCanal(ctx: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CANAL_ID, "NEXUS Vivo",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Mensajes y aprendizajes de tu criatura"
            }
            val manager = ctx.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    fun nuevoConocimiento(ctx: Context, mensaje: String) {
        crearCanal(ctx)
        val builder = NotificationCompat.Builder(ctx, CANAL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("NEXUS ha aprendido algo")
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        val manager = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(System.currentTimeMillis().toInt(), builder.build())
    }
}
