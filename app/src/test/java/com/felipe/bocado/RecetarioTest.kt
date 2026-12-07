package com.felipe.bocado

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class RecetarioTest {

    private val recetario = Recetario.deJson(File("src/main/assets/recetario.json").readText())

    @Test fun cargaTodo() {
        assertTrue(recetario.recetas.size >= 80)
        assertTrue(recetario.recetas.all { it.emoji.isNotBlank() })
        assertTrue(recetario.recetas.all { it.tip.isNotBlank() && it.listo.isNotBlank() })
        assertTrue(recetario.ingredientes.size >= 50)
    }

    @Test fun todosLosIngredientesExisten() {
        recetario.recetas.forEach { r ->
            r.ingredientes.forEach { assertTrue("${r.id}: ${it.id}", recetario.ingrediente(it.id) != null) }
        }
    }

    @Test fun idsUnicosYCategoriasValidas() {
        assertEquals(recetario.recetas.size, recetario.recetas.map { it.id }.toSet().size)
        recetario.recetas.forEach { assertTrue(it.id, it.categoria in Recetario.CATEGORIAS.keys) }
    }

    @Test fun soloEstufaYLicuadora() {
        recetario.recetas.forEach { r -> r.equipo.forEach { assertTrue(r.id, it == "estufa" || it == "licuadora") } }
    }

    @Test fun cadaRecetaTienePasos() {
        recetario.recetas.forEach { assertTrue(it.id, it.pasos.isNotEmpty() && it.ingredientes.isNotEmpty()) }
    }
}
