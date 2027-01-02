package com.calvimonti.ordenars.domain.model

enum class Tema(val titulo: String) {
    CLARO("Claro"),
    OSCURO("Oscuro"),
    SISTEMA("Seguir al sistema")
}

/** Cómo se ve el desglose por categoría en Inicio y Estadísticas. */
enum class VistaConsumos { LISTA, GRAFICO }
