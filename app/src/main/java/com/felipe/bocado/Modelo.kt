package com.felipe.bocado

import android.content.Context
import org.json.JSONObject

data class Ingrediente(val id: String, val nombre: String, val grupo: String, val basico: Boolean = false)

data class Linea(val id: String, val cant: Double?, val unidad: String, val opcional: Boolean)

data class Paso(val texto: String, val minutos: Int?)

data class Receta(
    val id: String,
    val nombre: String,
    val categoria: String,
    val minutos: Int,
    val porciones: Int,
    val equipo: List<String>,
    val dificultad: String,
    val descripcion: String,
    val ingredientes: List<Linea>,
    val pasos: List<Paso>,
    val emoji: String = "🍽️",
    val listo: String = "",
    val tip: String = ""
)

class Recetario(val ingredientes: List<Ingrediente>, val recetas: List<Receta>) {
    private val porId = ingredientes.associateBy { it.id }
    fun ingrediente(id: String) = porId[id]
    fun receta(id: String) = recetas.firstOrNull { it.id == id }
    val basicos: Set<String> = ingredientes.filter { it.basico }.map { it.id }.toSet()

    companion object {
        val CATEGORIAS = linkedMapOf(
            "desayuno" to "Desayunos",
            "comida" to "Comidas y guisados",
            "cena" to "Cenas y antojitos",
            "postre" to "Postres y bebidas"
        )

        @Volatile private var cache: Recetario? = null

        /** El recetario va dentro de la app (assets/recetario.json): funciona sin internet */
        fun de(ctx: Context): Recetario = cache ?: synchronized(this) {
            cache ?: deJson(ctx.assets.open("recetario.json").bufferedReader().use { it.readText() }).also { cache = it }
        }

        fun deJson(texto: String): Recetario {
            val o = JSONObject(texto)
            val ings = o.getJSONArray("ingredientes").let { a ->
                (0 until a.length()).map { i ->
                    val x = a.getJSONObject(i)
                    Ingrediente(x.getString("id"), x.getString("nombre"), x.getString("grupo"), x.optBoolean("basico", false))
                }
            }
            val recs = o.getJSONArray("recetas").let { a ->
                (0 until a.length()).map { i ->
                    val x = a.getJSONObject(i)
                    val li = x.getJSONArray("ingredientes")
                    val pa = x.getJSONArray("pasos")
                    val eq = x.getJSONArray("equipo")
                    Receta(
                        id = x.getString("id"),
                        nombre = x.getString("nombre"),
                        categoria = x.getString("categoria"),
                        minutos = x.getInt("minutos"),
                        porciones = x.getInt("porciones"),
                        equipo = (0 until eq.length()).map { eq.getString(it) },
                        dificultad = x.optString("dificultad", "Fácil"),
                        descripcion = x.optString("descripcion", ""),
                        ingredientes = (0 until li.length()).map { j ->
                            val l = li.getJSONObject(j)
                            Linea(
                                l.getString("id"),
                                if (l.has("cant")) l.getDouble("cant") else null,
                                l.optString("unidad", ""),
                                l.optBoolean("opcional", false)
                            )
                        },
                        pasos = (0 until pa.length()).map { j ->
                            val p = pa.getJSONObject(j)
                            Paso(p.getString("t"), if (p.has("min")) p.getInt("min") else null)
                        },
                        emoji = x.optString("emoji", "🍽️").ifBlank { "🍽️" },
                        listo = x.optString("listo", ""),
                        tip = x.optString("tip", "")
                    )
                }
            }
            return Recetario(ings, recs)
        }
    }
}
