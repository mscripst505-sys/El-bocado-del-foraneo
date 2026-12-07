package com.felipe.bocado

import android.os.Bundle
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton

/** Una receta: ingredientes con porciones ajustables y pasos con temporizador */
class RecetaActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "id"
    }

    private lateinit var receta: Receta
    private lateinit var recetario: Recetario
    private lateinit var despensa: Despensa
    private var porciones = 1
    private val botonesReloj = mutableMapOf<Int, MaterialButton>()
    private val reloj = android.os.Handler(android.os.Looper.getMainLooper())
    private val tic = object : Runnable { override fun run() { pintarRelojes(); reloj.postDelayed(this, 500) } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_receta)
        recetario = Recetario.de(this)
        despensa = Despensa(this)
        Temporizadores.cargar(this)
        receta = recetario.receta(intent.getStringExtra(EXTRA_ID) ?: "") ?: run { finish(); return }
        porciones = receta.porciones

        // Mientras cocinas, la pantalla no se apaga
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val barra = findViewById<MaterialToolbar>(R.id.barraReceta)
        barra.title = Recetario.CATEGORIAS[receta.categoria]
        barra.setNavigationOnClickListener { finish() }
        barra.inflateMenu(R.menu.receta)
        val estrella = barra.menu.findItem(R.id.m_favorito)
        barra.menu.findItem(R.id.m_compartir).icon?.setTint(ContextCompat.getColor(this, android.R.color.white))
        fun pintarEstrella() {
            val fav = receta.id in despensa.favoritos
            estrella.setIcon(if (fav) R.drawable.ic_favorito else R.drawable.ic_favorito_borde)
            estrella.icon?.setTint(ContextCompat.getColor(this, android.R.color.white))
            estrella.title = if (fav) "Quitar de favoritos" else "Agregar a favoritos"
        }
        pintarEstrella()
        barra.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.m_compartir) { compartir(); return@setOnMenuItemClickListener true }
            val fav = receta.id in despensa.favoritos
            despensa.favoritos = if (fav) despensa.favoritos - receta.id else despensa.favoritos + receta.id
            pintarEstrella()
            Toast.makeText(this, if (fav) "Quitada de favoritos" else "Guardada en favoritos ⭐", Toast.LENGTH_SHORT).show()
            true
        }

        findViewById<TextView>(R.id.rEmoji).apply {
            text = receta.emoji
            scaleX = 0.4f; scaleY = 0.4f; alpha = 0f
            animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(380)
                .setInterpolator(android.view.animation.OvershootInterpolator(2.2f)).start()
        }
        findViewById<TextView>(R.id.rNombre).text = receta.nombre
        pintarConsejos()
        findViewById<MaterialButton>(R.id.rModoCocina).setOnClickListener {
            startActivity(android.content.Intent(this, CocinaActivity::class.java)
                .putExtra(CocinaActivity.EXTRA_ID, receta.id))
        }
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

    override fun onResume() {
        super.onResume()
        reloj.post(tic)
    }

    override fun onPause() {
        reloj.removeCallbacks(tic)
        super.onPause()
    }

    private fun pintarConsejos() {
        fun negrita(titulo: String, texto: String) = android.text.SpannableStringBuilder().apply {
            append(titulo, android.text.style.StyleSpan(android.graphics.Typeface.BOLD), 0)
            append("\n").append(texto)
        }
        val listo = findViewById<TextView>(R.id.rListo)
        val tip = findViewById<TextView>(R.id.rTip)
        listo.text = negrita("✅ Está listo cuando…", receta.listo)
        tip.text = negrita("💡 Tip", receta.tip)
        listo.visibility = if (receta.listo.isBlank()) View.GONE else View.VISIBLE
        tip.visibility = if (receta.tip.isBlank()) View.GONE else View.VISIBLE
        findViewById<View>(R.id.rConsejos).visibility =
            if (receta.listo.isBlank() && receta.tip.isBlank()) View.GONE else View.VISIBLE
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
                botonesReloj[i] = boton
                boton.setOnClickListener { alternarReloj(i, min) }
            }
            cont.addView(v)
        }
    }

    private fun formato(ms: Long) = Alarma.formato(ms)

    /** Manda la receta como texto (WhatsApp, notas, etc.) con las porciones que elegiste */
    private fun compartir() {
        val t = buildString {
            append("${receta.emoji} ${receta.nombre}\n")
            append("⏱ ${receta.minutos} min · $porciones porci${if (porciones == 1) "ón" else "ones"}\n\n")
            append("Ingredientes:\n")
            receta.ingredientes.forEach { l ->
                val ing = recetario.ingrediente(l.id) ?: return@forEach
                append("• ${ing.nombre}: ${Cantidades.texto(l.cant, l.unidad, factor())}${if (l.opcional) " (opcional)" else ""}\n")
            }
            append("\nPreparación:\n")
            receta.pasos.forEachIndexed { i, p -> append("${i + 1}. ${p.texto}\n") }
            append("\nDe la app El bocado del foráneo 🍳")
        }
        try {
            startActivity(android.content.Intent.createChooser(
                android.content.Intent(android.content.Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(android.content.Intent.EXTRA_TEXT, t), "Compartir receta"))
        } catch (e: Exception) {
            Toast.makeText(this, "No pude compartir la receta.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun pintarRelojes() {
        botonesReloj.forEach { (i, boton) ->
            val min = receta.pasos[i].minutos ?: return@forEach
            val k = Temporizadores.clave(receta.id, i)
            val r = Temporizadores.restante(k)
            boton.text = when {
                r != null -> "⏳ ${formato(r)}  ·  toca para detener"
                Temporizadores.termino(k) -> "✅ ¡Listo! (paso ${i + 1}) · otra vez"
                else -> "Temporizador: ${formato(min * 60_000L)}"
            }
        }
    }

    private fun alternarReloj(i: Int, minutos: Int) {
        val k = Temporizadores.clave(receta.id, i)
        if (Temporizadores.restante(k) != null) Temporizadores.detener(this, k)
        else Temporizadores.iniciar(this, receta, i, minutos)
        pintarRelojes()
    }
}
