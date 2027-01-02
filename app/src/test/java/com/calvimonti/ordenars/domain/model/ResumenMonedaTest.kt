package com.calvimonti.ordenars.domain.model

import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.fakes.FakeGastoDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ResumenMonedaTest {

    private val comida = Categoria("Comida", "🍔", "#000000", emptyList())
    private val salud = Categoria("Salud", "💊", "#000000", emptyList())

    private fun gasto(monto: Double, moneda: Moneda, categoria: String = "Comida") =
        Gasto(monto = monto, descripcion = "test", categoria = categoria, fecha = 0, origen = OrigenGasto.MANUAL, moneda = moneda)

    private val gastos = listOf(
        gasto(2.0, Moneda.EUR),
        gasto(1000.0, Moneda.ARS),
        gasto(10.5, Moneda.USD),
        gasto(3000.0, Moneda.ARS, "Salud"),
        gasto(500.0, Moneda.ARS),
    )

    @Test
    fun `los totales no mezclan monedas y van pesos primero`() {
        assertEquals(
            listOf(Moneda.ARS to 4500.0, Moneda.USD to 10.5, Moneda.EUR to 2.0),
            gastos.totalPorMoneda().toList()
        )
        assertEquals(emptyMap<Moneda, Double>(), emptyList<Gasto>().totalPorMoneda())
    }

    @Test
    fun `el resumen agrupa por categoria dentro de cada moneda`() {
        val resumen = resumirPorMoneda(gastos, listOf(comida, salud))
        assertEquals(listOf(Moneda.ARS, Moneda.USD, Moneda.EUR), resumen.map { it.moneda })
        assertEquals(listOf(ResumenCategoria(salud, 3000.0), ResumenCategoria(comida, 1500.0)), resumen[0].categorias)
        assertEquals(10.5, resumen[1].total, 0.0)
    }

    @Test
    fun `separa suscripciones de compras unicas y las dos suman el total`() {
        val conSuscripciones = gastos + gasto(700.0, Moneda.ARS).copy(suscripcion = true) +
            gasto(99.0, Moneda.ARS, "Borrada").copy(suscripcion = true) // sin categoría no cuenta en el total
        val (pesos, dolares) = resumirPorMoneda(conSuscripciones, listOf(comida, salud))
        assertEquals(ResumenTipo(1, 700.0), pesos.suscripciones)
        assertEquals(ResumenTipo(3, 4500.0), pesos.comprasUnicas)
        assertEquals(pesos.total, pesos.suscripciones.monto + pesos.comprasUnicas.monto, 0.0)
        assertEquals(ResumenTipo(), dolares.suscripciones)
    }

    @Test
    fun `la moneda sobrevive el viaje a la base`() = runTest {
        val repositorio = GastoRepository(FakeGastoDao())
        Moneda.entries.forEach { repositorio.insertar(gasto(1.0, it)) }
        assertEquals(Moneda.entries.toSet(), repositorio.obtenerTodos().first().map { it.moneda }.toSet())
    }
}
