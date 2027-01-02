package com.calvimonti.ordenars.domain.usecase

import com.calvimonti.ordenars.data.Transaccion
import com.calvimonti.ordenars.data.repository.CategoriaRecordadaRepository
import com.calvimonti.ordenars.data.repository.ComercioRepository
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.data.repository.SuscripcionRepository
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.OrigenGasto
import com.calvimonti.ordenars.domain.model.SIN_COMERCIO
import com.calvimonti.ordenars.domain.model.nombreDe
import com.calvimonti.ordenars.domain.usecase.EdicionDeGasto.NombreYLogo
import com.calvimonti.ordenars.domain.usecase.EdicionDeGasto.Tipo
import com.calvimonti.ordenars.fakes.FakeCategoriaRecordadaDao
import com.calvimonti.ordenars.fakes.FakeComercioDao
import com.calvimonti.ordenars.fakes.FakeGastoDao
import com.calvimonti.ordenars.fakes.FakeSuscripcionDao
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EditarGastoUseCaseTest {

    private val gastos = GastoRepository(FakeGastoDao())
    private val comercios = ComercioRepository(FakeComercioDao())
    private val recordadas = CategoriaRecordadaRepository(FakeCategoriaRecordadaDao())
    private val suscripciones = SuscripcionRepository(FakeSuscripcionDao())
    private val editar = EditarGastoUseCase(
        gastos,
        EditarComercioUseCase(gastos, comercios),
        CambiarCategoriaUseCase(gastos, recordadas, mockk(relaxed = true)),
        MarcarSuscripcionUseCase(gastos, suscripciones, comercios),
        Transaccion { it() }
    )

    private suspend fun guardar(descripcion: String): Gasto {
        val gasto = Gasto(
            monto = 100.0, descripcion = descripcion, categoria = "Otros", fecha = 0,
            origen = OrigenGasto.NOTIFICACION, textoOriginal = "aviso"
        )
        return gasto.copy(id = gastos.insertar(gasto))
    }

    private suspend fun actual(gasto: Gasto) = gastos.obtenerPorId(gasto.id).first()!!

    @Test
    fun `marcar todos alcanza a los anteriores y a los proximos del comercio`() = runTest {
        val viejo = guardar("DLO*CHATGPT 11M")
        val nuevo = guardar("DLO*CHATGPT 12M")
        val otro = guardar("KIOSCO")
        editar(nuevo, EdicionDeGasto(tipo = Tipo(suscripcion = true, todosLosDelComercio = true)))
        assertEquals(listOf(true, true, false), listOf(viejo, nuevo, otro).map { actual(it).suscripcion })
        assertTrue(suscripciones.esSuscripcion("DLO*CHATGPT 01M"))

        editar(actual(viejo), EdicionDeGasto(tipo = Tipo(suscripcion = false, todosLosDelComercio = true)))
        assertEquals(listOf(false, false), listOf(viejo, nuevo).map { actual(it).suscripcion })
        assertFalse(suscripciones.esSuscripcion("DLO*CHATGPT 01M"))
    }

    @Test
    fun `marcar solo uno no toca los demas ni los proximos`() = runTest {
        val juego = guardar("GOOGLE PLAY")
        val nube = guardar("GOOGLE PLAY")
        editar(nube, EdicionDeGasto(tipo = Tipo(suscripcion = true, todosLosDelComercio = false)))
        assertEquals(listOf(false, true), listOf(juego, nube).map { actual(it).suscripcion })
        assertFalse(suscripciones.esSuscripcion("GOOGLE PLAY"))
    }

    @Test
    fun `cambiar todo junto en un gasto sin comercio usa el nombre nuevo`() = runTest {
        val gasto = guardar(SIN_COMERCIO)
        val otro = guardar(SIN_COMERCIO)
        editar(gasto, EdicionDeGasto(NombreYLogo("Gimnasio", null), "Salud", Tipo(true, todosLosDelComercio = true)))

        val editado = actual(gasto)
        assertEquals("Gimnasio", comercios.obtenerTodos().first().nombreDe(editado))
        assertEquals("Salud" to true, editado.categoria to editado.suscripcion)
        assertEquals("Salud", recordadas.obtener("gimnasio"))
        assertTrue(suscripciones.esSuscripcion("gimnasio"))
        assertEquals(otro, actual(otro))
    }

    @Test
    fun `un servicio conocido es suscripcion hasta que el usuario lo desmarca`() = runTest {
        assertTrue(suscripciones.esSuscripcion("NETFLIX.COM"))
        assertFalse(suscripciones.esSuscripcion("Claude", esTransferencia = true)) // puede ser una persona

        val gasto = guardar("NETFLIX.COM")
        gastos.insertar(gasto.copy(suscripcion = true))
        editar(actual(gasto), EdicionDeGasto(tipo = Tipo(suscripcion = false, todosLosDelComercio = false)))
        assertTrue(suscripciones.esSuscripcion("NETFLIX.COM")) // solo ese gasto

        editar(actual(gasto), EdicionDeGasto(tipo = Tipo(suscripcion = false, todosLosDelComercio = true)))
        assertFalse(suscripciones.esSuscripcion("NETFLIX.COM"))
        editar(actual(gasto), EdicionDeGasto(tipo = Tipo(suscripcion = true, todosLosDelComercio = true)))
        assertTrue(suscripciones.esSuscripcion("NETFLIX.COM"))
    }

    @Test
    fun `lo que no se toco queda igual`() = runTest {
        val gasto = guardar("SPOTIFY")
        editar(gasto, EdicionDeGasto())
        assertEquals(gasto, actual(gasto))
        editar(gasto, EdicionDeGasto(categoria = "Salud"))
        assertEquals(gasto.copy(categoria = "Salud"), actual(gasto))
    }
}
