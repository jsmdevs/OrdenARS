package com.calvimonti.ordenars.ui.screens.estadisticas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calvimonti.ordenars.data.repository.CategoriaRepository
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.domain.model.ResumenMoneda
import com.calvimonti.ordenars.domain.model.resumirPorMoneda
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Calendar
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

private val NOMBRES_MESES = listOf(
    "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
    "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
)

@HiltViewModel
class EstadisticasViewModel @Inject constructor(
    gastoRepository: GastoRepository,
    categoriaRepository: CategoriaRepository
) : ViewModel() {

    private val calendario = Calendar.getInstance()
    private val mes = calendario.get(Calendar.MONTH) + 1
    private val anio = calendario.get(Calendar.YEAR)

    val tituloPeriodo: String = "${NOMBRES_MESES[calendario.get(Calendar.MONTH)]} $anio"

    /**
     * Gasto del mes por moneda y, dentro de cada una, por categoría de mayor a
     * menor. Entran solo las monedas y categorías con algún gasto este mes.
     */
    val resumenPorMoneda: StateFlow<List<ResumenMoneda>> = combine(
        gastoRepository.obtenerPorMes(mes, anio),
        categoriaRepository.obtenerTodas(),
        ::resumirPorMoneda
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
