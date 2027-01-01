package com.calvimonti.ordenars.ui.screens.suscripciones

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calvimonti.ordenars.data.Reloj
import com.calvimonti.ordenars.data.repository.CategoriaRepository
import com.calvimonti.ordenars.data.repository.ComercioRepository
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.domain.model.Categoria
import com.calvimonti.ordenars.domain.model.Comercio
import com.calvimonti.ordenars.domain.model.Frecuencia
import com.calvimonti.ordenars.domain.model.Suscripcion
import com.calvimonti.ordenars.domain.model.textoDelComercio
import com.calvimonti.ordenars.domain.usecase.EditarSuscripcionUseCase
import com.calvimonti.ordenars.domain.usecase.ObtenerSuscripcionesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Para la lista y para el detalle de una, que llega por su clave en la ruta. */
@HiltViewModel
class SuscripcionesViewModel @Inject constructor(
    obtenerSuscripcionesUseCase: ObtenerSuscripcionesUseCase,
    gastoRepository: GastoRepository,
    comercioRepository: ComercioRepository,
    categoriaRepository: CategoriaRepository,
    private val editarSuscripcionUseCase: EditarSuscripcionUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val clave: String? = savedStateHandle["clave"]

    val hoy: LocalDate = Reloj.hoy()

    /** null mientras se leen. */
    val suscripciones: StateFlow<List<Suscripcion>?> = obtenerSuscripcionesUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Pagos marcados como suscripción que no se sabe de cuál son. */
    val pagosSinComercio: StateFlow<Int> = gastoRepository.obtenerTodos()
        .map { gastos -> gastos.count { it.suscripcion && it.textoDelComercio == null } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val comercios: StateFlow<Map<String, Comercio>> = comercioRepository.obtenerTodos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val categorias: StateFlow<List<Categoria>> = categoriaRepository.obtenerTodas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun guardar(suscripcion: Suscripcion, inicio: LocalDate, frecuencia: Frecuencia) {
        viewModelScope.launch { editarSuscripcionUseCase.guardar(suscripcion, inicio, frecuencia) }
    }

    fun terminar(suscripcion: Suscripcion, alTerminar: () -> Unit) {
        viewModelScope.launch {
            editarSuscripcionUseCase.terminar(suscripcion)
            alTerminar()
        }
    }

    fun reactivar(suscripcion: Suscripcion) {
        viewModelScope.launch { editarSuscripcionUseCase.reactivar(suscripcion) }
    }
}
