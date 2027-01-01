package com.calvimonti.ordenars.ui.screens.detalle

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.calvimonti.ordenars.domain.model.Categoria
import com.calvimonti.ordenars.ui.components.GradientButton
import com.calvimonti.ordenars.ui.components.IconoDeGasto
import com.calvimonti.ordenars.ui.components.prepararLogo
import com.calvimonti.ordenars.ui.theme.Alerta
import com.calvimonti.ordenars.ui.theme.FondoCard
import com.calvimonti.ordenars.ui.theme.FondoSecundario
import com.calvimonti.ordenars.ui.theme.TextoPrimario
import com.calvimonti.ordenars.ui.theme.TextoSecundario
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EditorComercio(
    nombreActual: String,
    logoActual: ByteArray?,
    categoria: Categoria?,
    valeParaTodos: Boolean,
    onGuardar: (String, ByteArray?) -> Unit,
    onCancelar: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onCancelar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = FondoCard
    ) {
        ContenidoEditorComercio(nombreActual, logoActual, categoria, valeParaTodos, onGuardar)
    }
}

@Composable
internal fun ContenidoEditorComercio(
    nombreActual: String,
    logoActual: ByteArray?,
    categoria: Categoria?,
    valeParaTodos: Boolean,
    onGuardar: (String, ByteArray?) -> Unit
) {
    val contexto = LocalContext.current
    val alcance = rememberCoroutineScope()
    // Saveable: Android puede cerrar la pantalla mientras se elige la imagen.
    var nombre by rememberSaveable { mutableStateOf(nombreActual) }
    var logo by rememberSaveable { mutableStateOf(logoActual) }
    var fallo by rememberSaveable { mutableStateOf(false) }

    // El selector del sistema entrega solo la imagen elegida: no pide permiso para ver la galería.
    val selector = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            alcance.launch {
                val preparado = prepararLogo(contexto, uri)
                fallo = preparado == null
                if (preparado != null) logo = preparado
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Comercio",
            style = MaterialTheme.typography.titleLarge,
            color = TextoPrimario,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        IconoDeGasto(logo = logo, categoria = categoria, tamano = 88.dp)
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                selector.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = FondoSecundario, contentColor = TextoPrimario)
        ) {
            Text("Elegir logo de la galería")
        }
        if (fallo) {
            Spacer(Modifier.height(8.dp))
            Text("No se pudo leer esa imagen", style = MaterialTheme.typography.bodySmall, color = Alerta)
        }
        if (logo != null) {
            TextButton(onClick = { logo = null }) { Text("Quitar logo", color = Alerta) }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Nombre") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextoPrimario,
                unfocusedTextColor = TextoPrimario
            )
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = if (valeParaTodos) {
                "Se usa en todos los consumos de este comercio, también en los anteriores."
            } else {
                "Este consumo no dice en qué comercio fue: el nombre queda solo en él."
            } + " El logo queda en tu teléfono y entra en la copia de seguridad.",
            style = MaterialTheme.typography.bodySmall,
            color = TextoSecundario
        )
        Spacer(Modifier.height(16.dp))
        GradientButton(
            texto = "Guardar",
            onClick = { onGuardar(nombre, logo) },
            modifier = Modifier.fillMaxWidth(),
            habilitado = nombre.isNotBlank()
        )
    }
}
