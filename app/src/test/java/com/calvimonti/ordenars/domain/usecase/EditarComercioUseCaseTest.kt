package com.calvimonti.ordenars.domain.usecase

import com.calvimonti.ordenars.data.repository.CategoriaRecordadaRepository
import com.calvimonti.ordenars.data.repository.ComercioRepository
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.OrigenGasto
import com.calvimonti.ordenars.domain.model.SIN_COMERCIO
import com.calvimonti.ordenars.domain.model.de
import com.calvimonti.ordenars.domain.model.nombreDe
import com.calvimonti.ordenars.fakes.FakeCategoriaRecordadaDao
import com.calvimonti.ordenars.fakes.FakeComercioDao
import com.calvimonti.ordenars.fakes.FakeGastoDao
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class EditarComercioUseCaseTest {

    private val gastos = GastoRepository(FakeGastoDao())
    private val comercios = ComercioRepository(FakeComercioDao())
    private val editar = EditarComercioUseCase(gastos, comercios)
    private val logo = byteArrayOf(1)

    private suspend fun guardar(descripcion: String, origen: OrigenGasto = OrigenGasto.NOTIFICACION): Gasto {
        val gasto = Gasto(
            monto = 100.0, descripcion = descripcion, categoria = "Otros", fecha = 0, origen = origen,
            textoOriginal = if (origen == OrigenGasto.NOTIFICACION) "aviso" else ""
        )
        return gasto.copy(id = gastos.insertar(gasto))
    }

    private suspend fun actual(gasto: Gasto) = gastos.obtenerPorId(gasto.id).first()!!
    private suspend fun nombre(gasto: Gasto) = comercios.obtenerTodos().first().nombreDe(actual(gasto))
    private suspend fun logoDe(gasto: Gasto) = comercios.obtenerTodos().first().de(actual(gasto))?.logo

    @Test
    fun `el nombre y el logo valen para todos los gastos del comercio`() = runTest {
        val viejo = guardar("DLO*TIENDA 11M")
        val nuevo = guardar("DLO*TIENDA 12M")
        val otro = guardar("DLO*KIOSCO")
        editar(viejo, " Mi tienda ", logo)
        listOf(viejo, nuevo).forEach {
            assertEquals("Mi tienda", nombre(it))
            assertSame(logo, logoDe(it))
        }
        assertEquals("Dlo Kiosco", nombre(otro))
        assertNull(logoDe(otro))

        editar(nuevo, "Mi tienda", null)
        assertNull(logoDe(viejo))
    }

    @Test
    fun `en un gasto sin comercio el nombre queda solo en ese`() = runTest {
        val uno = guardar(SIN_COMERCIO)
        val dos = guardar(SIN_COMERCIO)
        val manual = guardar("Otros", OrigenGasto.MANUAL)
        editar(uno, "Panadería", logo)
        editar(manual, "Kiosco", null)
        assertEquals(listOf("Panadería", SIN_COMERCIO, "Kiosco"), listOf(nombre(uno), nombre(dos), nombre(manual)))
        assertSame(logo, logoDe(uno))
        assertNull(logoDe(dos))

        editar(actual(uno), "Panadería", null)
        assertNull("se puede quitar el logo", logoDe(uno))
    }

    @Test
    fun `nombrar un gasto como un comercio con logo lo usa y no se lo borra`() = runTest {
        val conocido = guardar("SPOTIFY P1B2C3D4E5")
        editar(conocido, "Spotify", logo)
        val gasto = guardar(SIN_COMERCIO)
        editar(gasto, "spotify", null)
        assertEquals("Spotify", nombre(gasto))
        assertSame(logo, logoDe(gasto))
        assertSame(logo, logoDe(conocido))
    }

    @Test
    fun `la categoria de un gasto sin comercio no se recuerda para los demas`() = runTest {
        val dao = FakeCategoriaRecordadaDao()
        val cambiar = CambiarCategoriaUseCase(gastos, CategoriaRecordadaRepository(dao), mockk(relaxed = true))
        val gasto = guardar(SIN_COMERCIO)
        cambiar(gasto, "Salud")
        assertTrue(dao.tabla.isEmpty())
        editar(actual(gasto), "Panadería", null)
        cambiar(actual(gasto), "Comida")
        assertEquals(mapOf("panaderia" to "Comida"), dao.tabla)
    }
}
