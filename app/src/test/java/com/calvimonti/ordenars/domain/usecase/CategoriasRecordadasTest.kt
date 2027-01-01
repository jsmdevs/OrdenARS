package com.calvimonti.ordenars.domain.usecase

import com.calvimonti.ordenars.data.repository.CategoriaRecordadaRepository
import com.calvimonti.ordenars.data.repository.CategoriaRepository
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.domain.model.Categoria
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.OrigenGasto
import com.calvimonti.ordenars.fakes.FakeCategoriaDao
import com.calvimonti.ordenars.fakes.FakeCategoriaRecordadaDao
import com.calvimonti.ordenars.fakes.FakeGastoDao
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CategoriasRecordadasTest {

    private val categorias = CategoriaRepository(FakeCategoriaDao())
    private val gastos = GastoRepository(FakeGastoDao())
    private val recordadas = CategoriaRecordadaRepository(FakeCategoriaRecordadaDao())
    private val verificar = mockk<VerificarAlertaPresupuestoUseCase>(relaxed = true)
    private val categorizar = CategorizarTransferenciaUseCase(categorias, recordadas)
    private val cambiar = CambiarCategoriaUseCase(gastos, recordadas, verificar)

    private suspend fun guardar(descripcion: String, texto: String, categoria: String): Gasto {
        val gasto = Gasto(
            monto = 100.0, descripcion = descripcion, categoria = categoria, fecha = 0,
            origen = OrigenGasto.NOTIFICACION, textoOriginal = texto
        )
        return gasto.copy(id = gastos.insertar(gasto))
    }

    @Test
    fun `la primera vez va a Transferencias y crea la categoria una sola vez`() = runTest {
        assertEquals("Transferencias", categorizar("Ana Perez"))
        assertEquals("Transferencias", categorizar("Ana Perez"))
        assertEquals(listOf("Transferencias"), categorias.obtenerTodas().first().map { it.nombre })
    }

    @Test
    fun `recuerda la categoria elegida solo para ese destinatario`() = runTest {
        categorias.crear(Categoria("Servicios", "💡", "#000000", emptyList()))
        val gasto = guardar("Ana Pérez", "Enviaste \$ 100,00 a Ana Pérez.", categorizar("Ana Pérez"))

        cambiar(gasto, "Servicios")

        val guardado = gastos.obtenerTodos().first().single()
        assertEquals(gasto.copy(categoria = "Servicios"), guardado)
        assertEquals("Servicios", categorizar("ANA PEREZ"))
        assertEquals("Transferencias", categorizar("Luis Perez"))
        coVerify(exactly = 1) { verificar("Transferencias") }
        coVerify(exactly = 1) { verificar("Servicios") }
    }

    @Test
    fun `recuerda la categoria de una compra por encima de las palabras clave`() = runTest {
        categorias.sembrarPorDefectoSiVacio()
        val categorizarCompra = CategorizarGastoUseCase(categorias, recordadas)
        assertEquals("Entretenimiento", categorizarCompra("STEAM* ENE.2026"))

        cambiar(guardar("STEAM* ENE.2026", "Pagaste \$100 en STEAM* ENE.2026", "Entretenimiento"), "Servicios")

        assertEquals("Servicios", categorizarCompra("STEAM* FEB.2026"))
        assertEquals("Comida", categorizarCompra("Rappi"))
    }

    @Test
    fun `un gasto sin descripcion propia no deja nada recordado`() = runTest {
        cambiar(guardar("Comida", "", "Comida"), "Salud")
        assertEquals("Salud", gastos.obtenerTodos().first().single().categoria)
        assertNull(recordadas.obtener("Comida"))
    }
}
