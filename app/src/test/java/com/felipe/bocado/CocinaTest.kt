package com.felipe.bocado

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CocinaTest {

    private val receta = Receta(
        "prueba", "Prueba", "desayuno", 10, 1, listOf("estufa"), "Fácil", "",
        listOf(
            Linea("huevo", 2.0, "pieza", false),
            Linea("jitomate", 0.5, "pieza", false),
            Linea("sal", null, "al gusto", false),
            Linea("tortilla_maiz", 3.0, "pieza", true)
        ),
        listOf(Paso("Cocinar", 3))
    )

    @Test fun conTodoNoFaltaNada() {
        assertTrue(Cocina.faltantes(receta, setOf("huevo", "jitomate"), setOf("sal")).isEmpty())
    }

    @Test fun opcionalesYBasicosNoCuentan() {
        assertEquals(listOf("jitomate"), Cocina.faltantes(receta, setOf("huevo"), setOf("sal")))
    }

    @Test fun sinBasicosLaSalFalta() {
        assertEquals(listOf("sal"), Cocina.faltantes(receta, setOf("huevo", "jitomate"), emptySet()))
    }

    @Test fun ordenPrimeroLasPosibles() {
        val otra = receta.copy(id = "otra", ingredientes = listOf(Linea("pollo", 1.0, "pieza", false)))
        val r = Cocina.clasificar(listOf(otra, receta), setOf("huevo", "jitomate"), setOf("sal"))
        assertEquals("prueba", r[0].receta.id)
    }

    @Test fun cantidadesBonitas() {
        assertEquals("½ pieza", Cantidades.texto(0.5, "pieza", 1.0))
        assertEquals("1 ½ piezas", Cantidades.texto(0.5, "pieza", 3.0))
        assertEquals("2 tazas", Cantidades.texto(1.0, "taza", 2.0))
        assertEquals("1 cucharada", Cantidades.texto(1.0, "cda", 1.0))
        assertEquals("2 cucharaditas", Cantidades.texto(1.0, "cdita", 2.0))
        assertEquals("al gusto", Cantidades.texto(null, "al gusto", 2.0))
        assertEquals("100 g", Cantidades.texto(50.0, "g", 2.0))
        assertEquals("⅓ taza", Cantidades.texto(0.33, "taza", 1.0))
    }

    @Test
    fun reconoceComprasComoIngredientes() {
        val ings = listOf(
            Ingrediente("jitomate", "Jitomate", "Verduras"),
            Ingrediente("chile_serrano", "Chile serrano", "Verduras"),
            Ingrediente("harina_maiz", "Harina de maíz (Maseca)", "Despensa"),
            Ingrediente("harina", "Harina", "Despensa"),
            Ingrediente("limon", "Limón", "Verduras")
        )
        assertEquals("jitomate", Cocina.ingredienteDeCompra("Jitomate (2 piezas)", ings))
        assertEquals("jitomate", Cocina.ingredienteDeCompra("jitomates", ings))
        assertEquals("chile_serrano", Cocina.ingredienteDeCompra("Chile serrano (3 piezas)", ings))
        assertEquals("harina_maiz", Cocina.ingredienteDeCompra("Harina de maíz (1 taza)", ings))
        assertEquals("harina", Cocina.ingredienteDeCompra("harina", ings))
        assertEquals("limon", Cocina.ingredienteDeCompra("limones", ings))
        assertEquals(null, Cocina.ingredienteDeCompra("Papel de baño", ings))
    }

    @Test
    fun primeroLasQueUsanLoQueUrge() {
        fun rec(id: String, ing: String) = Receta(id, id, "comida", 10, 1, listOf("estufa"), "Fácil", "",
            listOf(Linea(ing, 1.0, "pieza", false)), listOf(Paso("x", null)))
        val recetas = listOf(rec("a", "huevo"), rec("b", "jitomate"))
        val res = Cocina.clasificar(recetas, setOf("huevo", "jitomate"), emptySet(), setOf("jitomate"))
        assertEquals("b", res[0].receta.id)
        assertEquals(listOf("jitomate"), res[0].usaUrgentes)
        assertEquals("a", Cocina.clasificar(recetas, setOf("huevo", "jitomate"), emptySet())[0].receta.id)
    }
}
