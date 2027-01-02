package com.calvimonti.ordenars.ui.screens.configuracion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calvimonti.ordenars.data.Reloj
import com.calvimonti.ordenars.data.Transaccion
import com.calvimonti.ordenars.data.repository.CategoriaRepository
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.data.repository.SuscripcionRepository
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.claveDeConsumo
import com.calvimonti.ordenars.domain.model.textoDelComercio
import com.calvimonti.ordenars.domain.usecase.CATEGORIA_TRANSFERENCIAS
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@HiltViewModel
class EjemplosViewModel @Inject constructor(
    private val gastoRepository: GastoRepository,
    private val categoriaRepository: CategoriaRepository,
    private val suscripcionRepository: SuscripcionRepository,
    private val transaccion: Transaccion
) : ViewModel() {

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            val ejemplos = generarEjemplos(Reloj.hoy())
            transaccion.ejecutar {
                borrarEjemplos() // cargar dos veces no los duplica
                categoriaRepository.crearSiFalta(CATEGORIA_TRANSFERENCIAS)
                // De un comercio que también tiene gastos reales no se toca nada.
                val reales = gastoRepository.obtenerTodos().first().claves()
                ejemplos.gastos.forEach { gastoRepository.insertar(it) }
                // Así un aviso simulado de Netflix entra como suscripción.
                (ejemplos.gastos.filter { it.suscripcion }.claves() - reales).forEach { suscripcionRepository.recordar(it) }
                ejemplos.ajustes.filter { it.clave !in reales }.forEach { suscripcionRepository.guardarAjuste(it) }
                ejemplos.rechazos.forEach { suscripcionRepository.guardarRechazo(it) }
            }
            _mensaje.value = "Se cargaron ${ejemplos.gastos.size} consumos de ejemplo"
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
        val (ejemplos, reales) = gastoRepository.obtenerTodos().first().partition { it.textoOriginal == MARCA_DE_EJEMPLO }
        ejemplos.forEach { gastoRepository.eliminar(it) }
        suscripcionRepository.obtenerRechazos().first().filter { it.textoOriginal == MARCA_DE_EJEMPLO }
            .forEach { suscripcionRepository.eliminarRechazo(it) }
        // También lo que se haya probado a cambiar en ellos, salvo que haya un gasto real del mismo comercio.
        (ejemplos.claves() - reales.claves()).forEach {
            suscripcionRepository.olvidar(it)
            suscripcionRepository.olvidarAjuste(it)
        }
        return ejemplos.size
    }

    private fun List<Gasto>.claves(): Set<String> =
        mapNotNull { it.textoDelComercio?.let(::claveDeConsumo) }.toSet()
}
