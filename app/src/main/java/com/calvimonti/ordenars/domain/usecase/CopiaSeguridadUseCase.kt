package com.calvimonti.ordenars.domain.usecase

import com.calvimonti.ordenars.data.Transaccion
import com.calvimonti.ordenars.data.copia.escribirCopia
import com.calvimonti.ordenars.data.copia.esCsvDeGastos
import com.calvimonti.ordenars.data.copia.leerCopia
import com.calvimonti.ordenars.data.copia.leerCsv
import com.calvimonti.ordenars.data.copia.sinComasNiSaltos
import com.calvimonti.ordenars.data.repository.CategoriaRecordadaRepository
import com.calvimonti.ordenars.data.repository.CategoriaRepository
import com.calvimonti.ordenars.data.repository.ComercioRepository
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.data.repository.PreferenciasRepository
import com.calvimonti.ordenars.data.repository.PresupuestoRepository
import com.calvimonti.ordenars.data.repository.SuscripcionRepository
import com.calvimonti.ordenars.data.repository.sinPalabrasMovidas
import com.calvimonti.ordenars.domain.model.CATEGORIA_SIN_CLASIFICAR
import com.calvimonti.ordenars.domain.model.Categoria
import com.calvimonti.ordenars.domain.model.CopiaSeguridad
import com.calvimonti.ordenars.domain.model.Gasto
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class CopiaSeguridadUseCase @Inject constructor(
    private val gastoRepository: GastoRepository,
    private val categoriaRepository: CategoriaRepository,
    private val presupuestoRepository: PresupuestoRepository,
    private val categoriaRecordadaRepository: CategoriaRecordadaRepository,
    private val comercioRepository: ComercioRepository,
    private val suscripcionRepository: SuscripcionRepository,
    private val preferenciasRepository: PreferenciasRepository,
    private val transaccion: Transaccion
) {
    data class Resultado(val importados: Int, val repetidos: Int)

    suspend fun exportar(): String = escribirCopia(
        CopiaSeguridad(
            gastos = gastoRepository.obtenerTodos().first(),
            categorias = categoriaRepository.obtenerTodas().first(),
            presupuestos = presupuestoRepository.obtenerTodos(),
            categoriasRecordadas = categoriaRecordadaRepository.obtenerTodas(),
            comercios = comercioRepository.obtenerTodos().first().values.toList(),
            suscripciones = suscripcionRepository.obtenerTodas().first().filterValues { it }.keys,
            comprasUnicas = suscripcionRepository.obtenerTodas().first().filterValues { !it }.keys,
            ajustesDeSuscripciones = suscripcionRepository.obtenerAjustes().first().values.toList(),
            rechazos = suscripcionRepository.obtenerRechazos().first(),
            configuracion = CopiaSeguridad.Configuracion(
                nombrePropio = preferenciasRepository.nombrePropio().first(),
                billeterasDeshabilitadas = preferenciasRepository.billeterasDeshabilitadas().first(),
                tema = preferenciasRepository.tema().first(),
                vistaConsumos = preferenciasRepository.vistaConsumos().first()
            )
        )
    )

    /**
     * Acepta una copia o un CSV de gastos. Suma los gastos que faltan y no toca
     * los que ya están; categorías, presupuestos, comercios y configuración del archivo
     * reemplazan a los actuales del mismo nombre.
     */
    suspend fun importar(contenido: String): Resultado {
        val texto = contenido.removePrefix("\uFEFF")
        val copia = if (esCsvDeGastos(texto)) CopiaSeguridad(leerCsv(texto)) else leerCopia(texto)

        var nuevos = emptyList<Gasto>()
        transaccion.ejecutar {
            // Una copia de antes de las categorías nuevas traería de vuelta las palabras que se movieron.
            val esAnterior = copia.categorias.none { it.nombre == CATEGORIA_SIN_CLASIFICAR }
            copia.categorias.forEach {
                categoriaRepository.guardar(
                    if (esAnterior) it.copy(palabrasClave = sinPalabrasMovidas(it.nombre, it.palabrasClave)) else it
                )
            }
            // Un gasto sin su categoría no aparecería en las estadísticas.
            copia.gastos.map { it.categoria }.distinct().forEach { nombre ->
                categoriaRepository.crearSiFalta(
                    if (nombre == CATEGORIA_TRANSFERENCIAS.nombre) CATEGORIA_TRANSFERENCIAS
                    else Categoria(nombre, "📦", "#9E9E9E", emptyList())
                )
            }
            copia.presupuestos.forEach { presupuestoRepository.guardar(it) }
            copia.categoriasRecordadas.forEach { (clave, categoria) ->
                categoriaRecordadaRepository.recordar(clave, categoria)
            }
            copia.comercios.forEach { comercioRepository.guardar(it) }
            copia.suscripciones.forEach { suscripcionRepository.recordar(it) }
            copia.comprasUnicas.forEach { suscripcionRepository.recordar(it, esSuscripcion = false) }
            copia.ajustesDeSuscripciones.forEach { suscripcionRepository.guardarAjuste(it) }
            val yaGuardados = suscripcionRepository.obtenerRechazos().first().map { it.copy(id = 0) }
            (copia.rechazos - yaGuardados.toSet()).forEach { suscripcionRepository.guardarRechazo(it) }
            nuevos = gastosQueFaltan(copia.gastos, gastoRepository.obtenerTodos().first())
            nuevos.forEach { gastoRepository.insertar(it) }
        }
        copia.configuracion?.let {
            preferenciasRepository.setNombrePropio(it.nombrePropio)
            preferenciasRepository.setBilleterasDeshabilitadas(it.billeterasDeshabilitadas)
            it.tema?.let { tema -> preferenciasRepository.setTema(tema) }
            it.vistaConsumos?.let { vista -> preferenciasRepository.setVistaConsumos(vista) }
        }
        return Resultado(importados = nuevos.size, repetidos = copia.gastos.size - nuevos.size)
    }
}

/**
 * Compara por minuto y sin comas, que es lo que conserva el CSV, así un mismo
 * gasto se reconoce venga del archivo que venga. Cuenta repeticiones: dos viajes
 * iguales en el mismo minuto son dos gastos. La categoría no cuenta porque el
 * usuario pudo haberla cambiado después de exportar.
 */
private fun gastosQueFaltan(delArchivo: List<Gasto>, guardados: List<Gasto>): List<Gasto> {
    val pendientes = guardados.groupingBy { it.huella() }.eachCount().toMutableMap()
    return delArchivo.filter { gasto ->
        val huella = gasto.huella()
        val quedan = pendientes[huella] ?: 0
        if (quedan > 0) pendientes[huella] = quedan - 1
        quedan == 0
    }
}

private fun Gasto.huella(): List<Any> = listOf(
    Math.floorDiv(fecha, 60_000L), monto, moneda, descripcion.sinComasNiSaltos(), origen, nombreBilletera
)
