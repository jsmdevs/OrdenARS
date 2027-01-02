package com.calvimonti.ordenars.ui.screens.configuracion

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calvimonti.ordenars.ui.components.LogoConsumos
import com.calvimonti.ordenars.domain.model.Tema
import com.calvimonti.ordenars.ui.components.EncabezadoPantalla
import com.calvimonti.ordenars.ui.components.Etiqueta
import com.calvimonti.ordenars.ui.components.Iconos
import com.calvimonti.ordenars.ui.components.coloresDeCampo
import com.calvimonti.ordenars.ui.components.coloresDeSwitch
import com.calvimonti.ordenars.ui.navigation.RutasOrdenARS
import com.calvimonti.ordenars.ui.theme.Advertencia
import com.calvimonti.ordenars.ui.theme.Alerta
import com.calvimonti.ordenars.ui.theme.FondoPrincipal
import com.calvimonti.ordenars.ui.theme.Primario
import com.calvimonti.ordenars.ui.theme.TextoPrimario
import com.calvimonti.ordenars.ui.theme.TextoSecundario
import java.time.LocalDate

@Composable
fun ConfiguracionScreen(
    modifier: Modifier = Modifier,
    onVolver: () -> Unit = {},
    onNavegar: (String) -> Unit = {},
    viewModel: ConfiguracionViewModel = hiltViewModel()
) {
    val contexto = LocalContext.current
    val notificacionesHabilitadas by viewModel.notificacionesHabilitadas.collectAsStateWithLifecycle()
    val tema by viewModel.tema.collectAsStateWithLifecycle()
    val nombrePropio by viewModel.nombrePropio.collectAsStateWithLifecycle()
    val archivoExportado by viewModel.archivoExportado.collectAsStateWithLifecycle()
    val historialLimpiado by viewModel.historialLimpiado.collectAsStateWithLifecycle()

    val mensaje by viewModel.mensaje.collectAsStateWithLifecycle()

    val lanzadorExportarCopia = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let(viewModel::exportarCopia) }
    val lanzadorImportarCopia = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(viewModel::importarCopia) }

    var mostrarDialogoNombre by rememberSaveable { mutableStateOf(false) }
    var mostrarDialogoImportar by remember { mutableStateOf(false) }
    var mostrarDialogoLimpiar by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    // El permiso de notificaciones se otorga en Ajustes del sistema, fuera de
    // la app — cuando el usuario vuelve, hay que releerlo (ON_RESUME).
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.actualizarPermisoNotificaciones()
    }

    LaunchedEffect(archivoExportado) {
        val uri = archivoExportado ?: return@LaunchedEffect
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        contexto.startActivity(Intent.createChooser(intent, "Exportar gastos"))
        viewModel.limpiarArchivoExportado()
    }

    LaunchedEffect(mensaje) {
        mensaje?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.ackMensaje()
        }
    }

    LaunchedEffect(historialLimpiado) {
        if (historialLimpiado) {
            snackbarHostState.showSnackbar("Se borró todo el historial de gastos")
            viewModel.ackHistorialLimpiado()
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = FondoPrincipal,
        topBar = { EncabezadoPantalla("Configuración", onVolver) },
        snackbarHost = { SnackbarHost(snackbarHostState) { Snackbar(it) } }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 24.dp)
        ) {
            item {
                TituloSeccion("Tema")
                Column(modifier = Modifier.selectableGroup()) {
                    Tema.entries.forEach { opcion ->
                        FilaTema(opcion.titulo, elegido = opcion == tema, onClick = { viewModel.setTema(opcion) })
                    }
                }
            }

            item {
                TituloSeccion("Avisos")
                FilaDeteccionAutomatica(
                    habilitada = notificacionesHabilitadas,
                    onAbrirAjustes = {
                        contexto.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                    }
                )
                FilaAvisosDePresupuesto()
            }

            item {
                TituloSeccion("Tus datos")
                FilaNavegable("Tu nombre completo", onClick = { mostrarDialogoNombre = true })
                FilaNavegable("Billeteras", onClick = { onNavegar(RutasOrdenARS.BILLETERAS) })
                FilaNavegable("Categorías", onClick = { onNavegar(RutasOrdenARS.CATEGORIAS) })
                FilaNavegable("Presupuestos", onClick = { onNavegar(RutasOrdenARS.PRESUPUESTO) })
            }

            item {
                TituloSeccion("Copia e historial")
                FilaNavegable(
                    "Guardar copia de seguridad",
                    onClick = { lanzadorExportarCopia.launch("consumos_copia_${LocalDate.now()}.json") },
                    subtitulo = "Un archivo sin cifrar con todos tus datos: guardalo en un lugar privado"
                )
                FilaNavegable("Importar copia", onClick = { mostrarDialogoImportar = true })
                FilaNavegable("Exportar gastos a CSV", onClick = viewModel::exportarCsv)
                FilaNavegable("Limpiar historial", onClick = { mostrarDialogoLimpiar = true }, color = Alerta)
            }

            seccionEjemplos(snackbarHostState)

            item { Version() }
        }
    }

    val nombreGuardado = nombrePropio
    if (mostrarDialogoNombre && nombreGuardado != null) {
        DialogoNombre(
            nombreGuardado = nombreGuardado,
            onGuardar = {
                viewModel.setNombrePropio(it)
                mostrarDialogoNombre = false
            },
            onCancelar = { mostrarDialogoNombre = false }
        )
    }

    if (mostrarDialogoImportar) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoImportar = false },
            title = { Text("Importar copia") },
            text = {
                Text(
                    "Elegí una copia de seguridad o un CSV exportado desde Consumos. Se suman los gastos que falten, " +
                        "sin duplicar. Si es una copia, sus categorías, presupuestos, comercios y configuración reemplazan a los actuales."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    mostrarDialogoImportar = false
                    // Sin filtrar por tipo: cada app de archivos etiqueta distinto los JSON y CSV.
                    lanzadorImportarCopia.launch(arrayOf("*/*"))
                }) {
                    Text("Elegir archivo")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoImportar = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (mostrarDialogoLimpiar) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoLimpiar = false },
            title = { Text("¿Borrar todo el historial?") },
            text = { Text("Se van a eliminar todos los gastos guardados, tanto manuales como detectados automáticamente. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.limpiarHistorial()
                    mostrarDialogoLimpiar = false
                }) {
                    Text("Borrar", color = Alerta)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoLimpiar = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
internal fun TituloSeccion(texto: String) {
    Etiqueta(texto, Modifier.padding(top = 18.dp, bottom = 2.dp).semantics { heading() })
}

@Composable
private fun FilaTema(titulo: String, elegido: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .selectable(selected = elegido, role = Role.RadioButton, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            titulo,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = TextoPrimario,
            modifier = Modifier.weight(1f)
        )
        RadioButton(
            selected = elegido,
            onClick = null,
            colors = RadioButtonDefaults.colors(selectedColor = Primario, unselectedColor = TextoSecundario)
        )
    }
}

/** Ninguno de los dos permisos se puede cambiar desde la app: tocar la fila lleva a donde se cambian. */
@Composable
private fun FilaDePermiso(titulo: String, descripcion: String, habilitado: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clip(RoundedCornerShape(8.dp))
            .toggleable(value = habilitado, role = Role.Switch, onValueChange = { onClick() }),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                titulo,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = TextoPrimario
            )
            Text(
                if (habilitado) descripcion else "Desactivado: tocá para dar el permiso",
                style = MaterialTheme.typography.bodySmall,
                color = if (habilitado) TextoSecundario else Advertencia
            )
        }
        Switch(checked = habilitado, onCheckedChange = null, colors = coloresDeSwitch())
    }
}

@Composable
private fun FilaDeteccionAutomatica(habilitada: Boolean, onAbrirAjustes: () -> Unit) {
    FilaDePermiso("Detección automática", "Lee los avisos de tus billeteras", habilitada, onAbrirAjustes)
}

// Antes de Android 13 (API 33) las apps podían mostrar notificaciones sin
// pedir nada — a partir de ahí es un permiso runtime más, como la cámara o
// la ubicación. Por eso el chequeo siempre da "true" en versiones viejas.
private fun tienePermisoNotificaciones(contexto: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    return ContextCompat.checkSelfPermission(
        contexto,
        Manifest.permission.POST_NOTIFICATIONS
    ) == PackageManager.PERMISSION_GRANTED
}

@Composable
private fun FilaAvisosDePresupuesto() {
    val contexto = LocalContext.current
    val actividad = contexto as? Activity
    var habilitado by remember { mutableStateOf(tienePermisoNotificaciones(contexto)) }

    fun abrirAjustes() {
        contexto.startActivity(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, contexto.packageName)
        )
    }

    val lanzadorPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        habilitado = concedido
        // Si ya lo rechazó antes, Android ni muestra el pedido: solo queda Ajustes.
        val puedeVolverAPedir = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && actividad != null &&
            ActivityCompat.shouldShowRequestPermissionRationale(actividad, Manifest.permission.POST_NOTIFICATIONS)
        if (!concedido && !puedeVolverAPedir) abrirAjustes()
    }

    // Si el usuario lo activa/desactiva desde Ajustes y vuelve a la app, hay
    // que releer el estado real — mismo patrón que el permiso de arriba.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        habilitado = tienePermisoNotificaciones(contexto)
    }

    FilaDePermiso("Avisos de presupuesto", "Al 80% y al 100% del límite", habilitado) {
        if (!habilitado && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            lanzadorPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            abrirAjustes()
        }
    }
}

@Composable
private fun DialogoNombre(nombreGuardado: String, onGuardar: (String) -> Unit, onCancelar: () -> Unit) {
    var nombre by rememberSaveable { mutableStateOf(nombreGuardado) }
    AlertDialog(
        onDismissRequest = onCancelar,
        containerColor = FondoPrincipal,
        title = { Text("Tu nombre completo") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Como aparece en los avisos de tu banco. Las transferencias a tu nombre no se cuentan como gasto.")
                TextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Tu nombre completo" },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    colors = coloresDeCampo()
                )
            }
        },
        confirmButton = { TextButton(onClick = { onGuardar(nombre.trim()) }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}

@Composable
internal fun FilaNavegable(
    titulo: String,
    onClick: () -> Unit,
    subtitulo: String? = null,
    color: Color = TextoPrimario
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = color)
            if (subtitulo != null) {
                Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
            }
        }
        Icon(Iconos.Siguiente, contentDescription = null, tint = TextoSecundario, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun Version() {
    val contexto = LocalContext.current
    val version = remember { contexto.packageManager.getPackageInfo(contexto.packageName, 0).versionName }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 24.dp)
    ) {
        LogoConsumos(20.dp)
        Text("Consumos v$version", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
    }
}
