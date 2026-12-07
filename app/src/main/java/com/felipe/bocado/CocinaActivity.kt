package com.felipe.bocado

import android.os.Bundle
import android.os.CountDownTimer
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.AnimationUtils
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.LinearProgressIndicator
import kotlin.math.abs

/** Modo cocina: un paso a la vez, en letra grande, con su temporizador */
class CocinaActivity : AppCompatActivity() {

    companion object { const val EXTRA_ID = "id" }

    private lateinit var receta: Receta
    private var paso = 0
    private var reloj: CountDownTimer? = null
    private var relojPaso = -1
    private var restante = 0L

    private lateinit var tNumero: TextView
    private lateinit var tTexto: TextView
    private lateinit var tEmoji: TextView
    private lateinit var bReloj: MaterialButton
    private lateinit var bAnterior: MaterialButton
    private lateinit var bSiguiente: MaterialButton
    private lateinit var progreso: LinearProgressIndicator
    private lateinit var contenido: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cocina)
        receta = Recetario.de(this).receta(intent.getStringExtra(EXTRA_ID) ?: "") ?: run { finish(); return }
        paso = savedInstanceState?.getInt("paso") ?: 0
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val barra = findViewById<MaterialToolbar>(R.id.barraCocina)
        barra.title = receta.nombre
        barra.subtitle = "Modo cocina"
        barra.setNavigationOnClickListener { finish() }

        tNumero = findViewById(R.id.cNumero)
        tTexto = findViewById(R.id.cTexto)
        tEmoji = findViewById(R.id.cEmoji)
        bReloj = findViewById(R.id.cTemporizador)
        bAnterior = findViewById(R.id.cAnterior)
        bSiguiente = findViewById(R.id.cSiguiente)
        progreso = findViewById(R.id.cProgreso)
        contenido = findViewById(R.id.cContenido)
        progreso.max = receta.pasos.size

        bAnterior.setOnClickListener { ir(paso - 1) }
        bSiguiente.setOnClickListener {
            if (paso < receta.pasos.size) ir(paso + 1) else finish()
        }
        bReloj.setOnClickListener { alternarReloj() }

        // Deslizar a los lados también cambia de paso (útil con las manos ocupadas)
        val gestos = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent) = true
            override fun onFling(e1: MotionEvent?, e2: MotionEvent, vx: Float, vy: Float): Boolean {
                if (e1 == null || abs(vx) < abs(vy) || abs(e2.x - e1.x) < 120) return false
                if (vx < 0 && paso < receta.pasos.size) ir(paso + 1) else if (vx > 0) ir(paso - 1)
                return true
            }
        })
        contenido.setOnTouchListener { v, ev -> gestos.onTouchEvent(ev).also { if (ev.action == MotionEvent.ACTION_UP) v.performClick() } }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { if (paso > 0) ir(paso - 1) else finish() }
        })
        pintar(0)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("paso", paso)
    }

    override fun onDestroy() {
        reloj?.cancel()
        super.onDestroy()
    }

    private fun ir(nuevo: Int) {
        if (nuevo < 0 || nuevo > receta.pasos.size || nuevo == paso) return
        val dir = nuevo - paso
        paso = nuevo
        pintar(dir)
    }

    /** paso == pasos.size es la pantalla final de "¡Buen provecho!" */
    private fun pintar(direccion: Int) {
        val total = receta.pasos.size
        progreso.setProgressCompat((paso + 1).coerceAtMost(total), true)
        bAnterior.isEnabled = paso > 0
        if (paso >= total) {
            tEmoji.text = receta.emoji
            tEmoji.visibility = View.VISIBLE
            tNumero.text = "¡Listo!"
            tTexto.text = "¡Buen provecho! 🎉\n\nYa terminaste: ${receta.nombre}."
            bReloj.visibility = View.GONE
            bSiguiente.text = "Terminar"
        } else {
            val p = receta.pasos[paso]
            tEmoji.visibility = if (paso == 0) View.VISIBLE else View.GONE
            tEmoji.text = receta.emoji
            tNumero.text = "Paso ${paso + 1} de $total"
            tTexto.text = p.texto
            bSiguiente.text = if (paso == total - 1) "Terminé" else "Siguiente"
            if (p.minutos != null) {
                bReloj.visibility = View.VISIBLE
                pintarReloj()
            } else bReloj.visibility = View.GONE
        }
        if (direccion != 0) {
            contenido.startAnimation(AnimationUtils.loadAnimation(this,
                if (direccion > 0) R.anim.entra_derecha else R.anim.entra_izquierda))
        }
        contenido.announceForAccessibility("${tNumero.text}. ${tTexto.text}")
    }

    private fun pintarReloj() {
        val min = receta.pasos.getOrNull(paso)?.minutos ?: return
        bReloj.text = when {
            relojPaso == paso && reloj != null -> "⏳ ${Alarma.formato(restante)} · detener"
            relojPaso == paso && restante == 0L -> "✅ ¡Tiempo!"
            relojPaso >= 0 && reloj != null -> "Iniciar ${Alarma.formato(min * 60_000L)} (hay otro corriendo)"
            else -> "Iniciar ${Alarma.formato(min * 60_000L)}"
        }
    }

    private fun alternarReloj() {
        val min = receta.pasos.getOrNull(paso)?.minutos ?: return
        if (relojPaso == paso && reloj != null) {
            reloj?.cancel(); reloj = null; relojPaso = -1
            pintarReloj()
            return
        }
        reloj?.cancel()
        relojPaso = paso
        val numero = paso + 1
        reloj = object : CountDownTimer(min * 60_000L, 500) {
            override fun onTick(ms: Long) {
                restante = ms
                if (paso == relojPaso) { pintarReloj(); supportActionBarSubtitulo("Modo cocina") }
                else supportActionBarSubtitulo("⏳ Paso $numero: ${Alarma.formato(ms)}")
            }
            override fun onFinish() {
                reloj = null
                restante = 0
                supportActionBarSubtitulo("Modo cocina")
                if (paso == relojPaso) pintarReloj()
                Alarma.avisar(this@CocinaActivity, receta.nombre, numero)
            }
        }.start()
        pintarReloj()
    }

    private fun supportActionBarSubtitulo(t: String) {
        findViewById<MaterialToolbar>(R.id.barraCocina).subtitle = t
    }
}
