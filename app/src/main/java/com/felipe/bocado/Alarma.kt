package com.felipe.bocado

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/** Suena, vibra y deja una notificación cuando termina un temporizador */
object Alarma {
    private const val CANAL = "temporizadores"

    fun formato(ms: Long): String {
        val s = (ms + 999) / 1000
        return String.format(java.util.Locale.US, "%d:%02d", s / 60, s % 60)
    }

    fun avisar(ctx: Context, recetaId: String, receta: String, paso: Int) {
        try {
            RingtoneManager.getRingtone(ctx, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))?.play()
        } catch (e: Exception) { }
        try {
            val vib = ctx.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= 26) vib.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 400, 200, 400, 200, 400), -1))
            else @Suppress("DEPRECATION") vib.vibrate(1200)
        } catch (e: Exception) { }
        if (Build.VERSION.SDK_INT >= 26) {
            ctx.getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CANAL, "Temporizadores de cocina", NotificationManager.IMPORTANCE_HIGH)
            )
        }
        val n = NotificationCompat.Builder(ctx, CANAL)
            .setSmallIcon(R.drawable.ic_reloj)
            .setContentTitle("¡Tiempo! · $receta")
            .setContentText("Terminó el temporizador del paso $paso.")
            .setAutoCancel(true)
            .setContentIntent(android.app.PendingIntent.getActivity(ctx, (recetaId + paso).hashCode(),
                android.content.Intent(ctx, RecetaActivity::class.java).putExtra(RecetaActivity.EXTRA_ID, recetaId)
                    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        try { NotificationManagerCompat.from(ctx).notify((recetaId + paso).hashCode(), n) } catch (e: SecurityException) { }
    }
}
