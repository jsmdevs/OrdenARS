package com.calvimonti.ordenars.domain.model

/** Lo gastado en una moneda en un período, desglosado por categoría de mayor a menor. */
data class ResumenMoneda(
    val moneda: Moneda,
    val categorias: List<ResumenCategoria>
) {
    val total: Double get() = categorias.sumOf { it.monto }
}

/** Un resumen por cada moneda con gastos, pesos primero. Nunca mezcla monedas. */
fun resumirPorMoneda(gastos: List<Gasto>, categorias: List<Categoria>): List<ResumenMoneda> =
    gastos.groupBy { it.moneda }
        .toSortedMap()
        .map { (moneda, gastosDeMoneda) ->
            ResumenMoneda(
                moneda = moneda,
                categorias = gastosDeMoneda.groupBy { it.categoria }
                    .mapNotNull { (nombreCategoria, gastosDeCategoria) ->
                        val categoria = categorias.find { it.nombre == nombreCategoria }
                            ?: return@mapNotNull null
                        ResumenCategoria(categoria, gastosDeCategoria.sumOf { it.monto })
                    }
                    .sortedByDescending { it.monto }
            )
        }
        .filter { it.categorias.isNotEmpty() }
