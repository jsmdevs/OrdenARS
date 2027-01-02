package com.calvimonti.ordenars.domain.model

/** Lo gastado en una moneda en un período, desglosado por categoría de mayor a menor. */
data class ResumenMoneda(
    val moneda: Moneda,
    val categorias: List<ResumenCategoria>,
    val suscripciones: ResumenTipo = ResumenTipo(),
    val comprasUnicas: ResumenTipo = ResumenTipo()
) {
    val total: Double get() = categorias.sumOf { it.monto }
}

data class ResumenTipo(val cantidad: Int = 0, val monto: Double = 0.0)

/** Un resumen por cada moneda con gastos, pesos primero. Nunca mezcla monedas. */
fun resumirPorMoneda(gastos: List<Gasto>, categorias: List<Categoria>): List<ResumenMoneda> =
    gastos.groupBy { it.moneda }
        .toSortedMap()
        .map { (moneda, todos) ->
            val gastosDeMoneda = todos.filter { gasto -> categorias.any { it.nombre == gasto.categoria } }
            val (suscripciones, unicas) = gastosDeMoneda.partition { it.suscripcion }
            ResumenMoneda(
                moneda = moneda,
                categorias = gastosDeMoneda.groupBy { it.categoria }
                    .map { (nombreCategoria, gastosDeCategoria) ->
                        ResumenCategoria(
                            categoria = categorias.first { it.nombre == nombreCategoria },
                            monto = gastosDeCategoria.sumOf { it.monto }
                        )
                    }
                    .sortedByDescending { it.monto },
                suscripciones = suscripciones.resumir(),
                comprasUnicas = unicas.resumir()
            )
        }
        .filter { it.categorias.isNotEmpty() }

private fun List<Gasto>.resumir() = ResumenTipo(size, sumOf { it.monto })
