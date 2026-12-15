package com.example.decibelsafe

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

private const val CANAL_ALERTE = "alerte_bruit"
private const val ID_NOTIFICATION_ALERTE = 1

fun creerCanalAlerte(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val canal = NotificationChannel(
            CANAL_ALERTE,
            "Alertes de bruit",
            NotificationManager.IMPORTANCE_HIGH
        )

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(canal)
    }
}

fun afficherAlerteLocale(context: Context, niveau: Int) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED
    ) {
        return
    }

    // Le texte de la notification reprend le niveau qui vient de dépasser le seuil.
    val notification = NotificationCompat.Builder(context, CANAL_ALERTE)
        .setSmallIcon(R.drawable.ic_notification_alerte)
        .setContentTitle("Bruit trop élevé !")
        .setContentText("Niveau détecté : $niveau dB relatifs")
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .build()

    NotificationManagerCompat.from(context).notify(
        ID_NOTIFICATION_ALERTE,
        notification
    )
}
