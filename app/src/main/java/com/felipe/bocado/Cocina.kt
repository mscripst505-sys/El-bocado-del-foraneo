package com.felipe.bocado

/** Qué recetas puedes hacer con lo que tienes */
object Cocina {
    private fun normal(s: String) = java.text.Normalizer.normalize(s.lowercase().trim(), java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{M}"), "")

    /** "Jitomate (2 piezas)" o "jitomates" → id del ingrediente, si lo reconoce */
    fun ingredienteDeCompra(texto: String, ingredientes: List<Ingrediente>): String? {
        val t = normal(texto.substringBefore("("))
        if (t.isEmpty()) return null
        return ingredientes.filter { !it.basico }
            .map { it to normal(it.nombre.substringBefore("(")) }
            .filter { (_, n) -> t == n || t == n + "s" || t == n + "es" || t.startsWith("$n ") }
            .maxByOrNull { it.second.length }?.first?.id
    }


    /** Ingredientes obligatorios que te faltan (los opcionales y los básicos no cuentan) */
    fun faltantes(r: Receta, tengo: Set<String>, basicos: Set<String>): List<String> =
        r.ingredientes.filter { !it.opcional && it.id !in tengo && it.id !in basicos }.map { it.id }.distinct()

    data class Resultado(val receta: Receta, val faltan: List<String>, val usaUrgentes: List<String> = emptyList())

    /**
     * Ordena: primero las que puedes hacer, luego las que casi, luego el resto.
     * Dentro de cada grupo van primero las que usan ingredientes que urge gastar.
     */
    fun clasificar(recetas: List<Receta>, tengo: Set<String>, basicos: Set<String>, urgentes: Set<String> = emptySet()): List<Resultado> =
        recetas.map { r ->
            Resultado(r, faltantes(r, tengo, basicos), r.ingredientes.map { it.id }.filter { it in urgentes }.distinct())
        }.sortedWith(compareBy<Resultado> { it.faltan.size }.thenByDescending { it.usaUrgentes.size }
            .thenBy { it.receta.minutos }.thenBy { it.receta.nombre })
}

/** Cantidades bonitas: 0.5 → "½", 1.5 tazas → "1 ½ tazas" */
object Cantidades {

    private val plurales = mapOf(
        "pieza" to "piezas", "taza" to "tazas", "diente" to "dientes", "rebanada" to "rebanadas",
        "cda" to "cdas", "cdita" to "cditas", "lata" to "latas", "ramita" to "ramitas", "hoja" to "hojas",
        "raja" to "rajas", "paquete" to "paquetes", "tablilla" to "tablillas"
    )
    private val nombresUnidad = mapOf("cda" to "cucharada", "cdas" to "cucharadas", "cdita" to "cucharadita", "cditas" to "cucharaditas")

    fun fraccion(x: Double): String {
        val entero = x.toInt()
        val resto = x - entero
        val f = when {
            resto < 0.07 -> ""
            resto < 0.29 -> "¼"
            resto < 0.42 -> "⅓"
            resto < 0.58 -> "½"
            resto < 0.71 -> "⅔"
            resto < 0.93 -> "¾"
            else -> return (entero + 1).toString()
        }
        return when {
            entero == 0 && f.isEmpty() -> "una pizca"
            entero == 0 -> f
            f.isEmpty() -> entero.toString()
            else -> "$entero $f"
        }
    }

    /** cant null = "al gusto" (la unidad trae el texto) */
    fun texto(cant: Double?, unidad: String, factor: Double): String {
        if (cant == null) return unidad.ifBlank { "al gusto" }
        val x = cant * factor
        // gramos y mililitros: número redondo
        if (unidad == "g" || unidad == "ml") return "${(Math.round(x / 5.0) * 5).coerceAtLeast(5)} $unidad"
        val num = fraccion(x)
        val plural = x > 1.07
        val u = if (plural) plurales[unidad] ?: unidad else unidad
        val legible = nombresUnidad[u] ?: u
        return if (legible.isBlank()) num else "$num $legible"
    }
}
