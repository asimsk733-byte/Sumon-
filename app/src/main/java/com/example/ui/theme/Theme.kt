package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BentoColorScheme = lightColorScheme(
    primary = BentoPrimary,
    onPrimary = BentoOnPrimary,
    secondary = BentoContainerTeal,
    onSecondary = BentoOnContainerTeal,
    background = BentoBg,
    onBackground = BentoTextDark,
    surface = BentoSurface,
    onSurface = BentoTextDark,
    tertiary = BentoContainerBlue,
    onTertiary = BentoOnContainerBlue,
    error = SystemRed,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Bento Grid theme defines a clean light/soft slate structure by default
    MaterialTheme(
        colorScheme = BentoColorScheme,
        typography = Typography,
        content = content
    )
}
