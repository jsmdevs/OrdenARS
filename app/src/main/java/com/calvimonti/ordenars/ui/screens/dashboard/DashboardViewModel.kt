package com.calvimonti.ordenars.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calvimonti.ordenars.data.Reloj
import com.calvimonti.ordenars.data.repository.CategoriaRepository
import com.calvimonti.ordenars.data.repository.ComercioRepository
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.data.repository.PreferenciasRepository
import com.calvimonti.ordenars.data.repository.PresupuestoRepository
import com.calvimonti.ordenars.domain.model.Categoria
import com.calvimonti.ordenars.domain.model.CategoriasDelMes
import com.calvimonti.ordenars.domain.model.Comercio
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.Moneda
import com.calvimonti.ordenars.domain.model.Suscripcion
import com.calvimonti.ordenars.domain.model.VistaConsumos
import com.calvimonti.ordenars.domain.model.categoriasDelMes
import com.calvimonti.ordenars.domain.model.totalPorMoneda
import com.calvimonti.ordenars.domain.usecase.ObtenerPosiblesSuscripcionesUseCase
import com.calvimonti.ordenars.domain.usecase.ObtenerSuscripcionesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.util.Calendar
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private val NOMBRES_MESES = listOf(
    "enero", "febrero", "marzo", "abril", "mayo", "junio",
    "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    gastoRepository: GastoRepository,
    categoriaRepository: CategoriaRepository,
    comercioRepository: ComercioRepository,
    presupuestoRepository: PresupuestoRepository,
    obtenerSuscripcionesUseCase: ObtenerSuscripcionesUseCase,
    obtenerPosiblesSuscripcionesUseCase: ObtenerPosiblesSuscripcionesUseCase,
    private val preferenciasRepository: PreferenciasRepository
) : ViewModel() {

    private val calendario = Reloj.calendario()
    private val mes = calendario.get(Calendar.MONTH) + 1
    private val anio = calendario.get(Calendar.YEAR)

    val hoy: LocalDate = Reloj.hoy()

    val mesActual: String = NOMBRES_MESES[calendario.get(Calendar.MONTH)]

    private val gastosDelMes = gastoRepository.obtenerPorMes(mes, anio)

    val totalesMesActual: StateFlow<Map<Moneda, Double>> = gastosDelMes
        .map { gastos -> gastos.totalPorMoneda() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val categoriasDelMes: StateFlow<CategoriasDelMes> = combine(
        gastosDelMes,
        categoriaRepository.obtenerTodas(),
        presupuestoRepository.obtenerPorMes(mes, anio),
        ::categoriasDelMes
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CategoriasDelMes())

    val vista: StateFlow<VistaConsumos> = preferenciasRepository.vistaConsumos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), VistaConsumos.LISTA)

    fun elegirVista(vista: VistaConsumos) {
        viewModelScope.launch { preferenciasRepository.setVistaConsumos(vista) }
    }

    val ultimosGastos: StateFlow<List<Gasto>> = gastoRepository.obtenerTodos()
        .map { gastos -> gastos.take(5) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val suscripciones: StateFlow<List<Suscripcion>> = obtenerSuscripcionesUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Comercios por los que hay que preguntar si son una suscripción. */
    val cantidadDePosibles: StateFlow<Int> = obtenerPosiblesSuscripcionesUseCase()
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val comercios: StateFlow<Map<String, Comercio>> = comercioRepository.obtenerTodos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val categorias: StateFlow<List<Categoria>> = categoriaRepository.obtenerTodas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
