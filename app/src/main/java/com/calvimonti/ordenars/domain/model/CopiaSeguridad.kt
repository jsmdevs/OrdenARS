package com.calvimonti.ordenars.domain.model

/** Todo lo que hace falta para seguir en otro teléfono como estaba en este. */
data class CopiaSeguridad(
    val gastos: List<Gasto>,
    val categorias: List<Categoria> = emptyList(),
    val presupuestos: List<Presupuesto> = emptyList(),
    val categoriasRecordadas: Map<String, String> = emptyMap(),
    val comercios: List<Comercio> = emptyList(),
    /** Las claves de los comercios marcados como suscripción. */
    val suscripciones: Set<String> = emptySet(),
    /** Las de los que el usuario marcó como compra única. */
    val comprasUnicas: Set<String> = emptySet(),
    val ajustesDeSuscripciones: List<AjusteSuscripcion> = emptyList(),
    val rechazos: List<PagoRechazado> = emptyList(),
    /** null si el archivo no trae configuración (un CSV): no hay que tocar la actual. */
    val configuracion: Configuracion? = null
) {
    data class Configuracion(
        val nombrePropio: String,
        val billeterasDeshabilitadas: Set<String>,
        /** null en las copias hechas antes de que se pudieran elegir: queda lo actual. */
        val tema: Tema? = null,
        val vistaConsumos: VistaConsumos? = null
    )
}

/** El archivo elegido no es una copia utilizable. El mensaje es para mostrar. */
class ArchivoInvalidoException(mensaje: String) : Exception(mensaje)
