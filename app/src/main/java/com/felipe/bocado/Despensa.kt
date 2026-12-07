package com.felipe.bocado

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Lo que guarda la app en el teléfono: tu refri, favoritos, lista de compras y ajustes */
class Despensa(ctx: Context) {
    private val p = ctx.getSharedPreferences("bocado", Context.MODE_PRIVATE)

    var refri: Set<String>
        get() = p.getStringSet("refri", emptySet())!!.toSet()
        set(v) = p.edit().putStringSet("refri", v).apply()

    /** Ingredientes que urge usar antes de que se echen a perder (siempre son parte del refri) */
    var urgentes: Set<String>
        get() = p.getStringSet("urgentes", emptySet())!!.toSet()
        set(v) = p.edit().putStringSet("urgentes", v).apply()

    var favoritos: Set<String>
        get() = p.getStringSet("favoritos", emptySet())!!.toSet()
        set(v) = p.edit().putStringSet("favoritos", v).apply()

    /** ¿Sal, aceite, agua y pimienta cuentan como que siempre los tienes? */
    var basicosSiempre: Boolean
        get() = p.getBoolean("basicos", true)
        set(v) = p.edit().putBoolean("basicos", v).apply()

    data class Compra(val texto: String, val hecho: Boolean)

    var compras: List<Compra>
        get() = try {
            val a = JSONArray(p.getString("compras", "[]"))
            (0 until a.length()).map { a.getJSONObject(it).let { o -> Compra(o.getString("t"), o.optBoolean("h")) } }
        } catch (e: Exception) { emptyList() }
        set(v) = p.edit().putString("compras",
            JSONArray().apply { v.forEach { put(JSONObject().put("t", it.texto).put("h", it.hecho)) } }.toString()).apply()

    fun agregarCompras(textos: List<String>): Int {
        val actuales = compras
        val nuevos = textos.filter { t -> actuales.none { it.texto.equals(t, ignoreCase = true) && !it.hecho } }
        compras = actuales + nuevos.map { Compra(it, false) }
        return nuevos.size
    }

    fun basicos(r: Recetario): Set<String> = if (basicosSiempre) r.basicos else emptySet()
}
