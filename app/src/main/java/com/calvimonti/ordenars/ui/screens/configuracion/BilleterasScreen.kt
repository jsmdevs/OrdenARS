package com.calvimonti.ordenars.ui.screens.configuracion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calvimonti.ordenars.service.OrdenARSNotificationListener.Companion.BILLETERAS_CONOCIDAS
import com.calvimonti.ordenars.ui.components.EncabezadoPantalla
import com.calvimonti.ordenars.ui.components.LogoBilletera
import com.calvimonti.ordenars.ui.components.coloresDeSwitch
import com.calvimonti.ordenars.ui.theme.FondoPrincipal
import com.calvimonti.ordenars.ui.theme.TextoPrimario
import com.calvimonti.ordenars.ui.theme.TextoSecundario

@Composable
fun BilleterasScreen(
    modifier: Modifier = Modifier,
    onVolver: () -> Unit = {},
    viewModel: ConfiguracionViewModel = hiltViewModel()
) {
    val deshabilitadas by viewModel.billeterasDeshabilitadas.collectAsStateWithLifecycle()
    Scaffold(
        modifier = modifier,
        containerColor = FondoPrincipal,
        topBar = { EncabezadoPantalla("Billeteras", onVolver) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
        ) {
            item {
                Text(
                    "Los gastos se registran solo con los avisos de las que están activadas.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            items(BILLETERAS_CONOCIDAS.entries.toList(), key = { it.key }) { (paquete, nombre) ->
                val habilitada = paquete !in deshabilitadas
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp)
                        .toggleable(
                            value = habilitada,
                            role = Role.Switch,
                            onValueChange = { viewModel.setBilleteraHabilitada(paquete, it) }
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    LogoBilletera(nombre, 36.dp)
                    Text(
                        nombre,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = TextoPrimario,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(checked = habilitada, onCheckedChange = null, colors = coloresDeSwitch())
                }
            }
        }
    }
}
