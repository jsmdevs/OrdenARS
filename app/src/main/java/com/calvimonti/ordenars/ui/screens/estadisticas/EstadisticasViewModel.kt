package com.calvimonti.ordenars.ui.screens.estadisticas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calvimonti.ordenars.data.Reloj
import com.calvimonti.ordenars.data.repository.CategoriaRepository
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.data.repository.PreferenciasRepository
import com.calvimonti.ordenars.domain.model.ResumenMoneda
import com.calvimonti.ordenars.domain.model.VistaConsumos
import com.calvimonti.ordenars.domain.model.resumirPorMoneda
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Calendar
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private val NOMBRES_MESES = listOf(
    "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
    "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
)

@HiltViewModel
class EstadisticasViewModel @Inject constructor(
    gastoRepository: GastoRepository,
    categoriaRepository: CategoriaRepository,
    private val preferenciasRepository: PreferenciasRepository
) : ViewModel() {

    private val calendario = Reloj.calendario()
    private val mes = calendario.get(Calendar.MONTH) + 1
    private val anio = calendario.get(Calendar.YEAR)

    val tituloPeriodo: String = "${NOMBRES_MESES[calendario.get(Calendar.MONTH)]} de $anio"

    /**
     * Gasto del mes por moneda y, dentro de cada una, por categoría de mayor a
     * menor. null hasta que se lee. Entran solo las monedas y categorías con algún gasto este mes.
     */
    val resumenPorMoneda: StateFlow<List<ResumenMoneda>?> = combine(
        gastoRepository.obtenerPorMes(mes, anio),
        categoriaRepository.obtenerTodas(),
        ::resumirPorMoneda
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val vista: StateFlow<VistaConsumos> = preferenciasRepository.vistaConsumos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), VistaConsumos.LISTA)

    fun elegirVista(vista: VistaConsumos) {
        viewModelScope.launch { preferenciasRepository.setVistaConsumos(vista) }
    }
}
