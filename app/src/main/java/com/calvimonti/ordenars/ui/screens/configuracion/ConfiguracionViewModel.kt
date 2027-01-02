package com.calvimonti.ordenars.ui.screens.configuracion

import android.content.Context
import android.net.Uri
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calvimonti.ordenars.data.copia.escribirCsv
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.data.repository.PreferenciasRepository
import com.calvimonti.ordenars.data.repository.SuscripcionRepository
import com.calvimonti.ordenars.domain.model.ArchivoInvalidoException
import com.calvimonti.ordenars.domain.model.Tema
import com.calvimonti.ordenars.domain.usecase.CopiaSeguridadUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class ConfiguracionViewModel @Inject constructor(
    @ApplicationContext private val contexto: Context,
    private val gastoRepository: GastoRepository,
    private val suscripcionRepository: SuscripcionRepository,
    private val preferenciasRepository: PreferenciasRepository,
    private val copiaSeguridadUseCase: CopiaSeguridadUseCase
) : ViewModel() {

    private val _notificacionesHabilitadas = MutableStateFlow(hayPermisoDeNotificaciones())
    val notificacionesHabilitadas: StateFlow<Boolean> = _notificacionesHabilitadas.asStateFlow()

    val billeterasDeshabilitadas: StateFlow<Set<String>> = preferenciasRepository.billeterasDeshabilitadas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    /** null hasta que se lee, para no mostrar el campo vacío por un instante. */
    val nombrePropio: StateFlow<String?> = preferenciasRepository.nombrePropio()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** null hasta que se lee, para no marcar por un instante una opción que no es. */
    val tema: StateFlow<Tema?> = preferenciasRepository.tema()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _archivoExportado = MutableStateFlow<Uri?>(null)
    val archivoExportado: StateFlow<Uri?> = _archivoExportado.asStateFlow()

    private val _historialLimpiado = MutableStateFlow(false)
    val historialLimpiado: StateFlow<Boolean> = _historialLimpiado.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    /** Hay que llamarlo al volver a la pantalla: el permiso se otorga en Ajustes del sistema, no acá. */
    fun actualizarPermisoNotificaciones() {
        _notificacionesHabilitadas.value = hayPermisoDeNotificaciones()
    }

    private fun hayPermisoDeNotificaciones(): Boolean =
        NotificationManagerCompat.getEnabledListenerPackages(contexto).contains(contexto.packageName)

    fun setBilleteraHabilitada(paqueteBilletera: String, habilitada: Boolean) {
        viewModelScope.launch {
            preferenciasRepository.setBilleteraHabilitada(paqueteBilletera, habilitada)
        }
    }

    fun setTema(tema: Tema) {
        viewModelScope.launch { preferenciasRepository.setTema(tema) }
    }

    fun setNombrePropio(nombre: String) {
        viewModelScope.launch { preferenciasRepository.setNombrePropio(nombre) }
    }

    fun exportarCsv() {
        viewModelScope.launch {
            val gastos = gastoRepository.obtenerTodos().first()
            val csv = escribirCsv(gastos)

            val carpeta = File(contexto.getExternalFilesDir("exportaciones"), "").apply { mkdirs() }
            val archivo = File(carpeta, "consumos_gastos_${System.currentTimeMillis()}.csv")
            archivo.writeText(csv)

            _archivoExportado.value = FileProvider.getUriForFile(
                contexto,
                "${contexto.packageName}.fileprovider",
                archivo
            )
        }
    }

    fun exportarCopia(destino: Uri) = conMensaje("No se pudo guardar la copia") {
        val copia = copiaSeguridadUseCase.exportar()
        // "wt": si se pisa un archivo más largo, que no quede el final del viejo.
        val salida = contexto.contentResolver.openOutputStream(destino, "wt") ?: throw IOException()
        salida.use { it.write(copia.toByteArray()) }
        "Copia de seguridad guardada"
    }

    fun importarCopia(origen: Uri) = conMensaje("No se pudo leer el archivo") {
        val entrada = contexto.contentResolver.openInputStream(origen) ?: throw IOException()
        val (importados, repetidos) = copiaSeguridadUseCase.importar(entrada.use { it.leerTexto() })
        val aclaracion = if (repetidos > 0) " ($repetidos ya estaban)" else ""
        "Gastos importados: $importados$aclaracion"
    }

    private fun conMensaje(siFalla: String, accion: suspend () -> String) {
        viewModelScope.launch {
            _mensaje.value = withContext(Dispatchers.IO) {
                try {
                    accion()
                } catch (e: ArchivoInvalidoException) {
                    e.message
                } catch (e: IOException) {
                    siFalla
                } catch (e: SecurityException) { // el proveedor del archivo retiró el acceso
                    siFalla
                }
            }
        }
    }

    fun ackMensaje() {
        _mensaje.value = null
    }

    fun limpiarArchivoExportado() {
        _archivoExportado.value = null
    }

    fun limpiarHistorial() {
        viewModelScope.launch {
            gastoRepository.eliminarTodos()
            suscripcionRepository.eliminarRechazos()
            // Sin gastos, los marcadores de alertas ya disparadas no tienen
            // sentido — se limpian para que arranquen de cero.
            preferenciasRepository.limpiarAlertasPresupuestoDisparadas()
            _historialLimpiado.value = true
        }
    }

    fun ackHistorialLimpiado() {
        _historialLimpiado.value = false
    }
}

private const val TAMANIO_MAXIMO = 50 * 1024 * 1024

/** Corta los archivos enormes: si se elige un video por error, no llena la memoria. */
private fun InputStream.leerTexto(): String {
    val contenido = ByteArrayOutputStream()
    val bloque = ByteArray(64 * 1024)
    while (true) {
        val leidos = read(bloque)
        if (leidos == -1) break
        contenido.write(bloque, 0, leidos)
        if (contenido.size() > TAMANIO_MAXIMO) throw ArchivoInvalidoException("El archivo es demasiado grande")
    }
    return contenido.toString("UTF-8")
}
