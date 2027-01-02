package com.calvimonti.ordenars.domain.model

/** El orden de las constantes es el orden en que se muestran los totales. */
enum class Moneda(val simbolo: String, val nombre: String) {
    ARS("$", "Pesos argentinos"),
    USD("US$", "Dólares"),
    EUR("€", "Euros")
}

/** Total por moneda, sin convertir. Solo trae las monedas que tienen gastos. */
fun List<Gasto>.totalPorMoneda(): Map<Moneda, Double> =
    groupBy { it.moneda }
        .toSortedMap()
        .mapValues { (_, gastos) -> gastos.sumOf { it.monto } }

/** Los presupuestos son en pesos: lo gastado en otra moneda no los descuenta. */
fun List<Gasto>.soloEnPesos(): List<Gasto> = filter { it.moneda == Moneda.ARS }
