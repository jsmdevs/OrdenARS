package com.calvimonti.ordenars.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.calvimonti.ordenars.R

@OptIn(ExperimentalTextApi::class)
private fun pesoInter(peso: Int) = Font(
    resId = R.font.inter,
    weight = FontWeight(peso),
    variationSettings = FontVariation.Settings(FontVariation.weight(peso))
)

val Inter = FontFamily(
    pesoInter(400),
    pesoInter(500),
    pesoInter(600),
    pesoInter(700),
)

private fun androidx.compose.ui.text.TextStyle.conInter() = copy(fontFamily = Inter)

private val base = Typography()

val Typography = Typography(
    displayLarge = base.displayLarge.copy(
        fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 52.sp, lineHeight = 58.sp, letterSpacing = (-2).sp
    ),
    displayMedium = base.displayMedium.copy(
        fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 42.sp, lineHeight = 48.sp, letterSpacing = (-1.5).sp
    ),
    displaySmall = base.displaySmall.copy(
        fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 34.sp, lineHeight = 40.sp, letterSpacing = (-1).sp
    ),
    headlineLarge = base.headlineLarge.copy(
        fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 36.sp, letterSpacing = (-0.5).sp
    ),
    headlineMedium = base.headlineMedium.copy(
        fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 28.sp
    ),
    headlineSmall = base.headlineSmall.copy(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 20.sp),
    titleLarge = base.titleLarge.conInter(),
    titleMedium = base.titleMedium.copy(fontFamily = Inter, fontSize = 17.sp, letterSpacing = 0.sp),
    titleSmall = base.titleSmall.conInter(),
    bodyLarge = base.bodyLarge.copy(fontFamily = Inter, fontSize = 16.sp, lineHeight = 22.sp, letterSpacing = 0.sp),
    bodyMedium = base.bodyMedium.copy(fontFamily = Inter, letterSpacing = 0.sp),
    bodySmall = base.bodySmall.copy(fontFamily = Inter, fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.sp),
    labelLarge = base.labelLarge.copy(fontFamily = Inter, letterSpacing = 0.sp),
    labelMedium = base.labelMedium.copy(
        fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.sp
    ),
    labelSmall = base.labelSmall.conInter(),
)
