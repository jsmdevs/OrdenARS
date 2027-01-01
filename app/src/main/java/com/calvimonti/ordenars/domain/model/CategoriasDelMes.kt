package com.calvimonti.ordenars.domain.model

/** El desglose que muestra Inicio: una sola moneda, con lo presupuestado al lado de lo gastado. */
data class CategoriasDelMes(
    val moneda: Moneda = Moneda.ARS,
    val categorias: List<GastoPorCategoria> = emptyList()
)

/**
 * Usa los pesos si hay gastos en pesos o presupuestos (que son solo en pesos), y si
 * no, la primera moneda con gastos. Las categorías presupuestadas aparecen aunque
 * todavía no tengan gastos.
 */
fun categoriasDelMes(
    gastos: List<Gasto>,
    categorias: List<Categoria>,
    presupuestos: List<Presupuesto>
): CategoriasDelMes {
    val porNombre = categorias.associateBy { it.nombre }
    val maximos = presupuestos.filter { it.montoMaximo > 0 && it.categoria in porNombre }
        .associate { it.categoria to it.montoMaximo }
    val resumenes = resumirPorMoneda(gastos, categorias)
    val resumen = resumenes.find { it.moneda == Moneda.ARS }
        ?: resumenes.firstOrNull().takeIf { maximos.isEmpty() }
    val moneda = resumen?.moneda ?: Moneda.ARS

    val conGastos = resumen?.categorias.orEmpty().map {
        GastoPorCategoria(it.categoria, it.monto, maximos[it.categoria.nombre])
    }
    val gastadas = conGastos.map { it.categoria.nombre }.toSet()
    val sinGastos = (maximos - gastadas).map { (nombre, maximo) ->
        GastoPorCategoria(porNombre.getValue(nombre), 0.0, maximo)
    }
    return CategoriasDelMes(moneda, conGastos + sinGastos)
}
