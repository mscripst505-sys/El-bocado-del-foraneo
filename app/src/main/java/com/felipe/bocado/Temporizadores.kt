package com.felipe.bocado

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject

/**
 * Temporizadores de cocina compartidos por toda la app.
 * Los lleva TemporizadorService en segundo plano, así siguen corriendo y suenan
 * aunque cambies de app o Android cierre la pantalla de la receta.
 */
object Temporizadores {
    data class Activo(val clave: String, val recetaId: String, val receta: String, val paso: Int, val fin: Long)

    private val activos = linkedMapOf<String, Activo>()
    private val terminados = mutableSetOf<String>()
    private var cargado = false

    fun clave(recetaId: String, paso: Int) = "$recetaId#$paso"

    @Synchronized fun restante(clave: String): Long? =
        activos[clave]?.let { (it.fin - System.currentTimeMillis()).coerceAtLeast(0) }

    @Synchronized fun termino(clave: String) = clave in terminados

    @Synchronized fun lista(): List<Activo> = activos.values.sortedBy { it.fin }

    @Synchronized fun hayActivos() = activos.isNotEmpty()

    @Synchronized fun cargar(ctx: Context) {
        if (cargado) return
        cargado = true
        try {
            val a = JSONArray(prefs(ctx).getString("lista", "[]"))
            for (i in 0 until a.length()) {
                val o = a.getJSONObject(i)
                val t = Activo(o.getString("c"), o.getString("r"), o.getString("n"), o.getInt("p"), o.getLong("f"))
                activos[t.clave] = t
            }
        } catch (e: Exception) { }
    }

    fun iniciar(ctx: Context, receta: Receta, paso: Int, minutos: Int) {
        synchronized(this) {
            cargar(ctx)
            val k = clave(receta.id, paso)
            terminados.remove(k)
            activos[k] = Activo(k, receta.id, receta.nombre, paso, System.currentTimeMillis() + minutos * 60_000L)
            guardar(ctx)
        }
        avisarServicio(ctx, null)
    }

    fun detener(ctx: Context, clave: String) {
        synchronized(this) {
            activos.remove(clave)
            terminados.remove(clave)
            guardar(ctx)
        }
        avisarServicio(ctx, null)
    }

    /** Los que ya llegaron a cero: se quitan de la lista y se marcan como terminados */
    @Synchronized internal fun sacarVencidos(ctx: Context): List<Activo> {
        val ahora = System.currentTimeMillis()
        val v = activos.values.filter { it.fin <= ahora }
        if (v.isNotEmpty()) {
            v.forEach { activos.remove(it.clave); terminados += it.clave }
            guardar(ctx)
        }
        return v
    }

    private fun prefs(ctx: Context) = ctx.applicationContext.getSharedPreferences("temporizadores", Context.MODE_PRIVATE)

    private fun guardar(ctx: Context) {
        val a = JSONArray()
        activos.values.forEach {
            a.put(JSONObject().put("c", it.clave).put("r", it.recetaId).put("n", it.receta).put("p", it.paso).put("f", it.fin))
        }
        prefs(ctx).edit().putString("lista", a.toString()).apply()
    }

    private fun avisarServicio(ctx: Context, accion: String?) {
        val i = Intent(ctx, TemporizadorService::class.java)
        if (accion != null) i.action = accion
        try {
            if (hayActivos()) ContextCompat.startForegroundService(ctx, i) else ctx.startService(i)
        } catch (e: Exception) { }
    }
}
