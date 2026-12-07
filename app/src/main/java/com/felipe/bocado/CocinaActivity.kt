package com.felipe.bocado

import android.os.Bundle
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
    private val reloj = android.os.Handler(android.os.Looper.getMainLooper())
    private val tic = object : Runnable { override fun run() { pintarReloj(); reloj.postDelayed(this, 500) } }
    private lateinit var tExtra: TextView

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
        Temporizadores.cargar(this)
        paso = savedInstanceState?.getInt("paso") ?: 0
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val barra = findViewById<MaterialToolbar>(R.id.barraCocina)
        barra.title = receta.nombre
        barra.subtitle = "Modo cocina"
        barra.setNavigationOnClickListener { finish() }

        tNumero = findViewById(R.id.cNumero)
        tTexto = findViewById(R.id.cTexto)
        tEmoji = findViewById(R.id.cEmoji)
        tExtra = findViewById(R.id.cExtra)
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

    override fun onResume() {
        super.onResume()
        reloj.post(tic)
    }

    override fun onPause() {
        reloj.removeCallbacks(tic)
        super.onPause()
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
            mostrarExtra(if (receta.tip.isNotBlank()) "💡 Para la próxima: ${receta.tip}" else "")
        } else {
            val p = receta.pasos[paso]
            tEmoji.visibility = if (paso == 0) View.VISIBLE else View.GONE
            tEmoji.text = receta.emoji
            tNumero.text = "Paso ${paso + 1} de $total"
            tTexto.text = p.texto
            bSiguiente.text = if (paso == total - 1) "Terminé" else "Siguiente"
            mostrarExtra(when {
                paso == total - 1 && receta.listo.isNotBlank() -> "✅ Está listo cuando: ${receta.listo}"
                paso == 0 && receta.tip.isNotBlank() -> "💡 ${receta.tip}"
                else -> ""
            })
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

    private fun mostrarExtra(t: String) {
        tExtra.text = t
        tExtra.visibility = if (t.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun pintarReloj() {
        // Subtítulo: otros temporizadores de esta receta que siguen corriendo
        val otro = Temporizadores.lista().firstOrNull { it.recetaId == receta.id && it.paso != paso }
        findViewById<MaterialToolbar>(R.id.barraCocina).subtitle = otro?.let {
            "⏳ Paso ${it.paso + 1}: ${Alarma.formato((it.fin - System.currentTimeMillis()).coerceAtLeast(0))}"
        } ?: "Modo cocina"
        val min = receta.pasos.getOrNull(paso)?.minutos ?: return
        val k = Temporizadores.clave(receta.id, paso)
        val r = Temporizadores.restante(k)
        bReloj.text = when {
            r != null -> "⏳ ${Alarma.formato(r)} · detener"
            Temporizadores.termino(k) -> "✅ ¡Tiempo! · otra vez"
            else -> "Iniciar ${Alarma.formato(min * 60_000L)}"
        }
    }

    private fun alternarReloj() {
        val min = receta.pasos.getOrNull(paso)?.minutos ?: return
        val k = Temporizadores.clave(receta.id, paso)
        if (Temporizadores.restante(k) != null) Temporizadores.detener(this, k)
        else Temporizadores.iniciar(this, receta, paso, min)
        pintarReloj()
    }
}
