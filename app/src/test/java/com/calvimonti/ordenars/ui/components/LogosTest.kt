package com.calvimonti.ordenars.ui.components

import com.calvimonti.ordenars.data.repository.CategoriaRepository
import com.calvimonti.ordenars.fakes.FakeCategoriaDao
import com.calvimonti.ordenars.service.OrdenARSNotificationListener.Companion.BILLETERAS_CONOCIDAS
import com.calvimonti.ordenars.ui.theme.tonoDeCategoria
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class LogosTest {

    @Test
    fun `cada billetera tiene su propio logo`() {
        val logos = BILLETERAS_CONOCIDAS.values.mapNotNull(::logoDeBilletera)
        assertEquals(BILLETERAS_CONOCIDAS.size, logos.toSet().size)
        assertNull(logoDeBilletera("Wilobank"))
    }

    @Test
    fun `cada categoria de fabrica tiene un icono y un tono para cada tema`() = runTest {
        val categorias = CategoriaRepository(FakeCategoriaDao())
        categorias.sembrarPorDefectoSiVacio()
        categorias.obtenerTodas().first().forEach {
            assertNotNull(it.nombre, Iconos.deCategoria(it.icono))
            assertNotNull(it.nombre, tonoDeCategoria(it.color, oscuro = true))
            assertNotNull(it.nombre, tonoDeCategoria(it.color, oscuro = false))
        }
        assertNull(Iconos.deCategoria("🐶"))
    }

    @Test
    fun `el texto del presupuesto avisa desde el 80 por ciento`() {
        assertEquals("79% del presupuesto", textoDePresupuesto(0.79f))
        assertEquals("80% del presupuesto, cerca del límite", textoDePresupuesto(0.8f))
        assertEquals("100% del presupuesto, cerca del límite", textoDePresupuesto(1f))
        assertEquals("120% del presupuesto, superado", textoDePresupuesto(1.2f))
    }

    @Test
    fun `un logo cuadrado llena el circulo y uno alargado entra completo`() {
        assertEquals(1f, escalaDelLogo(192, 192), 0.001f)
        assertEquals(1f, escalaDelLogo(192, 200), 0.001f)
        // 300 x 400 tiene una diagonal de 500: tiene que medir lo mismo que el círculo.
        assertEquals(192f / 500, escalaDelLogo(300, 400), 0.001f)
    }
}
