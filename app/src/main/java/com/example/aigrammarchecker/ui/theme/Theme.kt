package com.example.aigrammarchecker.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = ProofRed,
    onPrimary = PaperCard,
    primaryContainer = Color(0xFFFFDAD9),
    onPrimaryContainer = ProofRedDeep,
    secondary = CorrectGreen,
    onSecondary = PaperCard,
    tertiary = Highlighter,
    background = Paper,
    onBackground = Ink,
    surface = PaperCard,
    onSurface = Ink,
    surfaceVariant = Color(0xFFE7EAE3),
    onSurfaceVariant = InkSoft,
    error = ProofRedDeep,
    errorContainer = Color(0xFFFFDAD7),
    onErrorContainer = Color(0xFF7A1220),
    outline = Color(0xFFC4CBC3)
)

private val DarkColors = darkColorScheme(
    primary = NightRed,
    onPrimary = Color(0xFF3D0A12),
    primaryContainer = Color(0xFF5C1220),
    onPrimaryContainer = Color(0xFFFFB3B8),
    secondary = NightGreen,
    onSecondary = Color(0xFF063826),
    tertiary = NightAmber,
    background = NightPaper,
    onBackground = NightInk,
    surface = NightCard,
    onSurface = NightInk,
    surfaceVariant = Color(0xFF232A31),
    onSurfaceVariant = NightInkSoft,
    error = Color(0xFFFF5468),
    errorContainer = Color(0xFF5C1220),
    onErrorContainer = Color(0xFFFFDAD7),
    outline = Color(0xFF3A424A)
)

@Composable
fun AIGrammarCheckerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),

    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}