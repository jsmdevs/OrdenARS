package com.calvimonti.ordenars.ui.screens.configuracion

import com.calvimonti.ordenars.data.Transaccion
import com.calvimonti.ordenars.data.repository.CategoriaRepository
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.data.repository.SuscripcionRepository
import com.calvimonti.ordenars.domain.model.AjusteSuscripcion
import com.calvimonti.ordenars.domain.model.EstadoSuscripcion
import com.calvimonti.ordenars.domain.model.Frecuencia
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.Moneda
import com.calvimonti.ordenars.domain.model.OrigenGasto
import com.calvimonti.ordenars.domain.model.dia
import com.calvimonti.ordenars.domain.model.posiblesSuscripciones
import com.calvimonti.ordenars.domain.model.suscripcionesDe
import com.calvimonti.ordenars.fakes.FakeCategoriaDao
import com.calvimonti.ordenars.fakes.FakeGastoDao
import com.calvimonti.ordenars.fakes.FakeSuscripcionDao
import com.calvimonti.ordenars.service.OrdenARSNotificationListener.Companion.BILLETERAS_CONOCIDAS
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EjemplosViewModelTest {

    private val gastos = GastoRepository(FakeGastoDao())
    private val suscripciones = SuscripcionRepository(FakeSuscripcionDao())
    private val categorias = CategoriaRepository(FakeCategoriaDao())

    @Before
    fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun terminar() = Dispatchers.resetMain()

    @Test
    fun `se cargan una sola vez y al borrarlos queda lo real`() = runTest {
        // Mismo nombre que un ejemplo: lo que cuenta es la marca.
        val real = Gasto(
            monto = 1.0, descripcion = "GOOGLE ONE", categoria = "Comida", fecha = 0, origen = OrigenGasto.MANUAL,
            suscripcion = true
        )
        gastos.insertar(real)
        val ajusteReal = AjusteSuscripcion("google one", inicio = LocalDate.of(2026, 1, 1))
        suscripciones.guardarAjuste(ajusteReal)
        val viewModel = EjemplosViewModel(gastos, categorias, suscripciones, Transaccion { it() })
        val cantidad = generarEjemplos(LocalDate.now()).gastos.size

        viewModel.cargar()
        viewModel.cargar()
        assertEquals(cantidad + 1, gastos.obtenerTodos().first().size)
        val ajustes = suscripciones.obtenerAjustes().first()
        assertEquals(setOf("google one", "clase ejemplo", "disney plus"), ajustes.keys)
        assertEquals(ajusteReal, ajustes["google one"])
        assertTrue(suscripciones.esSuscripcion("CLASE EJEMPLO"))
        suscripciones.recordar("NETFLIX", esSuscripcion = false) // probar a desmarcar un ejemplo

        assertEquals(2, suscripciones.obtenerRechazos().first().size)

        viewModel.borrar()
        assertTrue(suscripciones.obtenerRechazos().first().isEmpty())
        assertEquals(listOf(real), gastos.obtenerTodos().first().map { it.copy(id = 0) })
        assertEquals(mapOf("google one" to ajusteReal), suscripciones.obtenerAjustes().first())
        assertEquals(emptyMap<String, Boolean>(), suscripciones.obtenerTodas().first())
        assertEquals("Consumos de ejemplo borrados: $cantidad", viewModel.mensaje.value)
    }

    @Test
    fun `estan todas las categorias, y cada mes tiene mas de las que entran en el grafico`() = runTest {
        categorias.sembrarPorDefectoSiVacio()
        val conocidas = categorias.obtenerTodas().first().map { it.nombre }.toSet()
        val ejemplos = generarEjemplos(HOY).gastos
        assertEquals(conocidas, ejemplos.map { it.categoria }.toSet())
        ejemplos.filter { it.dia() >= LocalDate.of(2026, 9, 1) }.groupBy { it.dia().month }.values.forEach { delMes ->
            assertTrue(delMes.filter { it.moneda == Moneda.ARS }.map { it.categoria }.toSet().size > 7)
        }
        assertTrue(ejemplos.all { it.dia() <= HOY && it.monto > 0 })
        assertEquals(Moneda.entries.toSet(), ejemplos.map { it.moneda }.toSet())
        assertTrue((ejemplos.map { it.nombreBilletera }.toSet() - "").all { it in BILLETERAS_CONOCIDAS.values })
    }

    @Test
    fun `hay suscripciones en todos los estados, sea el dia que sea`() {
        generateSequence(HOY) { it.plusDays(1) }.take(366).forEach { hoy ->
            val ejemplos = generarEjemplos(hoy)
            val suscripciones = suscripcionesDe(
                ejemplos.gastos, ejemplos.ajustes.associateBy { it.clave }, hoy, rechazos = ejemplos.rechazos
            )
            val porEstado = suscripciones.groupBy({ it.estado }, { it.clave })
            assertEquals("$hoy", listOf("prime video"), porEstado[EstadoSuscripcion.SIN_COBRO])
            assertEquals("$hoy", listOf("disney plus"), porEstado[EstadoSuscripcion.TERMINADA])
            assertEquals("$hoy", listOf("paramount plus"), porEstado[EstadoSuscripcion.RECHAZADA])
            assertEquals("$hoy", 7, porEstado[EstadoSuscripcion.AL_DIA]?.size)
            assertEquals("$hoy", Frecuencia.entries.toSet(), suscripciones.map { it.frecuencia }.toSet())
            val posibles = posiblesSuscripciones(ejemplos.gastos.filter { it.categoria != "Transferencias" }, emptyMap(), hoy)
            assertEquals("$hoy", listOf("gimnasio ejemplo"), posibles.map { it.servicio })
        }
    }

    private companion object {
        val HOY: LocalDate = LocalDate.of(2027, 1, 28)
    }
}
