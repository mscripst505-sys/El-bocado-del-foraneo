package com.felipe.bocado

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var recetario: Recetario
    private lateinit var despensa: Despensa
    private lateinit var navegacion: BottomNavigationView
    private val avisoVersion by lazy { AvisoActualizacion(this) }

    private lateinit var secRefri: View
    private lateinit var secRecetas: View
    private lateinit var secFavoritos: View
    private lateinit var secCompras: View

    private var filtroRecetas = "todas"
    private var textoBusqueda = ""
    private var busquedaRecetas = ""
    private var recetaDia: Receta? = null
    private var alAzar = false
    private lateinit var cabecera: View

    /** Lo que casi todo foráneo tiene en su cocina */
    private val basicosForaneo = listOf("huevo", "tortilla_maiz", "frijoles", "arroz", "jitomate", "cebolla", "ajo",
        "chile_serrano", "queso_fresco", "leche", "azucar", "consome", "limon", "fideo")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        recetario = Recetario.de(this)
        despensa = Despensa(this)

        val barra = findViewById<MaterialToolbar>(R.id.barra)
        barra.title = getString(R.string.app_name)
        barra.inflateMenu(R.menu.principal)
        barra.overflowIcon?.setTint(ContextCompat.getColor(this, android.R.color.white))
        barra.menu.findItem(R.id.m_basicos).isChecked = despensa.basicosSiempre
        barra.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.m_basicos -> {
                    item.isChecked = !item.isChecked
                    despensa.basicosSiempre = item.isChecked
                    refrescarTodo()
                }
                R.id.m_actualizar -> avisoVersion.revisar(manual = true)
                R.id.m_acerca -> acercaDe()
            }
            true
        }

        secRefri = findViewById(R.id.secRefri)
        secRecetas = findViewById(R.id.secRecetas)
        secFavoritos = findViewById(R.id.secFavoritos)
        secCompras = findViewById(R.id.secCompras)

        navegacion = findViewById(R.id.navegacion)
        navegacion.setOnItemSelectedListener { mostrar(it.itemId); true }

        prepararRefri()
        prepararRecetas()
        prepararFavoritos()
        prepararCompras()

        // Android 13+: permiso para avisar cuando termina un temporizador
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)
        }
    }

    override fun onResume() {
        super.onResume()
        refrescarTodo()
        avisoVersion.alVolver()
        avisoVersion.revisar(manual = false)
    }

    private fun mostrar(id: Int) {
        secRefri.visibility = if (id == R.id.nav_refri) View.VISIBLE else View.GONE
        secRecetas.visibility = if (id == R.id.nav_recetas) View.VISIBLE else View.GONE
        secFavoritos.visibility = if (id == R.id.nav_favoritos) View.VISIBLE else View.GONE
        secCompras.visibility = if (id == R.id.nav_compras) View.VISIBLE else View.GONE
        refrescarTodo()
        listOf(secRefri, secRecetas, secFavoritos, secCompras).firstOrNull { it.visibility == View.VISIBLE }?.let {
            it.alpha = 0f; it.translationY = 24f
            it.animate().alpha(1f).translationY(0f).setDuration(200).start()
        }
        if (id == R.id.nav_recetas) secRecetas.findViewById<ListView>(R.id.lista).scheduleLayoutAnimation()
    }

    private fun refrescarTodo() {
        actualizarResumenRefri()
        llenarRecetas()
        llenarFavoritos()
        llenarCompras()
    }

    // ---------- Mi refri ----------

    private val chipsIngredientes = mutableMapOf<String, Chip>()
    private val gruposVista = mutableMapOf<String, Pair<TextView, ChipGroup>>()

    private fun prepararRefri() {
        val contenedor = secRefri.findViewById<LinearLayout>(R.id.gruposIngredientes)
        val tengo = despensa.refri
        val d = resources.displayMetrics.density
        recetario.ingredientes.filter { !it.basico }.groupBy { it.grupo }.forEach { (grupo, lista) ->
            val titulo = TextView(this).apply {
                text = grupo
                textSize = 16f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setTextColor(obtenerColor(androidx.appcompat.R.attr.colorPrimary))
                setPadding(0, (16 * d).toInt(), 0, (4 * d).toInt())
            }
            val chips = ChipGroup(this)
            lista.sortedBy { it.nombre }.forEach { ing ->
                val c = layoutInflater.inflate(R.layout.chip_ingrediente, chips, false) as Chip
                c.text = ing.nombre
                c.isChecked = ing.id in tengo
                trazoOriginal = trazoOriginal ?: (c.chipStrokeColor to c.chipStrokeWidth)
                c.setOnCheckedChangeListener { _, marcado ->
                    if (marcado) latido(c)
                    despensa.refri = if (marcado) despensa.refri + ing.id else despensa.refri - ing.id
                    if (!marcado && ing.id in despensa.urgentes) despensa.urgentes = despensa.urgentes - ing.id
                    pintarChip(ing)
                    actualizarResumenRefri()
                }
                // Mantener presionado: "urge usarlo" (se va a echar a perder)
                c.setOnLongClickListener {
                    val urge = ing.id in despensa.urgentes
                    despensa.urgentes = if (urge) despensa.urgentes - ing.id else despensa.urgentes + ing.id
                    if (!urge && !c.isChecked) c.isChecked = true
                    pintarChip(ing)
                    latido(c)
                    c.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
                    Toast.makeText(this, if (urge) "${ing.nombre}: ya no urge" else "🕒 ${ing.nombre}: urge usarlo. Sus recetas saldrán primero.",
                        Toast.LENGTH_SHORT).show()
                    actualizarResumenRefri()
                    true
                }
                chips.addView(c)
                chipsIngredientes[ing.id] = c
                pintarChip(ing)
            }
            contenedor.addView(titulo)
            contenedor.addView(chips)
            gruposVista[grupo] = titulo to chips
        }

        secRefri.findViewById<EditText>(R.id.buscarIngrediente).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                textoBusqueda = s?.toString()?.trim()?.lowercase() ?: ""
                filtrarIngredientes()
            }
        })
        secRefri.findViewById<View>(R.id.btnBasicosForaneo).setOnClickListener {
            val nuevos = basicosForaneo.filter { it !in despensa.refri && recetario.ingrediente(it) != null }
            if (nuevos.isEmpty()) {
                Toast.makeText(this, "Ya tienes marcados todos los básicos 👍", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            despensa.refri = despensa.refri + nuevos
            nuevos.forEach { id -> chipsIngredientes[id]?.let { c -> c.isChecked = true; latido(c) } }
            actualizarResumenRefri()
            Toast.makeText(this, "Marqué ${nuevos.size}: " + nuevos.mapNotNull { recetario.ingrediente(it)?.nombre }.joinToString(", ") +
                ". Desmarca lo que no tengas.", Toast.LENGTH_LONG).show()
        }
        secRefri.findViewById<View>(R.id.btnQueCocino).setOnClickListener {
            navegacion.selectedItemId = R.id.nav_recetas
        }
        secRefri.findViewById<View>(R.id.btnVaciarRefri).setOnClickListener {
            if (despensa.refri.isEmpty()) return@setOnClickListener
            MaterialAlertDialogBuilder(this)
                .setTitle("¿Vaciar tu refri?")
                .setMessage("Se desmarcarán todos los ingredientes.")
                .setPositiveButton("Vaciar") { _, _ ->
                    despensa.refri = emptySet()
                    despensa.urgentes = emptySet()
                    chipsIngredientes.values.forEach { it.isChecked = false }
                    despensa.refri = emptySet()
                    actualizarResumenRefri()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
        actualizarResumenRefri()
    }

    private var trazoOriginal: Pair<android.content.res.ColorStateList?, Float>? = null

    /** Los ingredientes que urgen llevan reloj y borde de color */
    private fun pintarChip(ing: Ingrediente) {
        val c = chipsIngredientes[ing.id] ?: return
        val urge = ing.id in despensa.urgentes
        c.text = if (urge) "🕒 ${ing.nombre}" else ing.nombre
        c.contentDescription = if (urge) "${ing.nombre}, urge usarlo" else null
        if (urge) {
            c.chipStrokeColor = android.content.res.ColorStateList.valueOf(obtenerColor(com.google.android.material.R.attr.colorTertiary))
            c.chipStrokeWidth = 2.5f * resources.displayMetrics.density
        } else trazoOriginal?.let { (color, ancho) -> c.chipStrokeColor = color; c.chipStrokeWidth = ancho }
    }

    /** Pequeño rebote al marcar un ingrediente */
    private fun latido(v: View) {
        v.animate().cancel()
        v.scaleX = 0.85f; v.scaleY = 0.85f
        v.animate().scaleX(1f).scaleY(1f).setDuration(260)
            .setInterpolator(android.view.animation.OvershootInterpolator(3f)).start()
    }

    private fun quitarAcentos(s: String) = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{M}"), "")

    private fun filtrarIngredientes() {
        val q = quitarAcentos(textoBusqueda)
        recetario.ingredientes.filter { !it.basico }.forEach { ing ->
            chipsIngredientes[ing.id]?.visibility =
                if (q.isEmpty() || quitarAcentos(ing.nombre.lowercase()).contains(q)) View.VISIBLE else View.GONE
        }
        gruposVista.values.forEach { (titulo, chips) ->
            val alguno = (0 until chips.childCount).any { chips.getChildAt(it).visibility == View.VISIBLE }
            titulo.visibility = if (alguno) View.VISIBLE else View.GONE
            chips.visibility = if (alguno) View.VISIBLE else View.GONE
        }
    }

    private fun actualizarResumenRefri() {
        val n = despensa.refri.size
        val basicos = despensa.basicos(recetario)
        val posibles = Cocina.clasificar(recetario.recetas, despensa.refri, basicos).count { it.faltan.isEmpty() }
        val urgen = despensa.urgentes.mapNotNull { recetario.ingrediente(it)?.nombre }.sorted()
        secRefri.findViewById<TextView>(R.id.resumenRefri).text = when {
            n == 0 -> "Marca lo que tienes en tu refri y en tu alacena."
            else -> "Tienes $n ingrediente${if (n == 1) "" else "s"} · Puedes preparar $posibles receta${if (posibles == 1) "" else "s"}\n" +
                if (urgen.isEmpty()) "¿Algo se va a echar a perder? Mantenlo presionado 🕒"
                else "🕒 Urge usar: " + urgen.joinToString(", ")
        }
    }

    // ---------- Recetas ----------

    private fun prepararRecetas() {
        val filtros = secRecetas.findViewById<ChipGroup>(R.id.filtros)
        val opciones = linkedMapOf("todas" to "Todas", "rapidas" to "⚡ Rápidas") + Recetario.CATEGORIAS
        opciones.forEach { (clave, nombre) ->
            val c = Chip(this, null, com.google.android.material.R.attr.chipStyle).apply {
                text = nombre
                isCheckable = true
                isChecked = clave == filtroRecetas
                setOnCheckedChangeListener { _, si -> if (si) { filtroRecetas = clave; llenarRecetas(animar = true) } }
            }
            filtros.addView(c)
        }
        val lista = secRecetas.findViewById<ListView>(R.id.lista)
        cabecera = layoutInflater.inflate(R.layout.cabecera_recetas, lista, false)
        lista.addHeaderView(cabecera, null, false)
        lista.setOnItemClickListener { parent, _, pos, _ ->
            (parent.getItemAtPosition(pos) as? Fila.Item)?.let { abrirReceta(it.resultado.receta) }
        }
        lista.adapter = adaptadorRecetas

        cabecera.findViewById<View>(R.id.diaVer).setOnClickListener { recetaDia?.let { abrirReceta(it) } }
        cabecera.findViewById<View>(R.id.cardDia).setOnClickListener { recetaDia?.let { abrirReceta(it) } }
        cabecera.findViewById<View>(R.id.diaOtra).setOnClickListener {
            // Al azar, pero de preferencia algo que ya puedas (o casi puedas) preparar
            val res = Cocina.clasificar(recetario.recetas, despensa.refri, despensa.basicos(recetario), despensa.urgentes)
            val posibles = res.filter { it.faltan.isEmpty() }.ifEmpty { res.filter { it.faltan.size <= 1 } }.ifEmpty { res }
            // Si algo urge, sugiere primero recetas que lo usen
            val buenas = posibles.filter { it.usaUrgentes.isNotEmpty() }.ifEmpty { posibles }
            recetaDia = buenas.map { it.receta }.filter { it != recetaDia }.randomOrNull() ?: recetaDia
            alAzar = true
            pintarRecetaDia(animar = true)
        }
        recetaDia = recetaDelDia()
        pintarRecetaDia(animar = false)

        secRecetas.findViewById<EditText>(R.id.buscarReceta).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                busquedaRecetas = quitarAcentos(s?.toString()?.trim()?.lowercase() ?: "")
                cabecera.findViewById<View>(R.id.cardDia).visibility = if (busquedaRecetas.isEmpty()) View.VISIBLE else View.GONE
                llenarRecetas()
            }
        })
    }

    /** Cambia cada día, igual para todos */
    private fun recetaDelDia(): Receta? {
        val dia = System.currentTimeMillis() / 86_400_000L + java.util.TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 86_400_000L
        val n = recetario.recetas.size
        return if (n == 0) null else recetario.recetas[((dia * 37) % n).toInt()]
    }

    private fun pintarRecetaDia(animar: Boolean) {
        val r = recetaDia ?: return
        val faltan = Cocina.faltantes(r, despensa.refri, despensa.basicos(recetario))
        cabecera.findViewById<TextView>(R.id.diaEtiqueta).text = if (alAzar) "🎲 ¿Qué tal esta?" else "⭐ Receta del día"
        cabecera.findViewById<TextView>(R.id.diaEmoji).text = r.emoji
        cabecera.findViewById<TextView>(R.id.diaNombre).text = r.nombre
        cabecera.findViewById<TextView>(R.id.diaDatos).text = "${r.minutos} min · ${r.dificultad} · " +
            when (faltan.size) { 0 -> "¡tienes todo!"; 1 -> "te falta 1 ingrediente"; else -> "te faltan ${faltan.size}" }
        if (animar) {
            val e = cabecera.findViewById<View>(R.id.diaEmoji)
            e.rotation = -40f; e.scaleX = 0.3f; e.scaleY = 0.3f
            e.animate().rotation(0f).scaleX(1f).scaleY(1f).setDuration(420)
                .setInterpolator(android.view.animation.OvershootInterpolator(2f)).start()
        }
    }

    private fun coincide(r: Receta, q: String): Boolean {
        if (q.isEmpty()) return true
        if (quitarAcentos(r.nombre.lowercase()).contains(q)) return true
        return r.ingredientes.any { l -> recetario.ingrediente(l.id)?.let { quitarAcentos(it.nombre.lowercase()).contains(q) } == true }
    }

    private fun llenarRecetas(animar: Boolean = false) {
        val basicos = despensa.basicos(recetario)
        val lista = recetario.recetas.filter { (filtroRecetas == "todas" || it.categoria == filtroRecetas || (filtroRecetas == "rapidas" && it.minutos <= 15)) && coincide(it, busquedaRecetas) }
        val res = Cocina.clasificar(lista, despensa.refri, basicos, despensa.urgentes)
        val filas = mutableListOf<Fila>()
        val puedo = res.filter { it.faltan.isEmpty() }
        val casi = res.filter { it.faltan.size == 1 }
        val resto = res.filter { it.faltan.size > 1 }
        if (puedo.isNotEmpty()) { filas += Fila.Encabezado("✅ Puedes prepararlo (${puedo.size})"); filas += puedo.map { Fila.Item(it) } }
        if (casi.isNotEmpty()) { filas += Fila.Encabezado("🛒 Te falta 1 ingrediente (${casi.size})"); filas += casi.map { Fila.Item(it) } }
        if (resto.isNotEmpty()) { filas += Fila.Encabezado("📖 Más recetas (${resto.size})"); filas += resto.map { Fila.Item(it) } }
        adaptadorRecetas.filas = filas
        adaptadorRecetas.notifyDataSetChanged()
        val vacio = secRecetas.findViewById<TextView>(R.id.vacio)
        vacio.visibility = if (filas.isEmpty()) View.VISIBLE else View.GONE
        vacio.text = if (busquedaRecetas.isNotEmpty()) "No encontré recetas con eso.\n\nPrueba con otra palabra o con un ingrediente." else "No hay recetas aquí."
        if (::cabecera.isInitialized) pintarRecetaDia(animar = false)
        if (animar) secRecetas.findViewById<ListView>(R.id.lista).scheduleLayoutAnimation()
    }

    // ---------- Favoritos ----------

    private fun prepararFavoritos() {
        secFavoritos.findViewById<View>(R.id.filtrosScroll).visibility = View.GONE
        secFavoritos.findViewById<View>(R.id.buscarRecetaCaja).visibility = View.GONE
        val lista = secFavoritos.findViewById<ListView>(R.id.lista)
        lista.adapter = adaptadorFavoritos
        lista.setOnItemClickListener { _, _, pos, _ ->
            (adaptadorFavoritos.filas.getOrNull(pos) as? Fila.Item)?.let { abrirReceta(it.resultado.receta) }
        }
    }

    private fun llenarFavoritos() {
        val favs = despensa.favoritos
        val basicos = despensa.basicos(recetario)
        val res = Cocina.clasificar(recetario.recetas.filter { it.id in favs }, despensa.refri, basicos, despensa.urgentes)
        adaptadorFavoritos.filas = res.map { Fila.Item(it) }
        adaptadorFavoritos.notifyDataSetChanged()
        val vacio = secFavoritos.findViewById<TextView>(R.id.vacio)
        vacio.text = "Aún no tienes favoritos.\n\nEn cualquier receta, toca la estrella ☆ de arriba para guardarla aquí."
        vacio.visibility = if (res.isEmpty()) View.VISIBLE else View.GONE
    }

    // ---------- Lista de compras ----------

    private fun prepararCompras() {
        val campo = secCompras.findViewById<EditText>(R.id.nuevaCompra)
        fun agregar() {
            val t = campo.text?.toString()?.trim().orEmpty()
            if (t.isEmpty()) return
            despensa.agregarCompras(listOf(t))
            campo.setText("")
            llenarCompras()
        }
        secCompras.findViewById<View>(R.id.btnAgregarCompra).setOnClickListener { agregar() }
        campo.setOnEditorActionListener { _, _, _ -> agregar(); true }
        secCompras.findViewById<ListView>(R.id.listaCompras).adapter = adaptadorCompras
        secCompras.findViewById<View>(R.id.btnBorrarComprados).setOnClickListener {
            // Lo que ya compraste se quita de la lista y, si es un ingrediente conocido, se marca en tu refri
            val comprados = despensa.compras.filter { it.hecho }
            val ids = comprados.mapNotNull { Cocina.ingredienteDeCompra(it.texto, recetario.ingredientes) }.toSet()
            val nuevos = ids - despensa.refri
            despensa.compras = despensa.compras.filter { !it.hecho }
            if (nuevos.isNotEmpty()) {
                despensa.refri = despensa.refri + nuevos
                nuevos.forEach { chipsIngredientes[it]?.isChecked = true }
                Toast.makeText(this, "Agregué a tu refri: " + nuevos.mapNotNull { recetario.ingrediente(it)?.nombre }.joinToString(", "),
                    Toast.LENGTH_LONG).show()
            }
            refrescarTodo()
        }
    }

    private fun llenarCompras() {
        val compras = despensa.compras
        adaptadorCompras.notifyDataSetChanged()
        secCompras.findViewById<View>(R.id.vacioCompras).visibility = if (compras.isEmpty()) View.VISIBLE else View.GONE
        secCompras.findViewById<View>(R.id.btnBorrarComprados).visibility =
            if (compras.any { it.hecho }) View.VISIBLE else View.GONE
    }

    private val adaptadorCompras = object : BaseAdapter() {
        override fun getCount() = despensa.compras.size
        override fun getItem(p: Int) = despensa.compras[p]
        override fun getItemId(p: Int) = p.toLong()
        override fun getView(p: Int, convertView: View?, parent: ViewGroup): View {
            val v = convertView ?: layoutInflater.inflate(R.layout.item_compra, parent, false)
            val compra = despensa.compras.getOrNull(p) ?: return v
            val check = v.findViewById<MaterialCheckBox>(R.id.compraHecha)
            check.setOnCheckedChangeListener(null)
            check.text = compra.texto
            check.isChecked = compra.hecho
            check.paintFlags = if (compra.hecho) check.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
            else check.paintFlags and android.graphics.Paint.STRIKE_THRU_TEXT_FLAG.inv()
            check.setOnCheckedChangeListener { _, si ->
                despensa.compras = despensa.compras.mapIndexed { i, c -> if (i == p) c.copy(hecho = si) else c }
                llenarCompras()
            }
            v.findViewById<ImageButton>(R.id.compraBorrar).setOnClickListener {
                despensa.compras = despensa.compras.filterIndexed { i, _ -> i != p }
                llenarCompras()
            }
            return v
        }
    }

    // ---------- Lista de recetas (compartida) ----------

    sealed class Fila {
        data class Encabezado(val texto: String) : Fila()
        data class Item(val resultado: Cocina.Resultado) : Fila()
    }

    private inner class AdaptadorRecetas : BaseAdapter() {
        var filas: List<Fila> = emptyList()
        override fun getCount() = filas.size
        override fun getItem(p: Int) = filas[p]
        override fun getItemId(p: Int) = p.toLong()
        override fun getViewTypeCount() = 2
        override fun getItemViewType(p: Int) = if (filas[p] is Fila.Encabezado) 0 else 1
        override fun isEnabled(p: Int) = filas[p] is Fila.Item
        override fun getView(p: Int, convertView: View?, parent: ViewGroup): View {
            return when (val f = filas[p]) {
                is Fila.Encabezado -> {
                    val v = (convertView ?: layoutInflater.inflate(R.layout.item_encabezado, parent, false)) as TextView
                    v.text = f.texto
                    v
                }
                is Fila.Item -> {
                    val v = convertView ?: layoutInflater.inflate(R.layout.item_receta, parent, false)
                    val r = f.resultado.receta
                    v.findViewById<TextView>(R.id.recetaEmoji).text = r.emoji
                    v.findViewById<TextView>(R.id.recetaNombre).text = r.nombre
                    v.findViewById<TextView>(R.id.recetaDatos).text =
                        "${Recetario.CATEGORIAS[r.categoria]} · ${r.minutos} min · ${r.dificultad}"
                    val estado = v.findViewById<TextView>(R.id.recetaEstado)
                    val faltan = f.resultado.faltan.mapNotNull { recetario.ingrediente(it)?.nombre }
                    if (faltan.isEmpty()) {
                        estado.text = "✓ Tienes todo"
                        estado.setTextColor(ContextCompat.getColor(this@MainActivity, R.color.tengo))
                    } else {
                        estado.text = "Te falta: " + faltan.take(4).joinToString(", ") +
                            if (faltan.size > 4) " y ${faltan.size - 4} más" else ""
                        estado.setTextColor(ContextCompat.getColor(this@MainActivity, R.color.falta))
                    }
                    val urge = f.resultado.usaUrgentes.mapNotNull { recetario.ingrediente(it)?.nombre }
                    if (urge.isNotEmpty()) {
                        val extra = "\n🕒 Usa: " + urge.joinToString(", ")
                        val sp = android.text.SpannableString(estado.text.toString() + extra)
                        sp.setSpan(android.text.style.ForegroundColorSpan(obtenerColor(com.google.android.material.R.attr.colorTertiary)),
                            sp.length - extra.length, sp.length, 0)
                        estado.text = sp
                    }
                    v
                }
            }
        }
    }

    private val adaptadorRecetas = AdaptadorRecetas()
    private val adaptadorFavoritos = AdaptadorRecetas()

    private fun abrirReceta(r: Receta) {
        startActivity(Intent(this, RecetaActivity::class.java).putExtra(RecetaActivity.EXTRA_ID, r.id))
    }

    private fun acercaDe() {
        val version = try { packageManager.getPackageInfo(packageName, 0).versionName } catch (e: Exception) { "" }
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.app_name))
            .setMessage(
                "Versión $version\n\n" +
                    "Recetas caseras mexicanas según lo que tienes en tu refri, pensadas para estudiantes foráneos.\n\n" +
                    "Creada por Felipe, con ayuda de inteligencia artificial (Claude) para programarla.\n\n" +
                    "Gratis, sin anuncios y sin recopilar datos. Las recetas vienen dentro de la app y funcionan sin internet."
            )
            .setPositiveButton("Cerrar", null)
            .setNeutralButton("Código fuente") { _, _ ->
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://github.com/mscripst505-sys/El-bocado-del-foraneo")))
                } catch (e: Exception) {
                    Toast.makeText(this, "No pude abrir el navegador.", Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }

    private fun obtenerColor(attr: Int): Int {
        val tv = android.util.TypedValue()
        theme.resolveAttribute(attr, tv, true)
        return tv.data
    }
}
