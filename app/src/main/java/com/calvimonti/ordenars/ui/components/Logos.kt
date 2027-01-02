package com.calvimonti.ordenars.ui.components

import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.calvimonti.ordenars.R
import com.calvimonti.ordenars.domain.model.Categoria
import com.calvimonti.ordenars.domain.model.Comercio
import com.calvimonti.ordenars.domain.model.EFECTIVO
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.OTROS_MEDIOS
import com.calvimonti.ordenars.ui.theme.FondoCard
import com.calvimonti.ordenars.ui.theme.TextoPrimario
import com.calvimonti.ordenars.ui.theme.TextoSecundario

// Por nombre, que es lo que guarda cada gasto.
private val LOGOS_DE_BILLETERAS = mapOf(
    "Personal Pay" to R.drawable.billetera_personalpay,
    "Naranja X" to R.drawable.billetera_naranjax,
    "Mercado Pago" to R.drawable.billetera_mercadopago,
    "Santander" to R.drawable.billetera_santander,
    "BBVA" to R.drawable.billetera_bbva,
    "Galicia" to R.drawable.billetera_galicia,
    "Banco Nación" to R.drawable.billetera_bna,
    "Cuenta DNI" to R.drawable.billetera_cuentadni,
    "Ualá" to R.drawable.billetera_uala,
    "Brubank" to R.drawable.billetera_brubank,
    "MODO" to R.drawable.billetera_modo,
    "Lemon Cash" to R.drawable.billetera_lemon,
    "Belo" to R.drawable.billetera_belo,
    "Bitso" to R.drawable.billetera_bitso,
    "Binance" to R.drawable.billetera_binance,
    "ARQ" to R.drawable.billetera_arq,
    "Dukascopy" to R.drawable.billetera_dukascopy,
    "AZCoiner" to R.drawable.billetera_azcoiner,
    "AstroPay" to R.drawable.billetera_astropay,
    "Global66" to R.drawable.billetera_global66,
    "Wise" to R.drawable.billetera_wise,
    "Samsung Pay" to R.drawable.billetera_samsungpay,
    "SUBE" to R.drawable.billetera_sube
)

/** null para una billetera que ya no está en la lista o la de prueba. */
@DrawableRes
internal fun logoDeBilletera(nombre: String): Int? = LOGOS_DE_BILLETERAS[nombre]

/** Siempre al lado del nombre de la billetera, así que no lo repite para TalkBack. */
@Composable
fun LogoBilletera(nombre: String, tamano: Dp) {
    val logo = logoDeBilletera(nombre)
    if (logo != null) {
        Image(
            painter = painterResource(logo),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(tamano).clip(RoundedCornerShape(percent = 25))
        )
    } else if (nombre in OTROS_MEDIOS) {
        Icon(
            imageVector = if (nombre == EFECTIVO) Iconos.Efectivo else Iconos.Tarjeta,
            contentDescription = null,
            tint = TextoSecundario,
            modifier = Modifier.size(tamano)
        )
    }
}

internal fun tieneLogo(nombre: String): Boolean = logoDeBilletera(nombre) != null || nombre in OTROS_MEDIOS

private val FORMA_DE_ICONO = RoundedCornerShape(percent = 30)

// Para que un logo blanco no se pierda en el tema claro, ni uno negro en el oscuro.
private val BORDE_DE_LOGO = Color(0x33888888)

/** El logo que eligió el usuario, el que trae la app ([incluido]) o el ícono de la categoría. */
@Composable
fun IconoDeGasto(
    logo: ByteArray?,
    @DrawableRes incluido: Int?,
    categoria: Categoria?,
    tamano: Dp = 40.dp,
    fondo: Color = FondoCard
) {
    val imagen = remember(logo) {
        logo?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }?.asImageBitmap()
    }
    if (imagen != null) {
        // El logo se guarda preparado para un círculo (ver PrepararLogo).
        Image(
            bitmap = imagen,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(tamano).clip(CircleShape)
        )
        return
    }
    if (incluido != null) {
        Image(
            painter = painterResource(incluido),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(tamano).clip(FORMA_DE_ICONO).border(1.dp, BORDE_DE_LOGO, FORMA_DE_ICONO)
        )
        return
    }
    Box(
        modifier = Modifier
            .size(tamano)
            .clip(FORMA_DE_ICONO)
            .background(fondo),
        contentAlignment = Alignment.Center
    ) {
        IconoCategoria(categoria?.icono ?: "📦", tamano = tamano / 2)
    }
}

/** La billetera con su logo o, si el gasto no la tiene, el nombre de la categoría. */
@Composable
fun BilleteraOCategoria(gasto: Gasto) {
    val billetera = gasto.nombreBilletera
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (tieneLogo(billetera)) LogoBilletera(billetera, 16.dp)
        Text(
            text = billetera.ifBlank { gasto.categoria },
            style = MaterialTheme.typography.bodySmall,
            color = TextoSecundario,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (gasto.suscripcion) EtiquetaSuscripcion()
    }
}

@Composable
private fun EtiquetaSuscripcion() {
    Row(
        modifier = Modifier.padding(start = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(Iconos.Suscripcion, contentDescription = null, tint = TextoPrimario, modifier = Modifier.size(14.dp))
        Text(
            "Suscripción",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = TextoPrimario,
            maxLines = 1
        )
    }
}

/** Una fila de las listas de gastos, igual en Inicio y en Historial. */
@Composable
fun FilaGasto(
    gasto: Gasto,
    nombre: String,
    comercio: Comercio?,
    categoria: Categoria?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        val incluido = remember(gasto, comercio) { logoIncluidoDe(gasto, comercio) }
        IconoDeGasto(logo = comercio?.logo, incluido = incluido, categoria = categoria)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                nombre,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = TextoPrimario,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            BilleteraOCategoria(gasto)
        }
        MontoText(formatearMonto(gasto.monto, gasto.moneda))
    }
}
