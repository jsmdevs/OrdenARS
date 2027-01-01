package com.calvimonti.ordenars.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class CategoriasDelMesTest {

    private val comida = Categoria("Comida", "🍔", "#FFB347", emptyList())
    private val salud = Categoria("Salud", "💊", "#FF6B6B", emptyList())
    private val categorias = listOf(comida, salud)

    private fun gasto(monto: Double, categoria: String, moneda: Moneda = Moneda.ARS) =
        Gasto(monto = monto, moneda = moneda, descripcion = "x", categoria = categoria, fecha = 0, origen = OrigenGasto.MANUAL)

    @Test
    fun `junta lo gastado en pesos con su presupuesto y no mezcla otras monedas`() {
        val mes = categoriasDelMes(
            listOf(gasto(100.0, "Comida"), gasto(50.0, "Comida"), gasto(9.0, "Comida", Moneda.USD)),
            categorias,
            listOf(Presupuesto("Comida", 300.0, 1, 2027))
        )
        assertEquals(CategoriasDelMes(Moneda.ARS, listOf(GastoPorCategoria(comida, 150.0, 300.0))), mes)
    }

    @Test
    fun `una categoria presupuestada aparece aunque no tenga gastos en pesos`() {
        val mes = categoriasDelMes(
            listOf(gasto(9.0, "Comida", Moneda.USD)), categorias, listOf(Presupuesto("Salud", 300.0, 1, 2027))
        )
        assertEquals(CategoriasDelMes(Moneda.ARS, listOf(GastoPorCategoria(salud, 0.0, 300.0))), mes)
    }

    @Test
    fun `sin pesos ni presupuestos usa la moneda que tenga gastos`() {
        val mes = categoriasDelMes(listOf(gasto(9.0, "Salud", Moneda.USD)), categorias, emptyList())
        assertEquals(Moneda.USD, mes.moneda)
        assertEquals(listOf(9.0), mes.categorias.map { it.montoGastado })
        assertEquals(CategoriasDelMes(), categoriasDelMes(emptyList(), categorias, emptyList()))
    }
}
