package com.calvimonti.ordenars.ui.screens.configuracion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calvimonti.ordenars.data.Transaccion
import com.calvimonti.ordenars.data.repository.CategoriaRepository
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.Moneda
import com.calvimonti.ordenars.domain.model.OrigenGasto
import com.calvimonti.ordenars.domain.model.SIN_COMERCIO
import com.calvimonti.ordenars.domain.usecase.CATEGORIA_TRANSFERENCIAS
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Calendar
import javax.inject.Inject
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@HiltViewModel
class EjemplosViewModel @Inject constructor(
    private val gastoRepository: GastoRepository,
    private val categoriaRepository: CategoriaRepository,
    private val transaccion: Transaccion
) : ViewModel() {

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            transaccion.ejecutar {
                borrarEjemplos() // cargar dos veces no los duplica
                categoriaRepository.crearSiFalta(CATEGORIA_TRANSFERENCIAS)
                generarEjemplos(System.currentTimeMillis()).forEach { gastoRepository.insertar(it) }
            }
            _mensaje.value = "Se cargaron $CANTIDAD_DE_EJEMPLOS consumos de ejemplo"
        }
    }

    fun borrar() {
        viewModelScope.launch {
            var borrados = 0
            transaccion.ejecutar { borrados = borrarEjemplos() }
            _mensaje.value =
                if (borrados == 0) "No hay consumos de ejemplo" else "Consumos de ejemplo borrados: $borrados"
        }
    }

    fun ackMensaje() {
        _mensaje.value = null
    }

    private suspend fun borrarEjemplos(): Int {
        val ejemplos = gastoRepository.obtenerTodos().first().filter { it.textoOriginal == MARCA_DE_EJEMPLO }
        ejemplos.forEach { gastoRepository.eliminar(it) }
        return ejemplos.size
    }
}

internal const val CANTIDAD_DE_EJEMPLOS = 60
private const val DIAS_ENTRE_EJEMPLOS = 3 // 60 consumos cubren 6 meses

/** Lo que distingue a un ejemplo de un gasto real. Se ve en el detalle, como notificación original. */
internal const val MARCA_DE_EJEMPLO = "Consumo de ejemplo de OrdenARS (no es real)"

private class Plantilla(
    val comercio: String,
    val categoria: String,
    val billetera: String, // vacía: cargado a mano
    val montos: IntRange,
    val moneda: Moneda = Moneda.ARS,
    val suscripcion: Boolean = false
)

private val PLANTILLAS = listOf(
    Plantilla("Café Ejemplo", "Comida", "Mercado Pago", 4_000..12_000),
    Plantilla("Viajes Ejemplo", "Transporte", "Santander", 3_000..15_000),
    Plantilla("Juegos Ejemplo", "Entretenimiento", "AstroPay", 5..40, Moneda.USD),
    Plantilla("Súper Ejemplo", "Comida", "Ualá", 25_000..140_000),
    Plantilla("Farmacia Ejemplo", "Salud", "Brubank", 8_000..45_000),
    Plantilla("Hosting Ejemplo", "Servicios", "AstroPay", 6..25, Moneda.EUR, suscripcion = true),
    Plantilla("Ana Perez", "Transferencias", "Santander", 10_000..80_000),
    Plantilla("Kiosco Ejemplo", "Comida", "", 1_000..6_000),
    Plantilla("Internet Ejemplo", "Servicios", "Personal Pay", 28_000..36_000),
    Plantilla("Música Ejemplo", "Entretenimiento", "Naranja X", 3_000..7_000, suscripcion = true),
    Plantilla("Nube Ejemplo", "Servicios", "ARQ", 2..12, Moneda.USD, suscripcion = true),
    Plantilla("Asistente Ejemplo", "Productividad", "AstroPay", 15..25, Moneda.USD, suscripcion = true),
    Plantilla(SIN_COMERCIO, "Otros", "MODO", 2_000..30_000),
    Plantilla("Librería Ejemplo", "Otros", "Galicia", 9_000..60_000)
)

/** Uno cada tres días hacia atrás desde [ahora], siempre los mismos para la misma fecha. */
internal fun generarEjemplos(ahora: Long): List<Gasto> {
    val azar = Random(7)
    return List(CANTIDAD_DE_EJEMPLOS) { indice ->
        val plantilla = PLANTILLAS[indice % PLANTILLAS.size]
        val entero = azar.nextInt(plantilla.montos.first, plantilla.montos.last + 1)
        val fecha = Calendar.getInstance().apply {
            timeInMillis = ahora
            add(Calendar.DAY_OF_YEAR, -indice * DIAS_ENTRE_EJEMPLOS)
            set(Calendar.HOUR_OF_DAY, azar.nextInt(8, 23))
            set(Calendar.MINUTE, azar.nextInt(60))
        }.timeInMillis
        Gasto(
            monto = if (plantilla.moneda == Moneda.ARS) (entero / 50 * 50).toDouble() else entero + 0.99,
            moneda = plantilla.moneda,
            descripcion = plantilla.comercio,
            categoria = plantilla.categoria,
            fecha = minOf(fecha, ahora), // el de hoy no puede quedar en el futuro
            origen = if (plantilla.billetera.isEmpty()) OrigenGasto.MANUAL else OrigenGasto.NOTIFICACION,
            nombreBilletera = plantilla.billetera,
            textoOriginal = MARCA_DE_EJEMPLO,
            suscripcion = plantilla.suscripcion
        )
    }
}
