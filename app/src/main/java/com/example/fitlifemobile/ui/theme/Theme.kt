package com.example.fitlifemobile.ui.theme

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

private val DarkColorScheme = darkColorScheme(
    primary = FitTealLight,
    onPrimary = Color(0xFF003733),
    primaryContainer = Color(0xFF0D4F49),
    onPrimaryContainer = FitTealContainer,
    secondary = Color(0xFF80CBC4),
    onSecondary = Color(0xFF003733),
    background = FitDarkBackground,
    onBackground = FitDarkTextPrimary,
    surface = FitDarkSurface,
    onSurface = FitDarkTextPrimary,
    surfaceVariant = FitDarkSurfaceVariant,
    onSurfaceVariant = FitDarkTextSecondary,
    error = Color(0xFFFF8A98),
    onError = Color(0xFF4A000E),
    outline = Color(0xFF2E3F3C)
)

private val LightColorScheme = lightColorScheme(
    primary = FitTealPrimary,
    onPrimary = Color.White,
    primaryContainer = FitTealContainer,
    onPrimaryContainer = FitTealOnContainer,
    secondary = FitTealDark,
    onSecondary = Color.White,
    background = FitBackground,
    onBackground = FitTextPrimary,
    surface = FitSurface,
    onSurface = FitTextPrimary,
    surfaceVariant = FitSurfaceVariant,
    onSurfaceVariant = FitTextSecondary,
    error = FitError,
    onError = Color.White,
    errorContainer = FitErrorContainer,
    onErrorContainer = Color(0xFF7F1D1D),
    outline = FitOutline
)

@Composable
fun FitLifeMobileTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dimatikan agar warna brand FitLife Teal selalu tampil konsisten
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}