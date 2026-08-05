package com.example.aigrammarchecker.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp




val DisplaySerif = FontFamily.Serif
val BodySans = FontFamily.SansSerif
val LabelMono = FontFamily.Monospace

val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = DisplaySerif, fontWeight = FontWeight.Black,
        fontSize = 40.sp, lineHeight = 44.sp, letterSpacing = (-0.5).sp
    ),
    displaySmall = TextStyle(
        fontFamily = DisplaySerif, fontWeight = FontWeight.Bold,
        fontSize = 30.sp, lineHeight = 34.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp, lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = BodySans, fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp, lineHeight = 26.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = BodySans, fontWeight = FontWeight.Normal,
        fontSize = 16.sp, lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = BodySans, fontWeight = FontWeight.Normal,
        fontSize = 14.sp, lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = LabelMono, fontWeight = FontWeight.Medium,
        fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 1.2.sp
    ),
    labelSmall = TextStyle(
        fontFamily = LabelMono, fontWeight = FontWeight.Normal,
        fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 1.sp
    )
)