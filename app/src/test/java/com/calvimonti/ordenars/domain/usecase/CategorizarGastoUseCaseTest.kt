package com.calvimonti.ordenars.domain.usecase

import com.calvimonti.ordenars.data.repository.CategoriaRecordadaRepository
import com.calvimonti.ordenars.data.repository.CategoriaRepository
import com.calvimonti.ordenars.domain.model.Categoria
import com.calvimonti.ordenars.fakes.FakeCategoriaDao
import com.calvimonti.ordenars.fakes.FakeCategoriaRecordadaDao
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/** Corre contra las categorías que la app siembra por defecto. */
class CategorizarGastoUseCaseTest {

    private val repositorio = CategoriaRepository(FakeCategoriaDao())
    private val categorizar = CategorizarGastoUseCase(repositorio, CategoriaRecordadaRepository(FakeCategoriaRecordadaDao()))

    @Before
    fun sembrar() = runTest { repositorio.sembrarPorDefectoSiVacio() }

    @Test
    fun `cada palabra clave por defecto lleva a su categoria`() = runTest {
        mapOf(
            "Rappi" to "Delivery",
            "PEDIDOSYA*HELADERIA VEN" to "Delivery",
            "Heladeria del Centro" to "Comida",
            "Carga SUBE" to "Transporte",
            "YPF Av. Libertador" to "Auto",
            "VETERINARIA SAN ROQUE" to "Mascotas",
            "CERVECERIA EL PATIO" to "Bares",
            "BAR EL FEDERAL" to "Bares",
            "NETFLIX.COM" to "Entretenimiento",
            "Spotify" to "Entretenimiento",
            "Edenor" to "Servicios",
            "Farmacia del Pueblo" to "Salud",
            "Swiss Medical" to "Salud",
        ).forEach { (descripcion, esperada) ->
            assertEquals(descripcion, esperada, categorizar(descripcion))
        }
    }

    @Test
    fun `no distingue mayusculas`() = runTest {
        assertEquals("Delivery", categorizar("RAPPI*RESTO"))
        assertEquals("Transporte", categorizar("uber trip"))
    }

    @Test
    fun `sin coincidencias cae en Sin categoria`() = runTest {
        assertEquals("Sin categoría", categorizar("Lavadero Don José"))
        assertEquals("Sin categoría", categorizar(""))
    }

    @Test
    fun `palabra clave corta solo matchea como palabra completa`() = runTest {
        // "Dia" (el súper) como substring metía todo esto en Comida.
        assertEquals("Sin categoría", categorizar("Radio Taxi"))
        assertEquals("Sin categoría", categorizar("Estudio Claudia"))
        assertEquals("Sin categoría", categorizar("Diario Clarín"))
        // Como palabra suelta sigue andando, incluso pegada a puntuación.
        assertEquals("Supermercados", categorizar("DIA %"))
        assertEquals("Supermercados", categorizar("Supermercado-Dia"))
        assertEquals("Auto", categorizar("YPF"))
    }

    @Test
    fun `gana la palabra clave que aparece primero`() = runTest {
        // "Uber" es Transporte; "Uber Eats" no está entre las de Delivery.
        assertEquals("Transporte", categorizar("Uber Eats"))
        // "Rappi" (Delivery) aparece antes que "Personal" (Servicios).
        assertEquals("Delivery", categorizar("Rappi Personal"))
    }

    @Test
    fun `usa las categorias y palabras clave editadas por el usuario`() = runTest {
        repositorio.crear(Categoria("Plantas", "🌱", "#000000", listOf("vivero", "Starbucks")))
        assertEquals("Plantas", categorizar("VIVERO PALERMO"))
        // También le gana a lo que la app conoce de ese comercio.
        assertEquals("Plantas", categorizar("STARBUCKS UNICENTER"))
    }

    @Test
    fun `reconoce los comercios que trae la app sin confundirlos con otras palabras`() = runTest {
        mapOf(
            "COTO DIGITAL" to "Supermercados", "DISCO 123" to "Supermercados", "BURGER KING" to "Restaurant",
            "STARBUCKS" to "Comida", "AXION ENERGY" to "Auto", "MERCADOLIBRE" to "Shopping", "ADIDAS" to "Vestimenta",
            "AIRBNB" to "Viajes", "PLAYSTATION" to "Gaming", "FRAVEGA" to "Tecnología", "EASY" to "Hogar",
            "SMART FIT" to "Deportes", "DISNEY PLUS" to "Entretenimiento", "DISCOTECA SUR" to "Sin categoría",
            "GOOGLE PLAY" to "Sin categoría"
        ).forEach { (descripcion, esperada) -> assertEquals(descripcion, esperada, categorizar(descripcion)) }
    }

    @Test
    fun `si borro la categoria de un comercio conocido queda sin categoria`() = runTest {
        repositorio.eliminar("Hogar")
        assertEquals("Sin categoría", categorizar("EASY"))
    }

    @Test
    fun `una palabra clave vacia no matchea todo`() = runTest {
        repositorio.crear(Categoria("Vacía", "❓", "#000000", listOf("")))
        assertEquals("Sin categoría", categorizar("Lavadero"))
    }
}
