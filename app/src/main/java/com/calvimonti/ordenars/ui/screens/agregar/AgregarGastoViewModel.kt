package com.calvimonti.ordenars.ui.screens.agregar

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calvimonti.ordenars.data.Reloj
import com.calvimonti.ordenars.data.repository.CategoriaRecordadaRepository
import com.calvimonti.ordenars.data.repository.CategoriaRepository
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.data.repository.SuscripcionRepository
import com.calvimonti.ordenars.data.repository.esSuscripcion
import com.calvimonti.ordenars.domain.model.Categoria
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.MediosDePago
import com.calvimonti.ordenars.domain.model.Moneda
import com.calvimonti.ordenars.domain.model.OrigenGasto
import com.calvimonti.ordenars.domain.model.mediosDePago
import com.calvimonti.ordenars.domain.model.usosPorCategoria
import com.calvimonti.ordenars.domain.usecase.RegistrarGastoUseCase
import com.calvimonti.ordenars.domain.usecase.VerificarAlertaPresupuestoUseCase
import com.calvimonti.ordenars.service.OrdenARSNotificationListener.Companion.BILLETERAS_CONOCIDAS
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class AgregarGastoViewModel @Inject constructor(
    categoriaRepository: CategoriaRepository,
    gastoRepository: GastoRepository,
    private val registrarGastoUseCase: RegistrarGastoUseCase,
    private val verificarAlertaPresupuestoUseCase: VerificarAlertaPresupuestoUseCase,
    private val categoriaRecordadaRepository: CategoriaRecordadaRepository,
    private val suscripcionRepository: SuscripcionRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Vienen precargados cuando se entra desde la notificación de "compra
    // detectada sin monto" (ver NotificadorCompraDetectada) — Compose
    // Navigation los deja disponibles acá solos, sin tener que leerlos del
    // Intent de la Activity a mano. Si se entra por el botón "+" normal,
    // ninguno de los dos viene seteado y quedan en null/"".
    private val _monto = MutableStateFlow("")
    val monto: StateFlow<String> = _monto.asStateFlow()

    private val _moneda = MutableStateFlow(Moneda.ARS)
    val moneda: StateFlow<Moneda> = _moneda.asStateFlow()

    private val _categoriaSeleccionada =
        MutableStateFlow(savedStateHandle.get<String>("categoria"))
    val categoriaSeleccionada: StateFlow<String?> = _categoriaSeleccionada.asStateFlow()

    private val _descripcion =
        MutableStateFlow(savedStateHandle.get<String>("descripcion").orEmpty())
    val descripcion: StateFlow<String> = _descripcion.asStateFlow()

    private val _suscripcionElegida = MutableStateFlow<Boolean?>(null)

    /** Mientras no elija, lo que corresponda a ese comercio. */
    val suscripcion: StateFlow<Boolean> = combine(
        _suscripcionElegida, _descripcion, suscripcionRepository.obtenerTodas()
    ) { elegida, descripcion, marcadas ->
        elegida ?: (descripcion.isNotBlank() && marcadas.esSuscripcion(descripcion))
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /** Vacío si no lo eligió: es opcional. Se guarda donde los gastos automáticos guardan su billetera. */
    private val _medioDePago = MutableStateFlow("")
    val medioDePago: StateFlow<String> = _medioDePago.asStateFlow()

    val mediosDePago: StateFlow<MediosDePago> = gastoRepository.obtenerTodos()
        .map { gastos -> mediosDePago(gastos, BILLETERAS_CONOCIDAS.values) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MediosDePago())

    private val _fecha = MutableStateFlow(Reloj.ahora())
    val fecha: StateFlow<Long> = _fecha.asStateFlow()

    private val _gastoGuardado = MutableStateFlow(false)
    val gastoGuardado: StateFlow<Boolean> = _gastoGuardado.asStateFlow()

    val categorias: StateFlow<List<Categoria>> = categoriaRepository.obtenerTodas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Para ofrecer primero las categorías que más usa. */
    val usosPorCategoria: StateFlow<Map<String, Int>> = gastoRepository.obtenerTodos()
        .map { gastos -> usosPorCategoria(gastos) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val formularioValido: StateFlow<Boolean> = combine(_monto, _categoriaSeleccionada) { monto, categoria ->
        (monto.aNumero() ?: 0.0) > 0.0 && categoria != null
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun onMontoChange(nuevo: String) {
        _monto.value = limpiarMonto(nuevo)
    }

    fun onMonedaChange(nueva: Moneda) {
        _moneda.value = nueva
    }

    fun onCategoriaSeleccionada(nombre: String) {
        _categoriaSeleccionada.value = nombre
    }

    fun onSuscripcionChange(nueva: Boolean) {
        _suscripcionElegida.value = nueva
    }

    fun onDescripcionChange(nuevo: String) {
        _descripcion.value = nuevo.take(100)
    }

    fun onMedioDePagoChange(nuevo: String) {
        _medioDePago.value = nuevo
    }

    fun onFechaChange(millis: Long) {
        _fecha.value = millis
    }

    fun guardarGasto() {
        val montoDouble = _monto.value.aNumero() ?: return
        val categoria = _categoriaSeleccionada.value ?: return
        if (montoDouble <= 0.0) return
        val esSuscripcion = suscripcion.value
        viewModelScope.launch {
            registrarGastoUseCase(
                Gasto(
                    monto = montoDouble,
                    descripcion = _descripcion.value.ifBlank { categoria },
                    categoria = categoria,
                    fecha = _fecha.value,
                    origen = OrigenGasto.MANUAL,
                    nombreBilletera = _medioDePago.value,
                    moneda = _moneda.value,
                    suscripcion = esSuscripcion
                )
            )
            if (_descripcion.value.isNotBlank()) {
                categoriaRecordadaRepository.recordar(_descripcion.value, categoria)
                if (esSuscripcion) suscripcionRepository.recordar(_descripcion.value)
            }
            verificarAlertaPresupuestoUseCase(categoria)
            _gastoGuardado.value = true
        }
    }
}

/**
 * Deja hasta 9 cifras y, si hay coma, hasta 2 decimales. El punto vale como coma
 * porque algunos teclados numéricos solo traen uno de los dos.
 */
internal fun limpiarMonto(crudo: String): String {
    val texto = crudo.replace('.', ',')
    val entero = texto.substringBefore(',').filter { it.isDigit() }.take(9)
    if (',' !in texto) return entero
    val decimales = texto.substringAfter(',').filter { it.isDigit() }.take(2)
    return "${entero.ifEmpty { "0" }},$decimales"
}

internal fun String.aNumero(): Double? = replace(',', '.').toDoubleOrNull()
