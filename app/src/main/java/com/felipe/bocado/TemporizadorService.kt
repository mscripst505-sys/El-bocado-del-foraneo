package com.felipe.bocado

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat

/** Lleva los temporizadores en segundo plano y muestra la cuenta regresiva en la notificación */
class TemporizadorService : Service() {

    companion object {
        const val DETENER = "com.felipe.bocado.DETENER_TEMPORIZADOR"
        const val EXTRA_CLAVE = "clave"
        private const val CANAL = "temporizador_activo"
        private const val ID = 7001
    }

    private val manejador = Handler(Looper.getMainLooper())
    private var candado: PowerManager.WakeLock? = null
    private var enPrimerPlano = false

    private val revisar = object : Runnable {
        override fun run() {
            Temporizadores.sacarVencidos(this@TemporizadorService).forEach {
                Alarma.avisar(this@TemporizadorService, it.recetaId, it.receta, it.paso + 1)
            }
            if (!Temporizadores.hayActivos()) { terminar(); return }
            actualizarNotificacion()
            manejador.postDelayed(this, 1000)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Temporizadores.cargar(this)
        if (intent?.action == DETENER) {
            intent.getStringExtra(EXTRA_CLAVE)?.let { Temporizadores.detener(this, it) }
        }
        // Siempre pasar a primer plano: Android lo exige si nos iniciaron con startForegroundService
        ponerEnPrimerPlano()
        if (!Temporizadores.hayActivos()) { terminar(); return START_NOT_STICKY }
        if (candado == null) {
            // Que el teléfono no se duerma con la pantalla apagada y el temporizador suene a tiempo
            candado = (getSystemService(POWER_SERVICE) as PowerManager)
                .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "bocado:temporizador").apply {
                    setReferenceCounted(false)
                    acquire(3 * 60 * 60 * 1000L)
                }
        }
        manejador.removeCallbacks(revisar)
        manejador.post(revisar)
        return START_STICKY
    }

    private fun ponerEnPrimerPlano() {
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CANAL, "Temporizador en curso", NotificationManager.IMPORTANCE_LOW)
            )
        }
        try {
            ServiceCompat.startForeground(this, ID, construir(),
                if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0)
            enPrimerPlano = true
        } catch (e: Exception) { }
    }

    private fun construir(): android.app.Notification {
        val lista = Temporizadores.lista()
        val primero = lista.firstOrNull()
        val b = NotificationCompat.Builder(this, CANAL)
            .setSmallIcon(R.drawable.ic_reloj)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
        if (primero == null) return b.setContentTitle("Temporizador").build()
        b.setContentTitle("⏳ ${primero.receta} · paso ${primero.paso + 1}")
            .setContentText(if (lista.size > 1) "y ${lista.size - 1} temporizador${if (lista.size > 2) "es" else ""} más" else "Te aviso cuando termine")
            .setUsesChronometer(true)
            .setWhen(primero.fin)
            .setShowWhen(true)
        if (Build.VERSION.SDK_INT >= 24) b.setChronometerCountDown(true)
        val abrir = Intent(this, RecetaActivity::class.java)
            .putExtra(RecetaActivity.EXTRA_ID, primero.recetaId)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        b.setContentIntent(PendingIntent.getActivity(this, primero.clave.hashCode(), abrir,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
        val detener = Intent(this, TemporizadorService::class.java).setAction(DETENER).putExtra(EXTRA_CLAVE, primero.clave)
        val piDetener = if (Build.VERSION.SDK_INT >= 26)
            PendingIntent.getForegroundService(this, 1, detener, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        else PendingIntent.getService(this, 1, detener, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        b.addAction(R.drawable.ic_borrar, "Detener", piDetener)
        return b.build()
    }

    private var ultimaClave: String? = null
    private var ultimoTotal = -1

    private fun actualizarNotificacion() {
        // Solo cuando cambia algo: el cronómetro de la notificación cuenta solo
        val lista = Temporizadores.lista()
        val k = lista.firstOrNull()?.clave
        if (k == ultimaClave && lista.size == ultimoTotal) return
        ultimaClave = k; ultimoTotal = lista.size
        try { getSystemService(NotificationManager::class.java).notify(ID, construir()) } catch (e: Exception) { }
    }

    private fun terminar() {
        manejador.removeCallbacks(revisar)
        candado?.let { if (it.isHeld) it.release() }
        candado = null
        if (enPrimerPlano) ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        enPrimerPlano = false
        stopSelf()
    }

    override fun onDestroy() {
        manejador.removeCallbacks(revisar)
        candado?.let { if (it.isHeld) it.release() }
        super.onDestroy()
    }
}
