package com.ditekmax.subtrack.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ditekmax.subtrack.R

@OptIn(ExperimentalTextApi::class)
val GeologicaFontFamily = FontFamily(
    Font(
        resId = R.font.geologica_variable,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(400),
        ),
    ),
    Font(
        resId = R.font.geologica_variable,
        weight = FontWeight(750),
        variationSettings = FontVariation.Settings(
            FontVariation.weight(750),
        ),
    ),
    Font(
        resId = R.font.geologica_variable,
        weight = FontWeight.ExtraBold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(800),
        ),
    ),
)

val Typography = Typography(
    headlineMedium = TextStyle(
        fontFamily = GeologicaFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = (-1).sp,
    ),
    titleSmall = TextStyle(
        fontFamily = GeologicaFontFamily,
        fontWeight = FontWeight(750),
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = GeologicaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = GeologicaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = GeologicaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp,
    ),
)