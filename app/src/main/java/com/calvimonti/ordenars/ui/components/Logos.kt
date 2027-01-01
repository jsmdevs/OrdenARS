package com.calvimonti.ordenars.ui.components

import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.calvimonti.ordenars.R
import com.calvimonti.ordenars.domain.model.Categoria
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.ui.theme.FondoSecundario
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
    val logo = logoDeBilletera(nombre) ?: return
    Image(
        painter = painterResource(logo),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(tamano).clip(RoundedCornerShape(percent = 25))
    )
}

/** El logo del comercio o, si no tiene, el ícono de la categoría. */
@Composable
fun IconoDeGasto(logo: ByteArray?, categoria: Categoria?, tamano: Dp = 40.dp) {
    val imagen = remember(logo) {
        logo?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }?.asImageBitmap()
    }
    if (imagen != null) {
        Image(
            bitmap = imagen,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(tamano).clip(CircleShape)
        )
        return
    }
    Box(
        modifier = Modifier
            .size(tamano)
            .clip(CircleShape)
            .background(categoria?.color?.let { Color(android.graphics.Color.parseColor(it)) } ?: FondoSecundario),
        contentAlignment = Alignment.Center
    ) {
        Text(categoria?.icono ?: "📦", fontSize = with(LocalDensity.current) { (tamano * 0.45f).toSp() })
    }
}

/** "🎮 Entretenimiento · AstroPay", con el logo de la billetera. */
@Composable
fun CategoriaYBilletera(gasto: Gasto, categoria: Categoria?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        val conBilletera = gasto.nombreBilletera.isNotBlank()
        Text(
            text = "${categoria?.icono ?: "📦"} ${gasto.categoria}" + if (conBilletera) " · " else "",
            style = MaterialTheme.typography.bodySmall,
            color = TextoSecundario,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (conBilletera) {
            if (logoDeBilletera(gasto.nombreBilletera) != null) {
                LogoBilletera(gasto.nombreBilletera, 16.dp)
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = gasto.nombreBilletera,
                style = MaterialTheme.typography.bodySmall,
                color = TextoSecundario,
                maxLines = 1
            )
        }
    }
}
