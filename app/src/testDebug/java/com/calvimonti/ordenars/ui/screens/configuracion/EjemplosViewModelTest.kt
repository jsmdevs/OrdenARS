package com.calvimonti.ordenars.ui.screens.configuracion

import com.calvimonti.ordenars.data.Transaccion
import com.calvimonti.ordenars.data.repository.CategoriaRepository
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.Moneda
import com.calvimonti.ordenars.domain.model.OrigenGasto
import com.calvimonti.ordenars.fakes.FakeCategoriaDao
import com.calvimonti.ordenars.fakes.FakeGastoDao
import com.calvimonti.ordenars.service.OrdenARSNotificationListener.Companion.BILLETERAS_CONOCIDAS
import java.util.Calendar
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
    private val categorias = CategoriaRepository(FakeCategoriaDao())

    @Before
    fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun terminar() = Dispatchers.resetMain()

    @Test
    fun `se cargan una sola vez y al borrarlos quedan los reales`() = runTest {
        // Mismo nombre que un ejemplo: lo que cuenta es la marca.
        val real = Gasto(
            monto = 1.0, descripcion = "Café Ejemplo", categoria = "Comida", fecha = 0, origen = OrigenGasto.MANUAL
        )
        gastos.insertar(real)
        val viewModel = EjemplosViewModel(gastos, categorias, Transaccion { it() })

        viewModel.cargar()
        viewModel.cargar()
        assertEquals(CANTIDAD_DE_EJEMPLOS + 1, gastos.obtenerTodos().first().size)

        viewModel.borrar()
        assertEquals(listOf(real), gastos.obtenerTodos().first().map { it.copy(id = 0) })
        assertEquals("Consumos de ejemplo borrados: $CANTIDAD_DE_EJEMPLOS", viewModel.mensaje.value)
    }

    @Test
    fun `hay varios meses, monedas, comercios y categorias`() = runTest {
        categorias.sembrarPorDefectoSiVacio()
        val ahora = System.currentTimeMillis()
        val ejemplos = generarEjemplos(ahora)
        val meses = ejemplos.map { Calendar.getInstance().apply { timeInMillis = it.fecha }.get(Calendar.MONTH) }
        assertTrue(meses.toSet().size >= 6)
        assertTrue(ejemplos.all { it.fecha <= ahora && it.monto > 0 })
        assertEquals(Moneda.entries.toSet(), ejemplos.map { it.moneda }.toSet())
        assertTrue(ejemplos.map { it.descripcion }.toSet().size > 10)
        val conocidas = categorias.obtenerTodas().first().map { it.nombre } + "Transferencias"
        assertEquals(conocidas.toSet(), ejemplos.map { it.categoria }.toSet())
        assertTrue((ejemplos.map { it.nombreBilletera }.toSet() - "").all { it in BILLETERAS_CONOCIDAS.values })
    }
}
