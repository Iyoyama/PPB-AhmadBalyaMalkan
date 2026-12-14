package com.example.studentmanager.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Palet Nvidia: hijau khas #76B900 dengan hitam dan abu-abu gelap
val NvidiaGreen = Color(0xFF76B900)
val NvidiaBlack = Color(0xFF000000)

private val NvidiaLightScheme = lightColorScheme(
    primary = NvidiaGreen,
    onPrimary = NvidiaBlack,
    primaryContainer = Color(0xFFD9F59B),
    onPrimaryContainer = Color(0xFF1B2E00),
    secondary = Color(0xFF4D4D4D),
    onSecondary = Color.White,
    background = Color(0xFFF5F5F5),
    onBackground = Color(0xFF1A1A1A),
    surface = Color.White,
    onSurface = Color(0xFF1A1A1A),
    surfaceVariant = Color(0xFFE6E6E6),
    onSurfaceVariant = Color(0xFF4D4D4D),
    surfaceContainerHighest = Color(0xFFE9E9E9),
    outline = Color(0xFF8C8C8C),
    error = Color(0xFFBA1A1A)
)

private val NvidiaDarkScheme = darkColorScheme(
    primary = NvidiaGreen,
    onPrimary = NvidiaBlack,
    primaryContainer = Color(0xFF3A5C00),
    onPrimaryContainer = Color(0xFFC8F26A),
    secondary = Color(0xFFB3B3B3),
    onSecondary = NvidiaBlack,
    background = Color(0xFF0B0B0B),
    onBackground = Color(0xFFF2F2F2),
    surface = Color(0xFF121212),
    onSurface = Color(0xFFF2F2F2),
    surfaceVariant = Color(0xFF262626),
    onSurfaceVariant = Color(0xFFC4C4C4),
    surfaceContainerHighest = Color(0xFF262626),
    outline = Color(0xFF6E6E6E),
    error = Color(0xFFFF6B6B)
)

@Composable
fun StudentManagerTheme(
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    // dimatikan agar warna Nvidia tidak ditimpa warna wallpaper (Android 12+)
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val activeScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val appContext = LocalContext.current
            if (useDarkTheme) dynamicDarkColorScheme(appContext) else dynamicLightColorScheme(appContext)
        }
        useDarkTheme -> NvidiaDarkScheme
        else -> NvidiaLightScheme
    }

    val hostView = LocalView.current
    if (!hostView.isInEditMode) {
        SideEffect {
            val hostWindow = (hostView.context as Activity).window
            hostWindow.statusBarColor = activeScheme.primary.toArgb()
            // status bar berwarna hijau terang, jadi ikonnya dibuat gelap di kedua mode
            WindowCompat.getInsetsController(hostWindow, hostView).isAppearanceLightStatusBars = true
        }
    }

    MaterialTheme(
        colorScheme = activeScheme,
        typography = Typography,
        content = content
    )
}
