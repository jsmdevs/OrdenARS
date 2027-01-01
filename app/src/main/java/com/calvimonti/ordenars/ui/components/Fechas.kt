package com.calvimonti.ordenars.ui.components

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import com.calvimonti.ordenars.ui.theme.Primario
import com.calvimonti.ordenars.ui.theme.TextoSecundario
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.abs

private val ESPANOL = Locale("es", "AR")
private val MES_CORTO = DateTimeFormatter.ofPattern("MMM", ESPANOL)
private val DIA_Y_MES = DateTimeFormatter.ofPattern("d 'de' MMMM", ESPANOL)
private val FECHA_LARGA = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", ESPANOL)
private val MES = DateTimeFormatter.ofPattern("MMMM", ESPANOL)

/** "8 feb", o "5 ene 2028" si no es de este año. */
fun fechaCorta(dia: LocalDate, hoy: LocalDate): String {
    val mes = MES_CORTO.format(dia).removeSuffix(".") // según la versión de Android viene con punto
    return "${dia.dayOfMonth} $mes" + if (dia.year == hoy.year) "" else " ${dia.year}"
}

/** "8 de agosto de 2026" */
fun fechaLarga(dia: LocalDate): String = FECHA_LARGA.format(dia)

/** "8 de agosto", con el año si no es este. */
fun fechaLarga(dia: LocalDate, hoy: LocalDate): String =
    if (dia.year == hoy.year) DIA_Y_MES.format(dia) else fechaLarga(dia)

/** "8 de diciembre", con el año si pasó más de uno. */
fun fechaPasada(dia: LocalDate, hoy: LocalDate): String =
    if (dia > hoy.minusYears(1)) DIA_Y_MES.format(dia) else fechaLarga(dia)

/** "diciembre", o "diciembre de 2025" si pasó más de un año. */
fun nombreDelMes(dia: LocalDate, hoy: LocalDate): String =
    MES.format(dia) + if (dia > hoy.minusYears(1)) "" else " de ${dia.year}"

/** "hoy", "mañana", "en 11 días", "en 11 meses", "hace 2 días" */
fun cuantoFalta(dia: LocalDate, hoy: LocalDate): String {
    val dias = ChronoUnit.DAYS.between(hoy, dia)
    val meses = ChronoUnit.MONTHS.between(hoy, dia)
    return when {
        dias == 0L -> "hoy"
        dias == 1L -> "mañana"
        dias == -1L -> "ayer"
        dias < 0 -> "hace ${abs(dias)} días"
        meses < 2 -> "en $dias días"
        else -> "en $meses meses"
    }
}

/** El calendario para elegir un día, hasta [hasta] inclusive. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogoDeFecha(
    elegida: LocalDate,
    onElegir: (LocalDate) -> Unit,
    onCerrar: () -> Unit,
    hasta: LocalDate? = null
) {
    // El DatePicker trabaja con la medianoche UTC del día: pasarle un instante local corre la fecha.
    val estado = rememberDatePickerState(
        initialSelectedDateMillis = elegida.aUtc(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = hasta == null || utcTimeMillis <= hasta.aUtc()
            override fun isSelectableYear(year: Int) = hasta == null || year <= hasta.year
        }
    )
    DatePickerDialog(
        onDismissRequest = onCerrar,
        confirmButton = {
            TextButton(onClick = {
                estado.selectedDateMillis?.let {
                    onElegir(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                }
                onCerrar()
            }) { Text("Aceptar", color = Primario) }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar", color = TextoSecundario) } }
    ) {
        DatePicker(state = estado)
    }
}

private fun LocalDate.aUtc(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
