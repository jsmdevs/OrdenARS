package com.calvimonti.ordenars.ui.navigation

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.calvimonti.ordenars.ui.components.Iconos
import com.calvimonti.ordenars.ui.theme.BorderSutil
import com.calvimonti.ordenars.ui.theme.FondoPrincipal
import com.calvimonti.ordenars.ui.theme.Primario
import com.calvimonti.ordenars.ui.theme.SobrePrimario
import com.calvimonti.ordenars.ui.theme.TextoPrimario
import com.calvimonti.ordenars.ui.theme.TextoSecundario

/** Rutas que se van a conectar al NavGraph (Prompt 6). */
object RutasOrdenARS {
    const val ONBOARDING = "onboarding"
    const val DASHBOARD = "dashboard"
    const val CATEGORIAS = "categorias"
    const val HISTORIAL = "historial"

    /** Con un tipo de consumo, abre los de ese tipo de este mes. */
    const val HISTORIAL_RUTA = "$HISTORIAL?suscripcion={suscripcion}"
    fun historialDelMes(suscripcion: Boolean): String = "$HISTORIAL?suscripcion=$suscripcion"

    const val AGREGAR = "agregar"
    const val PRESUPUESTO = "presupuesto"

    /** Con una categoría, abre directamente su presupuesto. */
    const val PRESUPUESTO_RUTA = "$PRESUPUESTO?categoria={categoria}"
    fun presupuestoDe(categoria: String): String = "$PRESUPUESTO?categoria=${Uri.encode(categoria)}"

    const val CONFIGURACION = "configuracion"
    const val BILLETERAS = "billeteras"
    const val ESTADISTICAS = "estadisticas"
    const val SUSCRIPCIONES = "suscripciones"

    /** El detalle de una, por su clave (ver claveDeConsumo). */
    const val SUSCRIPCION_RUTA = "suscripcion?clave={clave}"
    fun suscripcion(clave: String): String = "suscripcion?clave=${Uri.encode(clave)}"

    /**
     * Patrón real de la ruta "agregar" en el NavGraph — con descripción y
     * categoría opcionales para precargar el formulario cuando se entra
     * desde la notificación de "compra detectada sin monto" (ver
     * [com.calvimonti.ordenars.service.NotificadorCompraDetectada]).
     * Navegar a [AGREGAR] a secas sigue funcionando: los argumentos son
     * opcionales y quedan en null.
     */
    const val AGREGAR_RUTA = "$AGREGAR?descripcion={descripcion}&categoria={categoria}"

    /**
     * Detalle de un gasto (se llega tocando una fila del Historial). El id
     * del gasto va en la ruta; [detalleGasto] arma la ruta concreta.
     */
    const val DETALLE_GASTO = "detalle_gasto"
    const val DETALLE_GASTO_RUTA = "$DETALLE_GASTO/{gastoId}"
    fun detalleGasto(gastoId: Long): String = "$DETALLE_GASTO/$gastoId"
}

@Composable
fun OrdenARSBottomBar(
    rutaActual: String,
    onNavegar: (String) -> Unit
) {
    Column(Modifier.background(FondoPrincipal)) {
        HorizontalDivider(color = BorderSutil, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ItemBottomNav("Inicio", Iconos.Inicio, rutaActual == RutasOrdenARS.DASHBOARD) {
                onNavegar(RutasOrdenARS.DASHBOARD)
            }
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Primario)
                    .clickable(role = Role.Button) { onNavegar(RutasOrdenARS.AGREGAR) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Iconos.Agregar, contentDescription = "Agregar gasto", tint = SobrePrimario)
            }
            ItemBottomNav("Historial", Iconos.Historial, rutaActual == RutasOrdenARS.HISTORIAL) {
                onNavegar(RutasOrdenARS.HISTORIAL)
            }
        }
    }
}

@Composable
private fun ItemBottomNav(texto: String, icono: ImageVector, seleccionado: Boolean, onClick: () -> Unit) {
    val color = if (seleccionado) TextoPrimario else TextoSecundario
    Column(
        modifier = Modifier
            .widthIn(min = 96.dp)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .selectable(selected = seleccionado, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
    ) {
        Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
        Text(
            texto,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (seleccionado) FontWeight.SemiBold else FontWeight.Normal,
            color = color
        )
    }
}
