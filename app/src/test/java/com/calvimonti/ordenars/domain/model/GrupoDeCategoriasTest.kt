package com.calvimonti.ordenars.domain.model

import com.calvimonti.ordenars.data.repository.CATEGORIAS_DE_FABRICA
import com.calvimonti.ordenars.ui.components.Iconos
import com.calvimonti.ordenars.ui.theme.tonoDeCategoria
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GrupoDeCategoriasTest {

    private val deFabrica = CATEGORIAS_DE_FABRICA.map { Categoria(it.nombre, it.icono, it.color, emptyList()) }
    private val propia = Categoria("Plantas", "🌱", "#00D4AA", emptyList())

    private fun nombres(busqueda: String) =
        agruparCategorias(deFabrica + propia, busqueda).flatMap { it.categorias }.map { it.nombre }

    @Test
    fun `cada categoria de fabrica tiene su grupo, su icono y un tono para cada tema`() {
        assertEquals(deFabrica.map { it.nombre }.toSet(), agruparCategorias(deFabrica).flatMap { it.categorias }.map { it.nombre }.toSet())
        assertTrue(agruparCategorias(deFabrica).none { it.titulo == "Creadas por vos" })
        deFabrica.forEach {
            assertNotNull(it.nombre, Iconos.deCategoria(it.icono))
            assertNotNull(it.nombre, tonoDeCategoria(it.color, oscuro = true))
        }
        assertEquals(deFabrica.size, deFabrica.map { Iconos.deCategoria(it.icono) }.toSet().size)
    }

    @Test
    fun `las creadas por el usuario van primero, y se busca sin tildes y tambien por grupo`() {
        assertEquals("Plantas", nombres("").first())
        assertEquals(listOf("Educación"), nombres("educacion"))
        assertEquals(listOf("Transporte", "Auto", "Moto", "Viajes"), nombres("moverse"))
        assertEquals(emptyList<String>(), nombres("zzz"))
    }

    @Test
    fun `sugiere las mas usadas y la elegida`() {
        fun frecuentes(usos: Map<String, Int>, elegida: String?) =
            categoriasFrecuentes(deFabrica, usos, elegida).map { it.nombre }
        assertEquals(listOf("Comida", "Transporte", "Entretenimiento", "Servicios", "Salud"), frecuentes(emptyMap(), null))
        val usos = mapOf("Auto" to 3, "Mascotas" to 9, "Sin categoría" to 50)
        assertEquals(listOf("Mascotas", "Auto", "Comida", "Transporte", "Entretenimiento"), frecuentes(usos, "Auto"))
        assertEquals(listOf("Mascotas", "Auto", "Comida", "Transporte", "Viajes"), frecuentes(usos, "Viajes"))
    }

    @Test
    fun `hasta siete categorias tienen color propio y no se repite ninguno`() {
        deFabrica.windowed(7).forEach { siete ->
            val colores = coloresDelGrafico(siete)
            assertEquals(7, colores.filterNotNull().toSet().size)
            assertEquals(siete.first().color, colores.first())
        }
    }

    @Test
    fun `con mas de siete van seis con color y el resto junto`() {
        deFabrica.windowed(10).forEach { diez ->
            val colores = coloresDelGrafico(diez)
            assertEquals(6, colores.take(6).filterNotNull().toSet().size)
            assertTrue("#9E9E9E" !in colores) // es el de "Otras"
            assertEquals(List(4) { null }, colores.drop(6))
        }
    }
}
