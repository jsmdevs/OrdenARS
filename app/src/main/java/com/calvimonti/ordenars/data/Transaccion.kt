package com.calvimonti.ordenars.data

/** Ejecuta todo el bloque o nada. Es una interfaz para poder testear sin Room. */
fun interface Transaccion {
    suspend fun ejecutar(bloque: suspend () -> Unit)
}
