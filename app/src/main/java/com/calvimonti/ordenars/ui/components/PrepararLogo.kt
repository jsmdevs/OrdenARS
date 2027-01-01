package com.calvimonti.ordenars.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import android.os.Build
import java.io.ByteArrayOutputStream
import java.io.IOException
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val LADO = 192

/**
 * Convierte la imagen elegida en un cuadrado chico para guardar en la base, o
 * devuelve null si no se puede leer. El fondo es blanco porque muchos logos son
 * transparentes con letras negras, que no se verían sobre el fondo de la app.
 */
suspend fun prepararLogo(contexto: Context, uri: Uri): ByteArray? = withContext(Dispatchers.IO) {
    try {
        leerAchicada(contexto, uri)?.let(::armarLogo)
    } catch (e: IOException) {
        null
    } catch (e: SecurityException) { // la galería retiró el acceso
        null
    }
}

// Achica al leer: una foto entera de la cámara ocuparía decenas de MB.
private fun leerAchicada(contexto: Context, uri: Uri): Bitmap? {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        return ImageDecoder.decodeBitmap(ImageDecoder.createSource(contexto.contentResolver, uri)) { lector, info, _ ->
            lector.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            lector.setTargetSampleSize(reduccion(info.size.width, info.size.height))
        }
    }
    fun leer(opciones: BitmapFactory.Options) = contexto.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, opciones)
    }
    val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    leer(medidas)
    return leer(BitmapFactory.Options().apply { inSampleSize = reduccion(medidas.outWidth, medidas.outHeight) })
}

private fun reduccion(ancho: Int, alto: Int): Int = max(1, min(ancho, alto) / (LADO * 2))

internal fun armarLogo(original: Bitmap): ByteArray {
    val escala = escalaDelLogo(original.width, original.height)
    val ancho = original.width * escala
    val alto = original.height * escala
    val cuadrado = Bitmap.createBitmap(LADO, LADO, Bitmap.Config.ARGB_8888)
    Canvas(cuadrado).apply {
        drawColor(Color.WHITE)
        val x = (LADO - ancho) / 2
        val y = (LADO - alto) / 2
        drawBitmap(original, null, RectF(x, y, x + ancho, y + alto), Paint(Paint.FILTER_BITMAP_FLAG))
    }
    return ByteArrayOutputStream().also { cuadrado.compress(Bitmap.CompressFormat.JPEG, 92, it) }.toByteArray()
}

/** Casi cuadrada: llena el círculo. Alargada: entra completa, sin cortar las puntas. */
internal fun escalaDelLogo(ancho: Int, alto: Int): Float {
    val corto = min(ancho, alto).toFloat()
    return if (max(ancho, alto) <= corto * 1.1f) LADO / corto else LADO / hypot(ancho.toFloat(), alto.toFloat())
}
