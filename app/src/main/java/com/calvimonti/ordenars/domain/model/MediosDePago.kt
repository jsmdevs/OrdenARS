package com.calvimonti.ordenars.domain.model

/** Medios que no son una billetera, para los gastos cargados a mano. */
const val EFECTIVO = "Efectivo"
const val TARJETA = "Tarjeta"
val OTROS_MEDIOS = listOf(EFECTIVO, TARJETA)

data class MediosDePago(
    val frecuentes: List<String> = emptyList(),
    val otros: List<String> = OTROS_MEDIOS,
    val billeteras: List<String> = emptyList()
)

private const val CANTIDAD_DE_FRECUENTES = 3

/** Cada medio aparece una sola vez: los más usados van arriba y no se repiten abajo. */
fun mediosDePago(gastos: List<Gasto>, billeterasConocidas: Collection<String>): MediosDePago {
    val conocidos = (billeterasConocidas + OTROS_MEDIOS).toSet()
    val frecuentes = gastos.map { it.nombreBilletera }
        .filter { it in conocidos } // una billetera que se sacó de la lista no se ofrece más
        .groupingBy { it }.eachCount()
        .entries.sortedByDescending { it.value }
        .take(CANTIDAD_DE_FRECUENTES)
        .map { it.key }
    return MediosDePago(
        frecuentes = frecuentes,
        otros = OTROS_MEDIOS - frecuentes.toSet(),
        billeteras = (billeterasConocidas - frecuentes.toSet()).distinct()
    )
}
