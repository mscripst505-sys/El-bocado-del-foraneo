package com.felipe.bocado

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.VibrationEffect
import android.os.Vibrator
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton

/** Una receta: ingredientes con porciones ajustables y pasos con temporizador */
class RecetaActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "id"
        private const val CANAL = "temporizadores"
    }

    private lateinit var receta: Receta
    private lateinit var recetario: Recetario
    private lateinit var despensa: Despensa
    private var porciones = 1
    private val relojes = mutableMapOf<Int, CountDownTimer>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_receta)
        recetario = Recetario.de(this)
        despensa = Despensa(this)
        receta = recetario.receta(intent.getStringExtra(EXTRA_ID) ?: "") ?: run { finish(); return }
        porciones = receta.porciones

        // Mientras cocinas, la pantalla no se apaga
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val barra = findViewById<MaterialToolbar>(R.id.barraReceta)
        barra.title = Recetario.CATEGORIAS[receta.categoria]
        barra.setNavigationOnClickListener { finish() }
        barra.inflateMenu(R.menu.receta)
        val estrella = barra.menu.findItem(R.id.m_favorito)
        fun pintarEstrella() {
            val fav = receta.id in despensa.favoritos
            estrella.setIcon(if (fav) R.drawable.ic_favorito else R.drawable.ic_favorito_borde)
            estrella.icon?.setTint(ContextCompat.getColor(this, android.R.color.white))
            estrella.title = if (fav) "Quitar de favoritos" else "Agregar a favoritos"
        }
        pintarEstrella()
        barra.setOnMenuItemClickListener {
            val fav = receta.id in despensa.favoritos
            despensa.favoritos = if (fav) despensa.favoritos - receta.id else despensa.favoritos + receta.id
            pintarEstrella()
            Toast.makeText(this, if (fav) "Quitada de favoritos" else "Guardada en favoritos ⭐", Toast.LENGTH_SHORT).show()
            true
        }

        findViewById<TextView>(R.id.rNombre).text = receta.nombre
        findViewById<TextView>(R.id.rDescripcion).text = receta.descripcion
        val equipo = receta.equipo.joinToString(" y ") { if (it == "estufa") "estufa" else "licuadora" }
        findViewById<TextView>(R.id.rDatos).text = "⏱ ${receta.minutos} min · ${receta.dificultad}" +
            if (equipo.isNotEmpty()) " · Usa $equipo" else " · Sin estufa"

        findViewById<MaterialButton>(R.id.rMenos).setOnClickListener { if (porciones > 1) { porciones--; pintarIngredientes() } }
        findViewById<MaterialButton>(R.id.rMas).setOnClickListener { if (porciones < 12) { porciones++; pintarIngredientes() } }
        findViewById<MaterialButton>(R.id.rAgregarFaltantes).setOnClickListener { agregarFaltantes() }

        pintarIngredientes()
        pintarPasos()
    }

    override fun onDestroy() {
        relojes.values.forEach { it.cancel() }
        super.onDestroy()
    }

    private fun factor() = porciones.toDouble() / receta.porciones

    private fun pintarIngredientes() {
        findViewById<TextView>(R.id.rPorciones).text = porciones.toString()
        val cont = findViewById<LinearLayout>(R.id.rIngredientes)
        cont.removeAllViews()
        val tengo = despensa.refri
        val basicos = despensa.basicos(recetario)
        val verde = ContextCompat.getColor(this, R.color.tengo)
        val rojo = ContextCompat.getColor(this, R.color.falta)
        val d = resources.displayMetrics.density
        receta.ingredientes.forEach { l ->
            val ing = recetario.ingrediente(l.id) ?: return@forEach
            val loTengo = l.id in tengo || l.id in basicos
            val marca = if (loTengo) "✓  " else "✗  "
            val cantidad = Cantidades.texto(l.cant, l.unidad, factor())
            val texto = "$marca${ing.nombre} — $cantidad" + if (l.opcional) "  (opcional)" else ""
            val s = SpannableString(texto)
            s.setSpan(ForegroundColorSpan(if (loTengo) verde else if (l.opcional) 0x99888888.toInt() else rojo), 0, 1, 0)
            cont.addView(TextView(this).apply {
                text = s
                textSize = 17f
                setPadding(0, (6 * d).toInt(), 0, (6 * d).toInt())
                if (l.opcional && !loTengo) alpha = 0.7f
            })
        }
        val faltan = Cocina.faltantes(receta, tengo, basicos)
        findViewById<View>(R.id.rAgregarFaltantes).visibility = if (faltan.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun agregarFaltantes() {
        val faltan = Cocina.faltantes(receta, despensa.refri, despensa.basicos(recetario))
        val textos = faltan.mapNotNull { id ->
            val ing = recetario.ingrediente(id) ?: return@mapNotNull null
            val l = receta.ingredientes.first { it.id == id }
            "${ing.nombre} (${Cantidades.texto(l.cant, l.unidad, factor())})"
        }
        val n = despensa.agregarCompras(textos)
        Toast.makeText(
            this,
            if (n == 0) "Ya estaba en tu lista de compras" else "Se agregaron $n ingrediente${if (n == 1) "" else "s"} a tu lista de compras",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun pintarPasos() {
        val cont = findViewById<LinearLayout>(R.id.rPasos)
        receta.pasos.forEachIndexed { i, paso ->
            val v = layoutInflater.inflate(R.layout.item_paso, cont, false)
            v.findViewById<TextView>(R.id.pasoNumero).text = (i + 1).toString()
            v.findViewById<TextView>(R.id.pasoTexto).text = paso.texto
            val boton = v.findViewById<MaterialButton>(R.id.pasoTemporizador)
            paso.minutos?.let { min ->
                boton.visibility = View.VISIBLE
                boton.text = "Temporizador: ${formato(min * 60_000L)}"
                boton.setOnClickListener { alternarReloj(i, min, boton) }
            }
            cont.addView(v)
        }
    }

    private fun formato(ms: Long): String {
        val s = (ms + 999) / 1000
        return String.format(java.util.Locale.US, "%d:%02d", s / 60, s % 60)
    }

    private fun alternarReloj(i: Int, minutos: Int, boton: MaterialButton) {
        relojes[i]?.let {
            it.cancel()
            relojes.remove(i)
            boton.text = "Temporizador: ${formato(minutos * 60_000L)}"
            return
        }
        val reloj = object : CountDownTimer(minutos * 60_000L, 500) {
            override fun onTick(restante: Long) {
                boton.text = "⏳ ${formato(restante)}  ·  toca para detener"
            }
            override fun onFinish() {
                relojes.remove(i)
                boton.text = "✅ ¡Listo! (paso ${i + 1})"
                avisarListo(i + 1)
            }
        }
        relojes[i] = reloj
        reloj.start()
    }

    /** Suena, vibra y deja una notificación por si estás en otra app */
    private fun avisarListo(paso: Int) {
        try {
            RingtoneManager.getRingtone(this, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))?.play()
        } catch (e: Exception) { }
        try {
            val vib = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= 26) vib.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 400, 200, 400, 200, 400), -1))
            else @Suppress("DEPRECATION") vib.vibrate(1200)
        } catch (e: Exception) { }
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CANAL, "Temporizadores de cocina", NotificationManager.IMPORTANCE_HIGH)
            )
        }
        val n = NotificationCompat.Builder(this, CANAL)
            .setSmallIcon(R.drawable.ic_reloj)
            .setContentTitle("¡Tiempo! · ${receta.nombre}")
            .setContentText("Terminó el temporizador del paso $paso.")
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        try { NotificationManagerCompat.from(this).notify(paso, n) } catch (e: SecurityException) { }
    }
}
